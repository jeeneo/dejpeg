/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.je.dejpeg.App
import com.je.dejpeg.data.AppPreferences
import com.je.dejpeg.utils.ModelManager
import com.je.dejpeg.utils.ModelType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ActiveModel(
    val type: ModelType? = null, val modelName: String? = null
)

class SettingsViewModel : ViewModel() {
    val activeModel = MutableStateFlow(ActiveModel())
    val shouldShowNoModelDialog = MutableStateFlow(false)
    val overlapSize = MutableStateFlow(AppPreferences.DEFAULT_OVERLAP_SIZE)
    val chunkSize = MutableStateFlow(AppPreferences.DEFAULT_CHUNK_SIZE)
    val onnxDeviceThreads = MutableStateFlow(AppPreferences.DEFAULT_ONNX_DEVICE_THREADS)
    val parallelChunks = MutableStateFlow(AppPreferences.DEFAULT_PARALLEL_CHUNKS)
    val useGpu = MutableStateFlow(true)
    val fbcnnStrength = MutableStateFlow(AppPreferences.DEFAULT_FBCNN_STRENGTH)
    val importedModels = MutableStateFlow<Map<ModelType, List<String>>>(emptyMap())
    val oidnHdr = MutableStateFlow(false)
    val oidnSrgb = MutableStateFlow(false)
    val oidnQuality = MutableStateFlow(AppPreferences.DEFAULT_OIDN_QUALITY)
    val oidnNumThreads = MutableStateFlow(AppPreferences.DEFAULT_OIDN_NUM_THREADS)
    val oidnInputScale = MutableStateFlow(AppPreferences.DEFAULT_OIDN_INPUT_SCALE)

    private var appPreferences: AppPreferences? = null
    var modelManager: ModelManager? = null
        private set
    private var isInitialized = false

    private fun <T> persistPref(flow: MutableStateFlow<T>, value: T, save: (T) -> Unit) {
        flow.value = value
        save(value)
    }

    private fun updateActiveModel(model: ActiveModel) {
        activeModel.value = model
    }

    private suspend fun installedModels(type: ModelType): List<String> =
        withContext(Dispatchers.IO) { modelManager?.getInstalledModels(type) ?: emptyList() }

    private suspend fun activateStarterModel(name: String) {
        setActiveModel(name)
        importedModels.update { it + (ModelType.LITERT to installedModels(ModelType.LITERT)) }
    }

    fun setActiveModel(name: String) {
        val type = ModelType.fromFilename(name) ?: return
        (modelManager ?: ModelManager.get(App.ctx)).setActiveModel(name)
        updateActiveModel(ActiveModel(type, name))
    }

    fun initialize() {
        if (isInitialized) return
        isInitialized = true
        appPreferences = AppPreferences()
        modelManager = ModelManager.get(App.ctx)
        val prefs = appPreferences!!
        prefs.let {
            chunkSize.value = it.loadChunkSize()
            overlapSize.value = it.loadOverlapSize()
            onnxDeviceThreads.value = it.loadOnnxDeviceThreads()
            parallelChunks.value = it.loadParallelChunks()
            useGpu.value = it.loadUseGpu()
            fbcnnStrength.value = it.loadFbcnnStrength()
            oidnHdr.value = it.loadOidnHdr()
            oidnSrgb.value = it.loadOidnSrgb()
            oidnQuality.value = it.loadOidnQuality()
            oidnNumThreads.value = it.loadOidnNumThreads()
            oidnInputScale.value = it.loadOidnInputScale()
        }

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                modelManager?.initializeStarterModel() ?: emptyList()
            }
            val installed = ModelType.entries.associateWith { installedModels(it) }
            importedModels.value = installed
            val allModels = installed.values.flatten()
            val saved = prefs.loadActiveModel()?.takeIf { it.type.enabled }
            val savedType = saved?.type
            val savedName = saved?.modelName?.takeIf { installed[saved.type]?.contains(it) == true }
            activeModel.value = ActiveModel(savedType, savedName)
            if (savedName == null && allModels.isNotEmpty()) {
                val starterName = allModels.find { it == ModelManager.STARTER_MODEL_NAME }
                if (starterName != null) {
                    activateStarterModel(starterName)
                }
            }
            if (importedModels.value.values.none { it.isNotEmpty() }) {
                shouldShowNoModelDialog.value = true
            }
        }
    }

    fun refreshInstalledModels(type: ModelType = ModelType.LITERT) {
        viewModelScope.launch {
            val installed = installedModels(type)
            val active =
                withContext(Dispatchers.IO) { modelManager?.getActiveModelName(type) }?.takeIf {
                    installed.contains(it)
                }
            importedModels.value += (type to installed)
            val available = importedModels.value.values.flatten()
            activeModel.update { model ->
                when {
                    model.type == type -> model.copy(modelName = active)
                    model.modelName != null && model.modelName !in available -> active?.let {
                        ActiveModel(
                            type, it
                        )
                    } ?: ActiveModel()

                    else -> model
                }
            }
        }
    }

    fun importModels(
        uris: List<Uri>,
        onProgress: (Int) -> Unit = {},
        onSuccess: (String, ModelType) -> Unit = { _, _ -> },
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            modelManager?.importModels(
                modelUris = uris,
                onProgress = { launch(Dispatchers.Main) { onProgress(it) } },
                onSuccess = { modelName, modelType ->
                    importedModels.value += (modelType to (importedModels.value[modelType].orEmpty() + modelName))
                    setActiveModel(modelName)
                    shouldShowNoModelDialog.value = false
                    launch(Dispatchers.Main) { onSuccess(modelName, modelType) }
                },
                onError = { launch(Dispatchers.Main) { onError(it) } })
        }
    }

    fun deleteModel(
        modelName: String, type: ModelType = ModelType.LITERT, onDeleted: (String) -> Unit = {}
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val nextModel = modelManager?.deleteModel(modelName, type)
            withContext(Dispatchers.Main) { onDeleted(modelName) }
            refreshInstalledModels(type)
            if (nextModel != null) {
                val nextType = ModelType.fromFilename(nextModel)
                if (nextType != null) updateActiveModel(ActiveModel(nextType, nextModel))
            } else if (activeModel.value.modelName == modelName) {
                updateActiveModel(ActiveModel())
            }
            val anyLeft = importedModels.value.values.any { it.isNotEmpty() }
            if (!anyLeft) {
                withContext(Dispatchers.Main) { shouldShowNoModelDialog.value = true }
            }
        }
    }

    fun hasActiveModel(type: ModelType? = ModelType.LITERT) =
        type?.let { modelManager?.hasActiveModel(it) } ?: false

    fun setParallelChunks(count: Int) =
        persistPref(parallelChunks, count) { appPreferences?.saveParallelChunks(it) }

    fun setChunkSize(size: Int) = persistPref(chunkSize, size) { appPreferences?.saveChunkSize(it) }

    fun setOverlapSize(size: Int) =
        persistPref(overlapSize, size) { appPreferences?.saveOverlapSize(it) }

    fun setOnnxDeviceThreads(numThreads: Int) =
        persistPref(onnxDeviceThreads, numThreads) { appPreferences?.saveOnnxDeviceThreads(it) }

    fun setUseGpu(enabled: Boolean) =
        persistPref(useGpu, enabled) { appPreferences?.saveUseGpu(it) }

    fun setFbcnnStrength(strength: Float) {
        persistPref(fbcnnStrength, strength) { appPreferences?.saveFbcnnStrength(it) }
    }

    fun setOidnInputScale(scale: Float) =
        persistPref(oidnInputScale, scale) { appPreferences?.saveOidnInputScale(it) }

    fun setOidnHdrPref(hdr: Boolean) = persistPref(oidnHdr, hdr) { appPreferences?.saveOidnHdr(it) }

    fun setOidnSrgbPref(srgb: Boolean) =
        persistPref(oidnSrgb, srgb) { appPreferences?.saveOidnSrgb(it) }

    fun setOidnQualityPref(quality: Int) =
        persistPref(oidnQuality, quality) { appPreferences?.saveOidnQuality(it) }

    fun setOidnNumThreadsPref(numThreads: Int) =
        persistPref(oidnNumThreads, numThreads) { appPreferences?.saveOidnNumThreads(it) }
}
