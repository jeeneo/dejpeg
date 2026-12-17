/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.processing

import android.annotation.SuppressLint
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.test.check_circle
import com.example.test.info_i
import com.example.test.stop
import com.example.test.tune
import com.je.dejpeg.App
import com.je.dejpeg.R
import com.je.dejpeg.data.AppPreferences
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.data.icons.add
import com.je.dejpeg.data.icons.delete_forever
import com.je.dejpeg.data.icons.download_2
import com.je.dejpeg.data.icons.download_for_offline
import com.je.dejpeg.data.icons.keyboard_arrow_down
import com.je.dejpeg.data.icons.play_arrow
import com.je.dejpeg.data.icons.settings
import com.je.dejpeg.ui.components.CardWrapper
import com.je.dejpeg.ui.components.ExpandableHorizontalFloatingToolbar
import com.je.dejpeg.ui.components.GroupedListSpacing
import com.je.dejpeg.ui.components.MorphButton
import com.je.dejpeg.ui.components.SnackbarController
import com.je.dejpeg.ui.components.SnackbarDuration
import com.je.dejpeg.ui.components.SnackbarEvents
import com.je.dejpeg.ui.components.SwipeConfig
import com.je.dejpeg.ui.components.SwipeSide
import com.je.dejpeg.ui.components.segmentedListShapes
import com.je.dejpeg.ui.settings.AppSettingsDialog
import com.je.dejpeg.ui.settings.ImportProgressSheet
import com.je.dejpeg.ui.settings.ModeSettingsDialog
import com.je.dejpeg.ui.settings.ModelInfoSheet
import com.je.dejpeg.ui.settings.SettingsViewModel
import com.je.dejpeg.utils.ModelManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@SuppressLint("MissingHapticFeedback")
@Composable
fun BottomBar(
    settingsViewModel: SettingsViewModel,
    processingViewModel: ProcessingViewModel,
    modifier: Modifier = Modifier,
) {
    val modelManager = remember { ModelManager.get(App.ctx) }
    val scope = rememberCoroutineScope()
    val activeModel by settingsViewModel.activeModel.collectAsStateWithLifecycle()
    val importedModels by settingsViewModel.importedModels.collectAsStateWithLifecycle()
    val images by processingViewModel.images.collectAsStateWithLifecycle()
    val isProcessing by processingViewModel.isProcessing.collectAsStateWithLifecycle()
    val models = importedModels.flatMap { (type, names) -> names.map { name -> name to type } }
    val swapSwipeActions by processingViewModel.swapSwipeActions.collectAsStateWithLifecycle()
    val defaultSource by processingViewModel.defaultImageSource.collectAsStateWithLifecycle()
    val appPreferences = remember { AppPreferences() }
    val hasImages = images.isNotEmpty()
    var barExpanded by remember { mutableStateOf(false) }
    var sourceMenuExpanded by remember { mutableStateOf(false) }
    var setSourceAsDefault by remember { mutableStateOf(false) }
    val modelListScrollState = rememberScrollState()
    var activeModelOffset by remember { mutableIntStateOf(0) }
    LaunchedEffect(barExpanded, activeModelOffset) {
        if (barExpanded) modelListScrollState.scrollTo(activeModelOffset)
    }
    val fastFloat = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val backProgress = remember { Animatable(0f) }
    PredictiveBackHandler(enabled = barExpanded) { progress ->
        try {
            progress.collect { event -> backProgress.snapTo(event.progress) }
            barExpanded = false
            scope.launch { backProgress.animateTo(0f, fastFloat) }
        } catch (e: CancellationException) {
            scope.launch { backProgress.animateTo(0f, fastFloat) }
            throw e
        }
    }
    var showModeSettings by remember { mutableStateOf(false) }
    var showAppSettings by remember { mutableStateOf(false) }
    val modelInfoDialog = remember { mutableStateOf<Pair<String, String>?>(null) }
    val showImportProgress = remember { mutableStateOf(false) }
    var importProgress by remember { mutableIntStateOf(0) }
    val importError = remember { mutableStateOf<String?>(null) }
    val importedModelMessage = stringResource(R.string.imported_model)
    val cantSwitchModel = stringResource(R.string.cant_switch_model)
    val cantDeleteModel = stringResource(R.string.cant_delete_model)
    val modelPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            barExpanded = false
            showImportProgress.value = true
            importProgress = 0
            settingsViewModel.importModels(
                uris,
                onProgress = { importProgress = it },
                onSuccess = { name, _ ->
                    showImportProgress.value = false
                    scope.launch {
                        SnackbarController.pushEvent(
                            SnackbarEvents.MessageEvent(
                                message = importedModelMessage.format(name),
                                duration = SnackbarDuration.Short
                            )
                        )
                    }
                },
                onError = { error ->
                    importProgress = 0
                    importError.value = error
                })
        }
    }
    val openModelPicker: () -> Unit = { modelPickerLauncher.launch(arrayOf("*/*")) }
    val colors = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        if (isProcessing) colors.errorContainer else colors.secondaryContainer, label = "primary_bg"
    )
    val contentColor by animateColorAsState(
        if (isProcessing) colors.onErrorContainer else colors.onSecondaryContainer,
        label = "primary_fg"
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (barExpanded) -180f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "menu_chevron",
    )
    val fastOffset = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()
    val onPrimary: () -> Unit = {
        if (isProcessing) processingViewModel.requestCancelAll()
        else processingViewModel.process(null)
    }
    val uriHandler = LocalUriHandler.current
    val itemColors = ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    )
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val isWide = maxWidth >= WideMenuBreakpoint
        if (barExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { HapticPatterns.tap(); barExpanded = false },
            )
        }
        ExpandableHorizontalFloatingToolbar(
            backProgress = { backProgress.value },
            colors = FloatingToolbarDefaults.standardFloatingToolbarColors(),
            expanded = barExpanded,
            content = {
                Row {
                    if (hasImages) {
                        Spacer(Modifier.width(4.dp))
                        MorphButton(
                            onClick = { HapticPatterns.tap(); onPrimary() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = containerColor,
                                contentColor = contentColor,
                            ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                listOf(true, false).forEach { state ->
                                    Box(
                                        Modifier.alpha(0f)
                                    ) {
                                        ButtonContent(state)
                                    }
                                }
                                AnimatedContent(
                                    targetState = isProcessing,
                                    transitionSpec = {
                                        ((fadeIn(fastFloat) + slideInVertically(fastOffset) { it / 2 }) togetherWith (fadeOut(
                                            fastFloat
                                        ) + slideOutVertically(fastOffset) { -it / 2 })).using(
                                            SizeTransform(clip = false) { _, _ -> snap() })
                                    },
                                    contentAlignment = Alignment.Center,
                                    label = "primary_content",
                                ) { processing ->
                                    ButtonContent(processing)
                                }
                            }
                        }
                    }
                    if (barExpanded) Spacer(Modifier.weight(1f))
                    IconButton(onClick = {
                        HapticPatterns.tap()
                        barExpanded = !barExpanded
                    }) {
                        Icon(
                            imageVector = keyboard_arrow_down,
                            contentDescription = stringResource(R.string.model_options),
                            modifier = Modifier.rotate(chevronRotation),
                        )
                    }
                }
            },
            scrollableContentScrollState = modelListScrollState,
            scrollableExpandedContent = if (models.isEmpty()) null else {
                {
                    models.forEachIndexed { index, (modelName, modelType) ->
                        val isActive =
                            activeModel.type == modelType && activeModel.modelName == modelName
                        key(modelName, modelType) {
                            CardWrapper(
                                modifier = if (isActive) {
                                    Modifier.onGloballyPositioned {
                                        activeModelOffset = it.positionInParent().y.roundToInt()
                                    }
                                } else {
                                    Modifier
                                },
                                config = SwipeConfig(
                                    right = SwipeSide(
                                        action = {
                                            HapticPatterns.tap()
                                            modelManager.getModelInfo(modelName)?.let { info ->
                                                modelInfoDialog.value = modelName to info
                                            }
                                            null
                                        },
                                        imageVector = info_i,
                                        iconTint = MaterialTheme.colorScheme.tertiary,
                                    ),
                                    left = SwipeSide(
                                        action = {
                                            HapticPatterns.tap()
                                            if (isProcessing) {
                                                scope.launch {
                                                    SnackbarController.pushEvent(
                                                        SnackbarEvents.MessageEvent(
                                                            message = cantDeleteModel,
                                                            duration = SnackbarDuration.Short
                                                        )
                                                    )
                                                }
                                                null
                                            } else {
                                                {
                                                    settingsViewModel.deleteModel(
                                                        modelName, modelType
                                                    )
                                                }
                                            }
                                        },
                                        imageVector = delete_forever,
                                        iconTint = MaterialTheme.colorScheme.error,
                                    ),
                                    swap = swapSwipeActions,
                                ),
                            ) {
                                SegmentedListItem(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = itemColors,
                                    selected = isActive,
                                    shapes = segmentedListShapes(index + 1, models.size),
                                    onClick = {
                                        HapticPatterns.tap()
                                        if (!isActive) barExpanded = false
                                        if (isProcessing) {
                                            scope.launch {
                                                SnackbarController.pushEvent(
                                                    SnackbarEvents.MessageEvent(
                                                        message = cantSwitchModel,
                                                        duration = SnackbarDuration.Short
                                                    )
                                                )
                                            }
                                        } else {
                                            settingsViewModel.setActiveModel(modelName)
                                        }
                                    },
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(
                                            ListSectionSpacing
                                        ),
                                    ) {
                                        if (isActive) {
                                            Icon(
                                                imageVector = check_circle,
                                                contentDescription = null
                                            )
                                        }
                                        Text(
                                            modelName,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        IconButton(
                                            onClick = {
                                                HapticPatterns.tap()
                                                if (isProcessing) {
                                                    scope.launch {
                                                        SnackbarController.pushEvent(
                                                            SnackbarEvents.MessageEvent(
                                                                message = cantDeleteModel,
                                                                duration = SnackbarDuration.Short
                                                            )
                                                        )
                                                    }
                                                } else {
                                                    settingsViewModel.deleteModel(
                                                        modelName, modelType
                                                    )
                                                }
                                            }, modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = delete_forever,
                                                contentDescription = stringResource(R.string.delete),
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(21.dp)
                                            )
                                        }
                                        modelManager.getModelInfo(modelName)?.let { info ->
                                            IconButton(
                                                onClick = {
                                                    HapticPatterns.tap()
                                                    modelInfoDialog.value = modelName to info
                                                }, modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    com.je.dejpeg.data.icons.info,
                                                    contentDescription = stringResource(R.string.info),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(21.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (index < models.lastIndex) {
                            Spacer(Modifier.height(GroupedListSpacing))
                        }
                    }
                }
            },
            expandedContent = {
                val canModel = activeModel.type != null
                val firstOfPair = segmentedListShapes(1, 2)
                val lastOfPair = segmentedListShapes(2, 2)
                val soloShape = segmentedListShapes(1, 1)
                val settingsShapes = if (canModel) lastOfPair else soloShape
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(GroupedListSpacing),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(GroupedListSpacing),
                        ) {
                            MenuItem(
                                imageVector = add,
                                label = stringResource(R.string.import_model_text),
                                shapes = firstOfPair
                            ) {
                                HapticPatterns.tap()
                                openModelPicker()
                            }
                            MenuItem(
                                imageVector = download_2,
                                label = stringResource(R.string.download),
                                shapes = lastOfPair
                            ) {
                                HapticPatterns.tap()
                                barExpanded = false
                                uriHandler.openUri("https://codeberg.org/dryerlint/dejpeg/src/branch/main/models")
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(GroupedListSpacing),
                        ) {
                            if (canModel) {
                                MenuItem(
                                    imageVector = tune,
                                    label = stringResource(R.string.model_options),
                                    shapes = firstOfPair
                                ) {
                                    HapticPatterns.tap()
                                    showModeSettings = true
                                }
                            }
                            MenuItem(
                                imageVector = settings,
                                label = stringResource(R.string.settings),
                                shapes = settingsShapes
                            ) {
                                HapticPatterns.tap()
                                showAppSettings = true
                            }
                        }
                    }
                } else {
                    MenuItem(
                        imageVector = add,
                        label = stringResource(R.string.import_model_text),
                        shapes = firstOfPair
                    ) {
                        HapticPatterns.tap()
                        openModelPicker()
                    }
                    Spacer(Modifier.height(GroupedListSpacing))
                    MenuItem(
                        imageVector = download_2,
                        label = stringResource(R.string.download),
                        shapes = lastOfPair
                    ) {
                        HapticPatterns.tap()
                        barExpanded = false
                        uriHandler.openUri("https://codeberg.org/dryerlint/dejpeg/src/branch/main/models")
                    }
                    Spacer(Modifier.height(ListSectionSpacing))
                    if (canModel) {
                        MenuItem(
                            imageVector = tune,
                            label = stringResource(R.string.model_options),
                            shapes = firstOfPair
                        ) {
                            HapticPatterns.tap()
                            showModeSettings = true
                        }
                        Spacer(Modifier.height(GroupedListSpacing))
                    }
                    MenuItem(
                        imageVector = settings,
                        label = stringResource(R.string.settings),
                        shapes = settingsShapes
                    ) {
                        HapticPatterns.tap()
                        showAppSettings = true
                    }
                }
            },
            floatingActionButton = {
                val interactionSource = remember { MutableInteractionSource() }
                val fabColors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                    fabContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
                val shape = FloatingActionButtonDefaults.shape
                val addImagesLabel = stringResource(R.string.add_images)
                Box {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = shape,
                        color = fabColors.fabContainerColor,
                        contentColor = fabColors.fabContentColor,
                        tonalElevation = 3.dp,
                        shadowElevation = 3.dp,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(shape)
                                .combinedClickable(
                                    interactionSource = interactionSource,
                                    indication = LocalIndication.current,
                                    role = Role.Button,
                                    onClickLabel = addImagesLabel,
                                    onClick = {
                                        HapticPatterns.tap()
                                        val source = defaultSource
                                        if (source == null) sourceMenuExpanded = true
                                        else processingViewModel.onSourcePicked(source)
                                    },
                                    onLongClick = {
                                        HapticPatterns.longPress()
                                        sourceMenuExpanded = true
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            val source = defaultSource
                            if (source == null) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = addImagesLabel,
                                )
                            } else {
                                Icon(source.icon(), contentDescription = addImagesLabel)
                            }
                        }
                    }
                    DropdownMenu(
                        expanded = sourceMenuExpanded,
                        onDismissRequest = { sourceMenuExpanded = false },
                    ) {
                        ImportSourceMenu(
                            defaultSource = defaultSource,
                            setAsDefault = setSourceAsDefault,
                            onSetAsDefaultChange = { setSourceAsDefault = it },
                            onPick = { source ->
                                sourceMenuExpanded = false
                                processingViewModel.onSourcePicked(source)
                            },
                        )
                    }
                }
            },
        )
    }
    ImportProgressSheet(
        showImportProgress = showImportProgress,
        importProgress = importProgress,
        importError = importError,
    )
    if (showModeSettings) {
        activeModel.type?.let { type ->
            ModeSettingsDialog(
                modelType = type,
                settingsViewModel = settingsViewModel,
                onDismiss = { showModeSettings = false },
            )
        }
    }
    ModelInfoSheet(modelInfoDialog = modelInfoDialog)
    if (showAppSettings) {
        AppSettingsDialog(
            swapSwipeActions = swapSwipeActions,
            onSwapSwipeActionsChange = { appPreferences.saveSwapSwipeActions(it) },
            onDismiss = { showAppSettings = false },
        )
    }
}

private val ListSectionSpacing = 8.dp
private val WideMenuBreakpoint = 460.dp

@Composable
private fun MenuItem(
    modifier: Modifier = Modifier,
    imageVector: ImageVector,
    label: String,
    shapes: ListItemShapes,
    onClick: () -> Unit,
) {
    SegmentedListItem(
        modifier = modifier,
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        shapes = shapes,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ListSectionSpacing),
        ) {
            Icon(imageVector, contentDescription = null)
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ButtonContent(processing: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (processing) stop else play_arrow,
            contentDescription = null,
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = stringResource(if (processing) R.string.cancel else R.string.process),
            maxLines = 1,
        )
    }
}
