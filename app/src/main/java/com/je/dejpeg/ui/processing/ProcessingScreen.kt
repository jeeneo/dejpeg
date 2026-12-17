/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.ui.processing

import android.annotation.SuppressLint
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.je.dejpeg.MainActivity
import com.je.dejpeg.R
import com.je.dejpeg.data.AppPreferences
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.data.ImageItem
import com.je.dejpeg.data.SaveRequest
import com.je.dejpeg.data.SaveState
import com.je.dejpeg.ui.components.CornerRole
import com.je.dejpeg.ui.components.GroupedListSpacing
import com.je.dejpeg.ui.components.PreparingShareDialog
import com.je.dejpeg.ui.components.ScreenHorizontalPadding
import com.je.dejpeg.ui.components.SnackbarController
import com.je.dejpeg.ui.components.SnackbarDuration
import com.je.dejpeg.ui.components.SnackbarEvents
import com.je.dejpeg.ui.components.segmentedListShapes
import com.je.dejpeg.ui.settings.ActiveModel
import com.je.dejpeg.ui.settings.SettingsViewModel
import com.je.dejpeg.ui.view.ImageMode
import com.je.dejpeg.utils.ModelType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

private val exitCheckScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

@Composable
fun ProcessingScreen(
    processingViewModel: ProcessingViewModel,
    settingsViewModel: SettingsViewModel,
    onOpenImage: (ImageMode) -> Unit = {},
    onNavigateToBrisque: (String) -> Unit = {},
    initialSharedUris: List<Uri> = emptyList(),
) {
    val images by processingViewModel.images.collectAsStateWithLifecycle()
    val isLoadingImages by processingViewModel.isLoadingImages.collectAsStateWithLifecycle()
    val loadingImagesProgress by processingViewModel.loadingImagesProgress.collectAsStateWithLifecycle()
    val selectedImageIds by processingViewModel.selectedImageIds.collectAsStateWithLifecycle()
    val dialog by processingViewModel.dialog.collectAsStateWithLifecycle()
    val saveState by processingViewModel.saveState.collectAsStateWithLifecycle()
    val isProcessing by processingViewModel.isProcessing.collectAsStateWithLifecycle()
    val swapSwipeActions by processingViewModel.swapSwipeActions.collectAsStateWithLifecycle()
    val defaultImageSource by processingViewModel.defaultImageSource.collectAsStateWithLifecycle()
    val fbcnnStrength by settingsViewModel.fbcnnStrength.collectAsStateWithLifecycle()
    val activeModel by settingsViewModel.activeModel.collectAsStateWithLifecycle()
    val oidnInputScale by settingsViewModel.oidnInputScale.collectAsStateWithLifecycle()
    var exitApp by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val processLifecycle = ProcessLifecycleOwner.get().lifecycle
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> processingViewModel.setAppVisible(true)
                Lifecycle.Event.ON_STOP -> processingViewModel.setAppVisible(false)
                else -> Unit
            }
        }
        processLifecycle.addObserver(observer)
        onDispose { processLifecycle.removeObserver(observer) }
    }
    LaunchedEffect(initialSharedUris) { processingViewModel.onSharedUris(initialSharedUris) }
    val pickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        processingViewModel.onPickerResult(result.resultCode, result.data)
    }
    LaunchedEffect(pickerLauncher) {
        processingViewModel.pickerRequests.collect { source ->
            processingViewModel.pickerIntent(source).onSuccess { pickerLauncher.launch(it) }
                .onFailure { processingViewModel.onPickerLaunchFailed(it) }
        }
    }
    val isSelectionMode = selectedImageIds.isNotEmpty()
    BackHandler(enabled = isSelectionMode) { processingViewModel.clearSelection() }
    val activity = LocalActivity.current as? MainActivity
    val scope = rememberCoroutineScope()
    BackHandler(enabled = !exitApp && !isSelectionMode) {
        exitApp = true
        scope.launch {
            SnackbarController.pushEvent(
                SnackbarEvents.MessageEvent(
                    message = "Press back again to exit", duration = SnackbarDuration.Short
                )
            )
        }
        exitCheckScope.launch {
            val backgrounded = withTimeoutOrNull(3_000.milliseconds) {
                ProcessLifecycleOwner.get().lifecycle.currentStateFlow.first {
                        !it.isAtLeast(
                            Lifecycle.State.STARTED
                        )
                    }
            } != null

            if (backgrounded) {
                Log.i("Exiting", "Killing app")
                processingViewModel.cancelProcessing()
                activity?.handleFinishApp()
            } else {
                Log.i("Exiting", "Not backgrounded within 3 seconds")
                exitApp = false
            }
        }
    }
    val currentOnOpenImage by rememberUpdatedState(onOpenImage)
    val currentOnNavigateToBrisque by rememberUpdatedState(onNavigateToBrisque)
    val actions = remember(processingViewModel) {
        ProcessingActions(
            onProcess = processingViewModel::process,
            onRequestCancel = processingViewModel::requestCancel,
            onConfirmDialog = processingViewModel::confirmDialog,
            onDismissDialog = processingViewModel::dismissDialog,
            onPickSource = processingViewModel::onSourcePicked,
            onConfirmSave = processingViewModel::confirmSave,
            onConfirmOverwrite = processingViewModel::confirmOverwrite,
            onConfirmRemoval = processingViewModel::confirmRemoval,
            onToggleSelection = processingViewModel::onToggleSelection,
            onClearSelection = processingViewModel::clearSelection,
            onRequestSave = { ids, removeAfter ->
                processingViewModel.requestSave(ids, removeAfter)
            },
            onRequestRemoval = processingViewModel::requestRemoval,
            onCancelQueued = processingViewModel::cancelQueuedImage,
            onSaveSelection = {
                processingViewModel.requestSave(
                    processingViewModel.selectedImageIds.value, false
                )
            },
            onRemoveSelection = {
                processingViewModel.requestRemoval(processingViewModel.selectedImageIds.value)
            },
            onCompareSelection = {
                val ids = processingViewModel.selectedImageIds.value
                if (ids.size == 2) currentOnOpenImage(ImageMode.Compare(ids[0], ids[1]))
            },
            onImportOutput = processingViewModel::importOutputAsNewImage,
            onOpenImage = { currentOnOpenImage(it) },
            onOpenBrisque = { currentOnNavigateToBrisque(it) },
            onFbcnnStrengthChange = settingsViewModel::setFbcnnStrength,
            onOidnScaleChange = settingsViewModel::setOidnInputScale,
            isCurrent = processingViewModel::isCurrent,
        )
    }

    ProcessingScreenContent(
        state = ProcessingScreenState(
            images = images,
            isLoadingImages = isLoadingImages,
            loadingImagesProgress = loadingImagesProgress,
            selectedImageIds = selectedImageIds,
            dialog = dialog,
            saveState = saveState,
            isProcessing = isProcessing,
            fbcnnStrength = fbcnnStrength,
            activeModel = activeModel,
            oidnInputScale = oidnInputScale,
            swapSwipeActions = swapSwipeActions,
            defaultImageSource = defaultImageSource,
        ),
        actions = actions,
        modelBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        start = ScreenHorizontalPadding,
                        end = ScreenHorizontalPadding,
                        top = 8.dp,
                        bottom = 4.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BottomBar(
                    settingsViewModel = settingsViewModel,
                    processingViewModel = processingViewModel,
                )
            }
        },
    )
}

@Immutable
data class ProcessingScreenState(
    val images: List<ImageItem>,
    val isLoadingImages: Boolean,
    val loadingImagesProgress: Pair<Int, Int>?,
    val selectedImageIds: List<String>,
    val dialog: ProcessingDialog?,
    val saveState: SaveState,
    val isProcessing: Boolean,
    val fbcnnStrength: Float,
    val activeModel: ActiveModel,
    val oidnInputScale: Float,
    val swapSwipeActions: Boolean,
    val defaultImageSource: ImportSource? = null,
) {
    val isSelectionMode: Boolean get() = selectedImageIds.isNotEmpty()
}

@Stable
class ProcessingActions(
    val onProcess: (String?) -> Unit,
    val onRequestCancel: (String) -> Unit,
    val onConfirmDialog: () -> Unit,
    val onDismissDialog: () -> Unit,
    val onPickSource: (ImportSource) -> Unit,
    val onConfirmSave: (SaveRequest) -> Unit,
    val onConfirmOverwrite: (String) -> Unit,
    val onConfirmRemoval: (Boolean) -> Unit,
    val onToggleSelection: (String) -> Unit,
    val onClearSelection: () -> Unit,
    val onRequestSave: (List<String>, Boolean) -> Boolean,
    val onRequestRemoval: (List<String>) -> Unit,
    val onCancelQueued: (String) -> Unit,
    val onSaveSelection: () -> Unit,
    val onRemoveSelection: () -> Unit,
    val onCompareSelection: () -> Unit,
    val onImportOutput: (String) -> Unit,
    val onOpenImage: (ImageMode) -> Unit,
    val onOpenBrisque: (String) -> Unit,
    val onFbcnnStrengthChange: (Float) -> Unit,
    val onOidnScaleChange: (Float) -> Unit,
    val isCurrent: (String) -> Boolean,
)

@Composable
fun ProcessingScreenContent(
    state: ProcessingScreenState,
    actions: ProcessingActions,
    modelBar: @Composable () -> Unit = {},
) {
    val isOidn = state.activeModel.type == ModelType.OIDN
    val isFBCNN = state.activeModel.modelName?.contains("fbcnn", ignoreCase = true) == true
    val strengthVisible = state.images.isNotEmpty() && (isFBCNN || isOidn)
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            SelectionBar(
                selectedImageIds = state.selectedImageIds,
                actions = actions,
            )
            AnimatedVisibility(
                visible = strengthVisible,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background),
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
            ) {
                StrengthCard(
                    isOidn = isOidn,
                    fbcnnStrength = state.fbcnnStrength,
                    oidnInputScale = state.oidnInputScale,
                    numberOfImages = state.images.size,
                    onFbcnnStrengthChange = actions.onFbcnnStrengthChange,
                    onOidnScaleChange = actions.onOidnScaleChange,
                )
            }
            if (state.images.isEmpty()) {
                EmptyState(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background),
                    defaultSource = state.defaultImageSource,
                    onPickSource = actions.onPickSource,
                )
            } else {
                ImageList(
                    state = state,
                    actions = actions,
                    strengthVisible = strengthVisible,
                )
            }
        }
        modelBar()
    }
    ProcessingDialogHost(
        dialog = state.dialog,
        saveState = state.saveState,
        actions = ProcessingDialogActions(
            onConfirm = actions.onConfirmDialog,
            onDismiss = actions.onDismissDialog,
            onConfirmSave = actions.onConfirmSave,
            onConfirmOverwrite = actions.onConfirmOverwrite,
            onConfirmRemoval = actions.onConfirmRemoval,
        ),
    )
    if (state.isLoadingImages) {
        val progress = state.loadingImagesProgress
        PreparingShareDialog(
            title = stringResource(R.string.loading_images),
            progress = progress?.let { it.first.toFloat() / it.second.toFloat() },
            progressText = progress?.let {
                stringResource(R.string.loading_image_progress, it.first, it.second)
            })
    }
}

@Composable
private fun StrengthCard(
    isOidn: Boolean,
    fbcnnStrength: Float,
    oidnInputScale: Float,
    onFbcnnStrengthChange: (Float) -> Unit,
    onOidnScaleChange: (Float) -> Unit,
    numberOfImages: Int,
) {
    SegmentedListItem(
        shapes = segmentedListShapes(1, (numberOfImages + 1)),
        Modifier
            .fillMaxWidth()
            .padding(
                bottom = GroupedListSpacing,
                start = ScreenHorizontalPadding,
                end = ScreenHorizontalPadding
            ),
        contentPadding = PaddingValues(0.dp),
        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(ScreenHorizontalPadding)) {
            if (isOidn) {
                val locale = LocalConfiguration.current.locales[0]
                val displayValue = if (oidnInputScale == 0f) {
                    stringResource(R.string.text_auto)
                } else {
                    String.format(locale, "%.1f", oidnInputScale)
                }
                StrengthSlider(
                    label = stringResource(R.string.input_scale, displayValue),
                    value = oidnInputScale,
                    steps = 19,
                    range = 0f..10f,
                    onChange = onOidnScaleChange,
                )
            } else {
                StrengthSlider(
                    label = stringResource(R.string.strength, fbcnnStrength.toInt()),
                    value = fbcnnStrength,
                    steps = 19,
                    range = 0f..100f,
                    onChange = onFbcnnStrengthChange,
                )
            }
        }
    }
}

@Suppress("SameParameterValue")
@Composable
private fun StrengthSlider(
    label: String,
    value: Float,
    steps: Int,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Text(
        label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium
    )
    Spacer(Modifier.height(8.dp))
    val sliderState = rememberSliderState(
        value = value,
        steps = steps,
        trackRange = range,
    )
    LaunchedEffect(value) {
        sliderState.value = value
    }
    val stepSize = (range.endInclusive - range.start) / (steps + 1)
    Slider(
        state = sliderState, onValueChange = {
            val snapped = range.start + ((it - range.start) / stepSize).roundToInt() * stepSize
            if (snapped != value) {
                HapticPatterns.tap()
                onChange(snapped)
            }
        }, modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
    )
}

@Composable
private fun EmptyState(
    modifier: Modifier,
    defaultSource: ImportSource?,
    onPickSource: (ImportSource) -> Unit,
) {
    var setAsDefault by remember { mutableStateOf(false) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier,
    ) {
        Spacer(Modifier.height(24.dp))
        AddImagesArea(
            defaultSource = defaultSource,
            onPick = onPickSource,
            setAsDefault = setAsDefault,
            onSetAsDefaultChange = { setAsDefault = it },
        )
    }
}

@SuppressLint("MissingHapticFeedback")
@Composable
private fun AddImagesArea(
    defaultSource: ImportSource?,
    onPick: (ImportSource) -> Unit,
    setAsDefault: Boolean,
    onSetAsDefaultChange: (Boolean) -> Unit,
) {
    var choosingSource by rememberSaveable { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (choosingSource) -180f else 0f)
    val buttonInteractionSource = remember { MutableInteractionSource() }
    val onAddClick: () -> Unit = {
        if (defaultSource != null) {
            onPick(defaultSource)
        } else {
            choosingSource = true
        }
    }
    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    )
    Box(
        Modifier
            .widthIn(min = 280.dp, max = 360.dp)
            .heightIn(min = 240.dp)
            .clickable(
                onClickLabel = stringResource(R.string.add_images),
                role = Role.Button,
                interactionSource = buttonInteractionSource,
                indication = null,
            ) { HapticPatterns.tap(); onAddClick() }
            .padding(20.dp),
        contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Rounded.AddPhotoAlternate,
                contentDescription = null,
                modifier = Modifier.size(82.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.no_images_yet),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.tap_to_add_images),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            SplitButtonLayout(
                leadingButton = {
                    SplitButtonDefaults.LeadingButton(
                        colors = buttonColors,
                        interactionSource = buttonInteractionSource,
                        onClick = {
                            HapticPatterns.tap()
                            choosingSource = false
                            onAddClick()
                        },
                    ) {
                        Icon(
                            defaultSource?.icon() ?: rememberVectorPainter(Icons.Rounded.Add),
                            contentDescription = null,
                            modifier = Modifier.size(SplitButtonDefaults.LeadingIconSize)
                        )
                        Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(ButtonDefaults.MediumContainerHeight)))
                        Text(stringResource(R.string.add_images))
                    }
                },
                trailingButton = {
                    SplitButtonDefaults.TrailingButton(
                        colors = buttonColors,
                        checked = choosingSource,
                        onCheckedChange = { HapticPatterns.tap(); choosingSource = it },
                    ) {
                        Icon(
                            Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier
                                .size(SplitButtonDefaults.TrailingIconSize)
                                .graphicsLayer { rotationZ = rotation })
                    }
                    DropdownMenu(
                        expanded = choosingSource, onDismissRequest = { choosingSource = false }) {
                        ImportSourceMenu(
                            defaultSource = defaultSource,
                            setAsDefault = setAsDefault,
                            onSetAsDefaultChange = onSetAsDefaultChange,
                            onPick = { source ->
                                choosingSource = false
                                onPick(source)
                            },
                        )
                    }
                },
            )
        }
    }
}

@Composable
internal fun ImportSource.icon(): Painter = when (this) {
    ImportSource.Gallery -> painterResource(R.drawable.ic_gallery)
    ImportSource.Internal -> rememberVectorPainter(Icons.Outlined.Photo)
    ImportSource.Documents -> rememberVectorPainter(Icons.Outlined.Folder)
    ImportSource.Camera -> rememberVectorPainter(Icons.Outlined.CameraAlt)
}

private val ImportSource.labelRes: Int
    get() = when (this) {
        ImportSource.Gallery -> R.string.gallery
        ImportSource.Internal -> R.string.media_picker
        ImportSource.Documents -> R.string.documents
        ImportSource.Camera -> R.string.camera
    }

@Composable
internal fun ImportSourceMenu(
    defaultSource: ImportSource?,
    setAsDefault: Boolean,
    onSetAsDefaultChange: (Boolean) -> Unit,
    onPick: (ImportSource) -> Unit,
) {
    val appPreferences = remember { AppPreferences() }
    ImportSource.entries.forEach { source ->
        DropdownMenuItem(
            text = { Text(stringResource(source.labelRes)) },
            leadingIcon = { Icon(source.icon(), contentDescription = null) },
            onClick = {
                HapticPatterns.tap()
                if (setAsDefault) {
                    appPreferences.saveDefaultImageSource(source.preferenceValue)
                    onSetAsDefaultChange(false)
                }
                onPick(source)
            },
        )
    }
    HorizontalDivider()
    DropdownMenuItem(
        text = { Text(stringResource(R.string.set_as_default)) },
        trailingIcon = { Checkbox(setAsDefault, null) },
        onClick = { HapticPatterns.tap(); onSetAsDefaultChange(!setAsDefault) },
    )
    if (defaultSource != null) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.clear_default)) },
            leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
            onClick = { HapticPatterns.tap(); appPreferences.clearDefaultImageSource() },
        )
    }
}

@Composable
private fun ColumnScope.ImageList(
    state: ProcessingScreenState,
    actions: ProcessingActions,
    strengthVisible: Boolean,
) {
    val accountForSlider = if (strengthVisible) state.images.size + 1 else state.images.size
    val cardActions = remember(actions) {
        ImageCardActions(
            onProcess = actions.onProcess,
            onToggleSelection = actions.onToggleSelection,
            onClearSelection = actions.onClearSelection,
            onRequestSave = actions.onRequestSave,
            onRequestRemoval = actions.onRequestRemoval,
            onCancelProcessing = actions.onRequestCancel,
            onCancelQueued = actions.onCancelQueued,
            isCurrent = actions.isCurrent,
            onSaveSelection = actions.onSaveSelection,
            onRemoveSelection = actions.onRemoveSelection,
            onCompareSelection = actions.onCompareSelection,
            onImportOutput = actions.onImportOutput,
            onOpenImage = actions.onOpenImage,
            onNavigateToBrisque = actions.onOpenBrisque,
        )
    }
    val placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val fadeSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val isSelectionMode = state.isSelectionMode
    val selectedIds = state.selectedImageIds

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .background(MaterialTheme.colorScheme.background)
            .padding(start = ScreenHorizontalPadding, end = ScreenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(GroupedListSpacing),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        itemsIndexed(items = state.images, key = { _, image -> image.id }) { index, image ->
            val isSelected = selectedIds.contains(image.id)
            ImageCard(
                modifier = Modifier.animateItem(
                    fadeInSpec = fadeSpec,
                    fadeOutSpec = fadeSpec,
                    placementSpec = placementSpec,
                ),
                image = image,
                isSelected = isSelected,
                selectedCount = if (isSelected) selectedIds.size else 0,
                isSelectionMode = isSelectionMode,
                isCompareReady = selectedIds.size == 2,
                cornerRole = CornerRole.forPosition(
                    if (strengthVisible) index + 2 else index + 1,
                    accountForSlider,
                ),
                swapSwipeActions = state.swapSwipeActions,
                actions = cardActions,
            )
        }
    }
}

@Stable
class ImageCardActions(
    val onProcess: (String?) -> Unit,
    val onToggleSelection: (String) -> Unit,
    val onClearSelection: () -> Unit,
    val onRequestSave: (List<String>, Boolean) -> Boolean,
    val onRequestRemoval: (List<String>) -> Unit,
    val onCancelProcessing: (String) -> Unit,
    val onCancelQueued: (String) -> Unit,
    val isCurrent: (String) -> Boolean,
    val onSaveSelection: () -> Unit,
    val onRemoveSelection: () -> Unit,
    val onCompareSelection: () -> Unit,
    val onImportOutput: (String) -> Unit,
    val onOpenImage: (ImageMode) -> Unit,
    val onNavigateToBrisque: (String) -> Unit,
)
