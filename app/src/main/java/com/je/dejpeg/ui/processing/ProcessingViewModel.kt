/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.processing

import android.app.Activity
import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.RemoteException
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.je.dejpeg.R
import com.je.dejpeg.data.AppPreferences
import com.je.dejpeg.data.ExportOptions
import com.je.dejpeg.data.ImageItem
import com.je.dejpeg.data.ImageRepository
import com.je.dejpeg.data.ImageStatus
import com.je.dejpeg.data.SaveRequest
import com.je.dejpeg.data.SaveState
import com.je.dejpeg.processing.ProcessingParams
import com.je.dejpeg.processing.ProcessingService
import com.je.dejpeg.ui.components.SnackbarController
import com.je.dejpeg.ui.components.SnackbarDuration
import com.je.dejpeg.ui.components.SnackbarEvents
import com.je.dejpeg.ui.settings.SettingsViewModel
import com.je.dejpeg.utils.CacheManager
import com.je.dejpeg.utils.ImageActions
import com.je.dejpeg.utils.ImageLoadingHelper
import com.je.dejpeg.utils.ImagePickerHelper
import com.je.dejpeg.utils.ImageSource
import com.je.dejpeg.utils.ModelManager
import com.je.dejpeg.utils.ModelType
import com.je.dejpeg.utils.NotificationService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class ImportSource(val preferenceValue: String) {
    Gallery("gallery"), Internal("internal"), FilePicker("documents"), Camera("camera");

    companion object {
        fun fromPreference(value: String?): ImportSource? =
            entries.firstOrNull { it.preferenceValue == value }
    }
}

sealed interface ProcessingDialog {
    data class CancelImage(val imageId: String, val filename: String) : ProcessingDialog
    data object CancelAll : ProcessingDialog
    data class Error(
        val titleRes: Int,
        val message: String,
        val isSaveError: Boolean = false,
    ) : ProcessingDialog

    data object GpuCacheCreating : ProcessingDialog
    data class SaveOptions(
        val imageIds: List<String>,
        val defaultFilename: String,
        val removeAfter: Boolean = false,
        val options: ExportOptions = ExportOptions(),
    ) : ProcessingDialog

    data class ConfirmOverwrite(
        val imageIds: List<String>,
        val filename: String,
        val removeAfter: Boolean = false,
        val options: ExportOptions = ExportOptions(),
    ) : ProcessingDialog

    data class ConfirmRemoval(val imageIds: List<String>, val filename: String?) : ProcessingDialog
}

class ProcessingViewModel(
    application: Application,
    private val imageRepository: ImageRepository,
    private val settingsViewModel: SettingsViewModel,
    private val savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {
    companion object {
        private const val KEY_CAMERA_PHOTO_URI = "camera_photo_uri"

        fun factory(settingsViewModel: SettingsViewModel): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val application = checkNotNull(
                        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    )
                    ProcessingViewModel(
                        application = application,
                        imageRepository = ImageRepository.getInstance(),
                        settingsViewModel = settingsViewModel,
                        savedStateHandle = createSavedStateHandle(),
                    )
                }
            }
    }

    private val appContext = application.applicationContext
    private val appPreferences = AppPreferences()
    private val gallerySaver = GallerySaver(appContext, imageRepository)

    private var service: Messenger? = null
    private var dispatchedModelName: String? = null

    private val inbox = Messenger(Handler(Looper.getMainLooper()) { message ->
        // A cancel already killed the job; late replies from it are not results.
        val image = current()?.takeIf { it.status !is ImageStatus.Cancelling }
        when (message.what) {
            ProcessingService.PROGRESS -> image?.let {
                setStatus(it.id, ImageStatus.Running(message.arg1, message.arg2))
            }

            ProcessingService.MERGING -> image?.let { setStatus(it.id, ImageStatus.Merging) }
            ProcessingService.DONE -> image?.let(::finish)
            ProcessingService.FAILED -> image?.let {
                fail(it, message.data?.getString(ProcessingService.KEY_MSG))
            }

            ProcessingService.CANCELLED -> cancelProcessing()
        }
        true
    })

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val messenger = binder?.let(::Messenger)
            service = messenger
            val image = current() ?: return
            val params = paramsFor(settingsViewModel.activeModel.value.type)
            if (params == null) fail(image, status(R.string.no_model_installed_title))
            else if (messenger != null) sendStart(image, params, messenger)
        }

        override fun onServiceDisconnected(name: ComponentName?) = handleDisconnect()

        override fun onBindingDied(name: ComponentName?) = handleDisconnect()
    }

    private val _dialog = MutableStateFlow<ProcessingDialog?>(null)
    val dialog: StateFlow<ProcessingDialog?> = _dialog.asStateFlow()

    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState.asStateFlow()

    private val _selectedImageIds = MutableStateFlow<List<String>>(emptyList())
    val selectedImageIds: StateFlow<List<String>> = _selectedImageIds.asStateFlow()

    private val _pickerRequests = MutableSharedFlow<ImportSource>(extraBufferCapacity = 1)
    val pickerRequests: SharedFlow<ImportSource> = _pickerRequests.asSharedFlow()

    val images: StateFlow<List<ImageItem>> = imageRepository.images.asStateFlow()
    val isLoadingImages: StateFlow<Boolean> = imageRepository.isLoadingImages.asStateFlow()
    val loadingImagesProgress: StateFlow<Pair<Int, Int>?> =
        imageRepository.loadingImagesProgress.asStateFlow()

    val isProcessing: StateFlow<Boolean> =
        imageRepository.images.map { images -> images.any { it.isProcessing } }
            .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private fun <T> preferenceState(key: String, read: () -> T): StateFlow<T> = callbackFlow {
        trySend(read())
        val prefs = appPreferences.prefs()
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changed ->
            if (changed == key) trySend(read())
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, read())

    private fun readDefaultImageSource(): ImportSource? =
        ImportSource.fromPreference(appPreferences.loadDefaultImageSource())

    val swapSwipeActions: StateFlow<Boolean> = preferenceState(
        AppPreferences.KEY_SWAP_SWIPE_ACTIONS, appPreferences::loadSwapSwipeActions
    )

    val glassSlider: StateFlow<Boolean> = preferenceState(
        AppPreferences.KEY_GLASS_SLIDER, appPreferences::loadGlassSlider
    )

    val defaultImageSource: StateFlow<ImportSource?> =
        preferenceState(AppPreferences.KEY_DEFAULT_IMAGE_SOURCE, ::readDefaultImageSource)
    private var isAppVisible = true
    private val ownedImageIds = mutableSetOf<String>()
    private var ownsService = false

    init {
        observeSettingsForStaleOutputs()
        viewModelScope.launch {
            imageRepository.images.collect { images ->
                _selectedImageIds.update { selected ->
                    selected.filter { id -> images.any { it.id == id } }
                }
                val current = _dialog.value
                if (current is ProcessingDialog.CancelImage && images.none { it.id == current.imageId && it.isProcessing }) {
                    _dialog.value = null
                }
            }
        }
    }

    private fun status(resId: Int): String = appContext.getString(resId)

    private fun showError(titleRes: Int, message: String, isSaveError: Boolean = false) {
        showDialog(ProcessingDialog.Error(titleRes, message, isSaveError))
    }

    private fun showDialog(next: ProcessingDialog) {
        val current = _dialog.value
        if (next is ProcessingDialog.GpuCacheCreating && (current is ProcessingDialog.CancelImage || current is ProcessingDialog.CancelAll)) {
            return
        }
        _dialog.value = next
    }

    fun dismissDialog() {
        _dialog.value = null
    }

    fun requestCancel(imageId: String) {
        val image = imageRepository.getImageById(imageId) ?: return
        showDialog(ProcessingDialog.CancelImage(imageId, image.filename))
    }

    fun requestCancelAll() {
        showDialog(ProcessingDialog.CancelAll)
    }

    fun confirmDialog() {
        when (val current = _dialog.value) {
            is ProcessingDialog.CancelImage -> {
                cancelQueuedImage(current.imageId)
                dismissDialog()
            }

            is ProcessingDialog.CancelAll -> {
                cancelProcessing()
                dismissDialog()
            }

            else -> dismissDialog()
        }
    }

    fun setAppVisible(visible: Boolean) {
        isAppVisible = visible
    }

    fun onToggleSelection(id: String) {
        _selectedImageIds.update { selected ->
            if (selected.contains(id)) selected - id else selected + id
        }
    }

    fun clearSelection() {
        _selectedImageIds.value = emptyList()
    }

    fun onSourcePicked(source: ImportSource) {
        _pickerRequests.tryEmit(source)
    }

    fun pickerIntent(source: ImportSource): Result<Intent> = when (source) {
        ImportSource.Gallery -> Result.success(ImagePickerHelper.galleryIntent())
        ImportSource.Internal -> Result.success(ImagePickerHelper.internalPhotoPickerIntent())
        ImportSource.FilePicker -> Result.success(ImagePickerHelper.documentsPickerIntent())
        ImportSource.Camera -> ImagePickerHelper.cameraIntent(appContext)
            .onSuccess { (_, uri) -> savedStateHandle[KEY_CAMERA_PHOTO_URI] = uri.toString() }
            .map { (intent, _) -> intent }
    }

    fun onPickerLaunchFailed(error: Throwable) {
        showError(
            R.string.error_processing_title,
            appContext.getString(R.string.error_camera, error.message.orEmpty()),
        )
    }

    fun onPickerResult(resultCode: Int, data: Intent?) {
        val cameraUri = savedStateHandle.get<String>(KEY_CAMERA_PHOTO_URI)?.toUri()
        savedStateHandle.remove<String>(KEY_CAMERA_PHOTO_URI)
        if (resultCode != Activity.RESULT_OK) return
        val uris = buildList {
            val clipData = data?.clipData
            if (clipData != null) {
                for (i in 0 until clipData.itemCount) clipData.getItemAt(i).uri?.let(::add)
            } else {
                data?.data?.let(::add)
            }
            if (isEmpty() && cameraUri != null) add(cameraUri)
        }
        if (uris.isNotEmpty()) viewModelScope.launch {
            imageRepository.addImagesFromUris(appContext, uris)
        }
    }

    fun onSharedUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val existing = imageRepository.images.value.mapNotNull { it.uri?.toString() }.toSet()
        val toAdd = uris.filter { it.toString() !in existing }
        if (toAdd.isNotEmpty()) viewModelScope.launch {
            imageRepository.addImagesFromUris(appContext, toAdd)
        }
        imageRepository.sharedUris.value = emptyList()
    }

    fun process(id: String? = null) {
        val mode = settingsViewModel.activeModel.value.type
        if (!settingsViewModel.hasActiveModel(mode)) {
            viewModelScope.launch {
                SnackbarController.pushEvent(
                    SnackbarEvents.MessageEvent(
                        message = status(R.string.no_model_installed_title),
                        duration = SnackbarDuration.Long,
                    )
                )
            }
            return
        }
        val ids = when {
            id != null -> listOf(id)
            _selectedImageIds.value.isNotEmpty() -> _selectedImageIds.value
            else -> imageRepository.images.value.map { it.id }
        }
        processImages(ids)
    }

    fun processImages(ids: List<String>) {
        val valid = ids.filter { id -> imageRepository.getImageById(id)?.uri != null }
        if (valid.isEmpty()) return
        valid.forEach { id ->
            val image = imageRepository.getImageById(id) ?: return@forEach
            if (!image.isProcessing) {
                ownedImageIds += id
                setStatus(id, ImageStatus.Queued)
            }
        }
        pump()
    }

    private fun pump(notifyCompletion: Boolean = false) {
        if (current() != null) return
        val next = imageRepository.images.value.firstOrNull { it.status is ImageStatus.Queued }
        if (next == null) {
            disconnect()
            if (notifyCompletion && !isAppVisible) NotificationService.complete(appContext)
            return
        }
        setStatus(next.id, ImageStatus.Running())
        start(next)
    }

    private fun start(image: ImageItem) {
        val uri = image.uri
        if (uri == null) {
            fail(image, status(R.string.error_unprocessed_cache_failed))
            return
        }
        viewModelScope.launch {
            if (!CacheManager.saveUnprocessedImage(appContext, image.id, uri)) {
                // service reads this file back and cannot process without it
                fail(image, status(R.string.error_unprocessed_cache_failed))
                return@launch
            }
            val mode = settingsViewModel.activeModel.value.type
            val params = paramsFor(mode)
            if (params == null) {
                fail(image, status(R.string.no_model_installed_title))
                return@launch
            }
            val gpuModel = settingsViewModel.activeModel.value.modelName?.takeIf {
                mode == ModelType.LITERT && settingsViewModel.useGPU.value && !ModelManager.forcesCpu(
                    it
                )
            }
            if (gpuModel != null && !ModelManager.gpuCacheExists(appContext, gpuModel)) {
                setStatus(image.id, ImageStatus.Running(creatingGPU = true))
                showDialog(ProcessingDialog.GpuCacheCreating)
            }
            val messenger = service
            if (messenger != null) {
                sendStart(image, params, messenger)
            } else {
                try {
                    ownsService = true
                    val intent = Intent(appContext, ProcessingService::class.java)
                    ContextCompat.startForegroundService(appContext, intent)
                    appContext.bindService(intent, connection, Context.BIND_AUTO_CREATE)
                } catch (e: Exception) {
                    fail(image, e.message)
                }
            }
        }
    }

    private fun sendStart(image: ImageItem, params: ProcessingParams, messenger: Messenger) {
        val input = CacheManager.getUnprocessedImage(appContext, image.id)
        if (input == null) {
            fail(image, status(R.string.error_unprocessed_cache_failed))
            return
        }
        dispatchedModelName = settingsViewModel.activeModel.value.modelName
        val data = Bundle().apply {
            putString(ProcessingService.KEY_IN, input.absolutePath)
            putString(
                ProcessingService.KEY_OUT,
                CacheManager.getOutputFile(appContext, image.id).absolutePath
            )
            putParcelable(ProcessingService.KEY_PARAMS, params)
        }
        val message = Message.obtain(null, ProcessingService.START).apply {
            this.data = data
            replyTo = inbox
        }
        try {
            messenger.send(message)
        } catch (e: RemoteException) {
            fail(image, e.message)
        }
    }

    private fun paramsFor(type: ModelType?): ProcessingParams? = when (type) {

        ModelType.ONNX -> settingsViewModel.modelManager?.getActiveModelPath(ModelType.ONNX)
            ?.let { path ->
                ProcessingParams.ONNX(
                    modelPath = path,
                    strength = settingsViewModel.fbcnnStrength.value,
                    chunkSize = settingsViewModel.chunkSize.value,
                    overlapSize = settingsViewModel.overlapSize.value,
                    onnxDeviceThreads = settingsViewModel.onnxDeviceThreads.value,
                )
            }

        ModelType.LITERT -> settingsViewModel.modelManager?.getActiveModelPath(ModelType.LITERT)
            ?.let { path ->
                ProcessingParams.LiteRT(
                    modelPath = path,
                    strength = settingsViewModel.fbcnnStrength.value,
                    overlapSize = settingsViewModel.overlapSize.value,
                    parallelChunks = settingsViewModel.parallelChunks.value,
                    useGpu = settingsViewModel.useGPU.value,
                )
            }

        ModelType.OIDN -> ProcessingParams.OIDN(
            weightsPath = settingsViewModel.modelManager?.getActiveModelPath(ModelType.OIDN),
            hdr = settingsViewModel.oidnHdr.value,
            sRGB = settingsViewModel.oidnSrgb.value,
            quality = settingsViewModel.oidnQuality.value,
            numThreads = settingsViewModel.oidnNumThreads.value,
            inputScale = settingsViewModel.oidnInputScale.value,
        )

        null -> null
    }

    private fun finish(image: ImageItem) {
        val processedWith = dispatchedModelName
        dispatchedModelName = null
        viewModelScope.launch {
            val path = CacheManager.getOutputFile(appContext, image.id).absolutePath
            val thumbnail = try {
                withContext(Dispatchers.IO) {
                    ImageLoadingHelper.loadThumbnail(ImageSource.FromFile(File(path)))
                        .also { loaded ->
                            if (loaded != null) {
                                CacheManager.saveOutputName(appContext, image.id, image.filename)
                            }
                        }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ProcessingViewModel", "finish: decode of $path failed", e)
                null
            }
            val inFlight = imageRepository.images.value.any {
                it.id == image.id && (it.status is ImageStatus.Running || it.status is ImageStatus.Merging)
            }
            if (!inFlight) return@launch
            imageRepository.updateImageState(image.id) {
                if (thumbnail == null) {
                    it.copy(status = ImageStatus.Failed)
                } else {
                    it.copy(
                        status = ImageStatus.Idle,
                        outputBitmap = thumbnail.bitmap,
                        outputPath = path,
                        processedWith = processedWith,
                        isOutputStale = false,
                        hasBeenViewed = false,
                    )
                }
            }
            pump(notifyCompletion = true)
        }
    }

    private fun fail(image: ImageItem, message: String?) {
        setStatus(image.id, ImageStatus.Failed)
        clearQueued()
        if (message != null) {
            Log.e("Processing", message)
        }
        showError(
            R.string.error_processing_title,
            message?.takeIf { it.isNotBlank() } ?: status(R.string.error_native_crash),
        )
        pump()
    }

    private fun crash(image: ImageItem) {
        setStatus(image.id, ImageStatus.Failed)
        clearQueued()
        showError(R.string.error_processing_title, status(R.string.error_native_crash))
    }

    private fun clearQueued() {
        imageRepository.images.value.filter { it.status is ImageStatus.Queued }
            .forEach { setStatus(it.id, ImageStatus.Idle) }
    }

    private fun handleDisconnect() {
        service = null
        runCatching { appContext.unbindService(connection) }
        current()?.let { image ->
            if (image.status is ImageStatus.Cancelling) setStatus(image.id, ImageStatus.Cancelled)
            else crash(image)
        }
        pump()
    }

    private fun disconnect() {
        service = null
        runCatching { appContext.unbindService(connection) }
        runCatching { appContext.stopService(Intent(appContext, ProcessingService::class.java)) }
    }

    fun cancelProcessing() {
        clearQueued()
        current()?.let(::cancelRunning)
    }

    private fun cancelRunning(image: ImageItem) {
        if (image.status is ImageStatus.Cancelling) return
        setStatus(image.id, ImageStatus.Cancelling)
        val messenger = service
        if (messenger == null) {
            setStatus(image.id, ImageStatus.Cancelled)
            disconnect()
            pump()
            return
        }
        try {
            messenger.send(Message.obtain(null, ProcessingService.CANCEL))
        } catch (_: RemoteException) {
            setStatus(image.id, ImageStatus.Cancelled)
            disconnect()
            pump()
        }
    }

    private fun setStatus(id: String, status: ImageStatus) {
        imageRepository.updateImageState(id) { it.copy(status = status) }
    }

    private fun current() = imageRepository.images.value.firstOrNull {
        it.isProcessing && it.status !is ImageStatus.Queued
    }

    private fun observeSettingsForStaleOutputs() {
        viewModelScope.launch {
            combine(
                settingsViewModel.fbcnnStrength,
                settingsViewModel.activeModel,
                settingsViewModel.oidnInputScale,
            ) { _, _, _ -> }.drop(1).collect { markOutputsStale() }
        }
    }

    private fun markOutputsStale() {
        imageRepository.images.update { list ->
            list.map { image ->
                if (image.hasOutput) image.copy(
                    isOutputStale = true, hasBeenViewed = false
                ) else image
            }
        }
    }

    override fun onCleared() {
        imageRepository.images.value.filter { it.isProcessing && it.id in ownedImageIds }
            .forEach { setStatus(it.id, ImageStatus.Idle) }
        if (ownsService) disconnect()
    }

    fun removeImage(id: String, force: Boolean = false, cleanupCache: Boolean = false) {
        val target = imageRepository.getImageById(id) ?: return
        if (!force && target.isProcessing) {
            if (target.status is ImageStatus.Queued) {
                setStatus(id, ImageStatus.Idle)
                return
            }
            cancelRunning(target)
        }
        imageRepository.removeImage(id)
        if (cleanupCache) {
            viewModelScope.launch {
                Log.d("ProcessingViewModel", "removeImage: Cleaning up cache for imageId: $id")
                CacheManager.deleteImageFiles(appContext, id)
            }
        }
    }

    fun isCurrent(imageId: String) = when (imageRepository.getImageById(imageId)?.status) {
        is ImageStatus.Running, is ImageStatus.Merging -> true
        else -> false
    }

    fun cancelQueuedImage(imageId: String) {
        val image = imageRepository.getImageById(imageId) ?: return
        when (image.status) {
            is ImageStatus.Running, is ImageStatus.Merging -> cancelRunning(image)
            ImageStatus.Queued -> setStatus(imageId, ImageStatus.Idle)
            else -> Unit
        }
    }

    fun markViewed(imageId: String) {
        imageRepository.updateImageState(imageId) { image ->
            if (image.hasBeenViewed) image else image.copy(hasBeenViewed = true)
        }
    }

    fun reportOutputMissing() = reportShareError(status(R.string.error_output_missing))

    fun reportCopyOutputMissing() = reportCopyError(status(R.string.error_output_missing))

    fun reportShareError(message: String) {
        showError(R.string.error_sharing_image_title, message)
    }

    fun reportSaveError(message: String) {
        showError(R.string.error_saving_image_title, message, isSaveError = true)
    }

    fun reportCopyError(message: String) {
        showError(R.string.error_copying_image_title, message)
    }

    fun onImageCopied() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return
        viewModelScope.launch {
            SnackbarController.pushEvent(
                SnackbarEvents.MessageEvent(
                    message = status(R.string.copied_to_clipboard),
                    duration = SnackbarDuration.Short,
                )
            )
        }
    }

    fun saveDocument(imageId: String, uri: Uri, options: ExportOptions) {
        val outputFile = imageRepository.getImageById(imageId)?.outputFile
            ?: return reportSaveError(status(R.string.error_output_missing))
        viewModelScope.launch {
            ImageActions.saveToUri(appContext, outputFile, uri, options)
                .onSuccess { imageRepository.markImageAsSaved(imageId) }
                .onFailure { reportSaveError(it.message.orEmpty()) }
        }
    }

    fun requestRemoval(ids: Collection<String>) {
        val targets = ids.mapNotNull { id -> imageRepository.getImageById(id) }
        removeImagesNow(targets.filter { !it.hasOutput && !it.isProcessing }.map { it.id })
        val needsConfirmation = targets.filter { it.hasOutput }
        if (needsConfirmation.isNotEmpty()) {
            showDialog(
                ProcessingDialog.ConfirmRemoval(
                    imageIds = needsConfirmation.map { it.id },
                    filename = needsConfirmation.singleOrNull()?.filename,
                )
            )
        }
    }

    fun requestSave(
        ids: Collection<String>,
        removeAfter: Boolean,
        filename: String? = null,
        options: ExportOptions = ExportOptions(),
    ): Boolean {
        val validIds = ids.filter { imageRepository.getImageById(it)?.hasOutput == true }
        return validIds.isNotEmpty() && if (validIds.size > 1) {
            saveImages(
                validIds, null, overwrite = false, removeAfter = removeAfter, options = options
            )
            false
        } else if (appPreferences.loadShowSaveDialog()) {
            val image = imageRepository.getImageById(validIds.single())
            showDialog(
                ProcessingDialog.SaveOptions(
                    imageIds = validIds,
                    defaultFilename = filename ?: image?.exportName.orEmpty(),
                    removeAfter = removeAfter,
                    options = options,
                )
            )
            true
        } else {
            gateSave(validIds, removeAfter, filename = filename, options = options)
            false
        }
    }

    fun confirmRemoval(saveFirst: Boolean) {
        val action = _dialog.value as? ProcessingDialog.ConfirmRemoval ?: return
        dismissDialog()
        if (saveFirst) requestSave(action.imageIds, removeAfter = true)
        else removeImagesNow(action.imageIds)
    }

    fun confirmSave(request: SaveRequest) {
        val action = _dialog.value as? ProcessingDialog.SaveOptions ?: return
        dismissDialog()
        if (request.disablePrompt) appPreferences.saveShowSaveDialog(false)
        gateSave(action.imageIds, action.removeAfter, request.name, request.options)
    }

    fun confirmOverwrite(name: String) {
        val action = _dialog.value as? ProcessingDialog.ConfirmOverwrite ?: return
        dismissDialog()
        saveImages(
            action.imageIds,
            name,
            overwrite = true,
            removeAfter = action.removeAfter,
            options = action.options,
        )
    }

    private fun gateSave(
        imageIds: List<String>,
        removeAfter: Boolean,
        filename: String?,
        options: ExportOptions = ExportOptions(),
    ) {
        val single = imageIds.singleOrNull()?.let { imageRepository.getImageById(it) }
        val resolved = filename ?: single?.exportName
        if (single == null || resolved == null) {
            return saveImages(
                imageIds,
                baseFilename = null,
                overwrite = false,
                removeAfter = removeAfter,
                options = options
            )
        }
        if (ImageActions.checkFileExists(appContext, resolved, options)) {
            showDialog(ProcessingDialog.ConfirmOverwrite(imageIds, resolved, removeAfter, options))
        } else {
            saveImages(
                imageIds,
                baseFilename = resolved,
                overwrite = false,
                removeAfter = removeAfter,
                options = options
            )
        }
    }

    private fun removeImagesNow(ids: List<String>) {
        ids.forEach { id ->
            imageRepository.getImageById(id)?.uri?.let(::releasePersistedUri)
            removeImage(id, force = true, cleanupCache = true)
        }
    }

    private fun releasePersistedUri(uri: Uri) {
        runCatching {
            appContext.contentResolver.releasePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
    }

    private fun saveImages(
        imageIds: List<String>,
        baseFilename: String?,
        overwrite: Boolean,
        removeAfter: Boolean = false,
        options: ExportOptions = ExportOptions(),
    ) {
        viewModelScope.launch {
            try {
                val outcome = gallerySaver.saveAll(
                    imageIds, baseFilename, overwrite, options
                ) { done, total ->
                    _saveState.value = SaveState.Saving(done, total)
                }
                if (outcome.savedCount > 0) {
                    val message = appContext.resources.getQuantityString(
                        R.plurals.image_saved_to_gallery, outcome.savedCount, outcome.savedCount
                    )
                    SnackbarController.pushEvent(
                        SnackbarEvents.MessageEvent(
                            message = message, duration = SnackbarDuration.Short
                        )
                    )
                }
                outcome.error?.let(::reportSaveError)
                if (removeAfter) removeImagesNow(imageIds)
            } finally {
                _saveState.value = SaveState.Idle
            }
        }
    }

    fun importOutputAsNewImage(imageId: String) {
        viewModelScope.launch {
            imageRepository.addImageFromOutputCache(appContext, imageId)
        }
    }

}
