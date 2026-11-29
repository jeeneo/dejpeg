/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.je.dejpeg.R
import com.je.dejpeg.data.ExportFormat
import com.je.dejpeg.data.ExportOptions
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.data.SaveRequest
import kotlin.math.roundToInt

@Composable
fun StyledAlertDialog(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit,
    confirmButton: () -> Unit,
    dismissButton: () -> Unit,
    title: @Composable () -> Unit,
    contents: @Composable (() -> Unit)? = null,
    confirmButtonText: String = stringResource(R.string.ok),
    dismissButtonText: String = "",
    blocking: Boolean = false,
    icon: ImageVector? = null,
    confirmButtonColor: Color? = null,
    confirmEnabled: Boolean = true
) {
    AlertDialog(
        onDismissRequest = {
            if (blocking) {
                return@AlertDialog
            } else {
                onDismissRequest()
            }
        },
        modifier = modifier,
        shape = RoundedCornerShape(ScreenHorizontalPadding),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        icon = icon?.let {
            {
                Icon(
                    it, null, Modifier.size(32.dp), MaterialTheme.colorScheme.primary
                )
            }
        },
        title = title,
        text = contents,
        confirmButton = {
            MorphButton(
                label = confirmButtonText,
                enabled = confirmEnabled,
                onClick = { HapticPatterns.tap(); confirmButton() },
                colors = confirmButtonColor?.let { ButtonDefaults.buttonColors(containerColor = it) }
                    ?: ButtonDefaults.buttonColors())
        },
        dismissButton = {
            if (dismissButtonText.isNotEmpty()) {
                TextButton(
                    onClick = { HapticPatterns.tap(); dismissButton() }) {
                    Text(
                        dismissButtonText
                    )
                }
            }
        })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SaveImageDialog(
    title: String? = null,
    defaultFilename: String,
    initialFormat: ExportFormat = ExportOptions().format,
    initialQuality: Int = ExportOptions.DEFAULT_QUALITY,
    initialShowQuality: Boolean = false,
    batchOptions: Boolean = true,
    overwriteMode: Boolean = false,
    confirmLabel: String = stringResource(R.string.save),
    dismissLabel: String = stringResource(R.string.nope),
    onDismissRequest: () -> Unit,
    onSave: (SaveRequest) -> Unit,
) {
    var textState by remember(defaultFilename) {
        mutableStateOf(
            TextFieldValue(
                text = defaultFilename,
                selection = TextRange(0, defaultFilename.length),
            )
        )
    }
    var format by remember(initialFormat) { mutableStateOf(initialFormat) }
    var skipNext by remember { mutableStateOf(false) }
    var fileNameFocused by remember { mutableStateOf(false) }
    var showQuality by remember(initialShowQuality) { mutableStateOf(initialShowQuality) }
    val qualityState = rememberSliderState(
        value = initialQuality.toFloat(),
        steps = ExportOptions.QUALITY_STEPS,
        trackRange = ExportOptions.MIN_QUALITY.toFloat()..ExportOptions.MAX_QUALITY.toFloat(),
    )
    var dialogFocusManager by remember { mutableStateOf<FocusManager?>(null) }
    val title = title ?: if (showQuality && initialShowQuality) "Quality" else "Change filename"
    StyledAlertDialog(
        modifier = Modifier.pointerInput(Unit) {
            detectTapGestures { dialogFocusManager?.clearFocus() }
        },
        onDismissRequest = onDismissRequest,
        confirmButton = {
            onSave(
                SaveRequest(
                    name = textState.text,
                    disablePrompt = skipNext,
                    options = ExportOptions(
                        format = format,
                        quality = qualityState.value.roundToInt(),
                    ),
                )
            )
        },
        dismissButton = { onDismissRequest() },
        title = {
            Text(title)
        },
        contents = {
            val dialogFocus = LocalFocusManager.current
            SideEffect { dialogFocusManager = dialogFocus }
            val focusRequester = remember { FocusRequester() }
            LaunchedEffect(Unit) { focusRequester.requestFocus() }
            val imeVisible = WindowInsets.isImeVisible
            var wasImeVisible by remember { mutableStateOf(false) }
            LaunchedEffect(imeVisible) {
                if (wasImeVisible && !imeVisible) dialogFocusManager?.clearFocus()
                wasImeVisible = imeVisible
            }
            Column(verticalArrangement = Arrangement.spacedBy(GroupedListSpacing)) {
                AnimatedVisibility(
                    visible = showQuality && format.supportsQuality,
                    enter = expandVertically(
                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                    ) + fadeIn(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec()),
                    exit = shrinkVertically(
                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                    ) + fadeOut(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec()),
                ) {
                    QualityRow(qualityState)
                }

                OutlinedTextField(
                    value = textState,
                    onValueChange = { textState = it },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { dialogFocusManager?.clearFocus() }),
                    placeholder = { Text(stringResource(R.string.filename)) },
                    singleLine = true,
                    shape = RoundedCornerShape(48.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { fileNameFocused = it.isFocused },
                    trailingIcon = {
                        AnimatedVisibility(
                            visible = !fileNameFocused,
                            enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()),
                            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                        ) {
                            if (overwriteMode) {
                                Text(
                                    text = format.label,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(end = 16.dp),
                                )
                            } else {
                                FormatSelector(
                                    format = format,
                                    onFormatChange = { format = it },
                                    onLongPress = if (format.supportsQuality) {
                                        { showQuality = !showQuality }
                                    } else {
                                        null
                                    },
                                )
                            }
                        }
                    },
                    isError = overwriteMode,
                    supportingText = if (overwriteMode) {
                        { Text(stringResource(R.string.already_exists)) }
                    } else null,
                )
                if (batchOptions && !overwriteMode) {
                    BatchOptions(
                        skipNext = skipNext,
                        onSkipNextChange = { skipNext = it },
                    )
                }
            }
        },
        confirmButtonText = confirmLabel,
        dismissButtonText = dismissLabel,
        confirmEnabled = textState.text.isNotBlank(),
    )
}

@Composable
fun FormatSelector(
    format: ExportFormat,
    onFormatChange: (ExportFormat) -> Unit,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    onLongPress: (() -> Unit)? = null,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var longPressConsumed by remember { mutableStateOf(false) }
    val longPressCallback by rememberUpdatedState(onLongPress)
    val chevronRotation by animateFloatAsState(
        targetValue = if (menuExpanded) 180f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "chevronRotation",
    )
    Box {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = {
                    if (longPressConsumed) {
                        longPressConsumed = false
                        return@TextButton
                    }
                    HapticPatterns.tap()
                    onFormatChange(
                        ExportFormat.entries[(ExportFormat.entries.indexOf(format) + 1) % ExportFormat.entries.size]
                    )
                },
                colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
                modifier = if (onLongPress != null) {
                    Modifier.pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(pass = PointerEventPass.Initial)
                            val longPressed = withTimeoutOrNull(
                                viewConfiguration.longPressTimeoutMillis
                            ) {
                                var pressed: Boolean
                                do {
                                    pressed = awaitPointerEvent(
                                        pass = PointerEventPass.Initial
                                    ).changes.any { it.pressed }
                                } while (pressed)
                                false
                            } == null
                            if (longPressed) {
                                longPressConsumed = true
                                HapticPatterns.longPress()
                                longPressCallback?.invoke()
                            }
                        }
                    }
                } else {
                    Modifier
                },
            ) {
                Text(
                    text = format.label,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            IconButton(onClick = {
                HapticPatterns.tap()
                menuExpanded = true
            }) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.select_format),
                    modifier = Modifier.graphicsLayer { rotationZ = chevronRotation },
                )
            }
        }
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
        ) {
            ExportFormat.entries.forEach { option ->
                val isSelected = format == option
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    trailingIcon = {
                        if (isSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                        } else {
                            Box(Modifier.size(24.dp))
                        }
                    },
                    onClick = {
                        HapticPatterns.tap()
                        onFormatChange(option)
                        menuExpanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun QualityRow(state: SliderState) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .padding(top = 4.dp, bottom = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.quality),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.width(52.dp),
        )
        Slider(
            state = state,
            onValueChange = {
                HapticPatterns.tap()
                state.value = it
            },
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "${state.value.roundToInt()}",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.width(32.dp),
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun BatchOptions(
    skipNext: Boolean,
    onSkipNextChange: (Boolean) -> Unit,
) {
    val colors = ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
    Spacer(modifier = Modifier.height(10.dp))
    SegmentedListItem(
        colors = colors,
        shapes = segmentedListShapes(1, 1),
        onClick = { HapticPatterns.tap(); onSkipNextChange(!skipNext) },
        leadingContent = {
            Checkbox(
                checked = skipNext,
                onCheckedChange = { HapticPatterns.tap(); onSkipNextChange(it) },
                modifier = Modifier.size(32.dp),
            )
        },
    ) {
        Text(
            stringResource(R.string.dont_show_dialog),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PreparingShareDialog(
    progressText: String? = null,
    progress: Float? = null,
    title: String? = null,
) {
    val thickStrokeWidth = with(LocalDensity.current) { 8.dp.toPx() }
    val thickStroke = remember(thickStrokeWidth) {
        Stroke(width = thickStrokeWidth, cap = StrokeCap.Round)
    }
    BasicAlertDialog(
        onDismissRequest = {}, properties = DialogProperties(
            dismissOnBackPress = false, dismissOnClickOutside = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            modifier = Modifier.wrapContentSize()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(ScreenHorizontalPadding)
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(contentAlignment = Alignment.Center) {
                    ContainedLoadingIndicator(modifier = Modifier.size(80.dp))
                    if (progress != null) {
                        CircularWavyProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            modifier = Modifier.size(88.dp),
                            stroke = thickStroke,
                            trackStroke = thickStroke,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        CircularWavyProgressIndicator(
                            modifier = Modifier.size(88.dp),
                            stroke = thickStroke,
                            trackStroke = thickStroke,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                progressText?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun RemoveImageDialog(
    imageFilename: String?,
    count: Int = 1,
    onDismissRequest: () -> Unit,
    onDismissButton: (() -> Unit),
    onSaveAndRemove: () -> Unit
) {
    StyledAlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = { onSaveAndRemove() },
        dismissButton = { onDismissButton() },
        title = {
            Text(
                if (count > 1) stringResource(R.string.remove_images_title)
                else stringResource(R.string.remove_image_title)
            )
        },
        contents = {
            Text(
                if (count > 1) pluralStringResource(R.plurals.remove_images_question, count, count)
                else stringResource(R.string.remove_image_question, imageFilename.orEmpty())
            )
        },
        confirmButtonText = stringResource(R.string.save),
        dismissButtonText = stringResource(R.string.remove),
        confirmButtonColor = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun CancelProcessingDialog(
    imageFilename: String? = null, dismiss: () -> Unit, onConfirm: () -> Unit
) {
    StyledAlertDialog(
        onDismissRequest = dismiss,
        confirmButton = { onConfirm(); dismiss() },
        dismissButton = dismiss,
        title = { Text(stringResource(R.string.stop_processing_title)) },
        contents = {
            Text(
                if (imageFilename != null) {
                    stringResource(R.string.stop_processing_question, imageFilename)
                } else {
                    stringResource(R.string.stop_processing_all_question)
                }
            )
        },
        confirmButtonText = stringResource(R.string.yes_stop),
        dismissButtonText = stringResource(R.string.nope),
        confirmButtonColor = MaterialTheme.colorScheme.error
    )
}
