/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.je.dejpeg.R
import com.je.dejpeg.data.ExportFormat
import com.je.dejpeg.data.ExportOptions
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.data.SaveRequest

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
                enabled = confirmEnabled,
                onClick = { HapticPatterns.tap(); confirmButton() },
                colors = confirmButtonColor?.let { ButtonDefaults.buttonColors(containerColor = it) }
                    ?: ButtonDefaults.buttonColors()) {
                Text(confirmButtonText)
            }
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
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SaveImageDialog(
    defaultFilename: String,
    initialFormat: ExportFormat = ExportOptions().format,
    initialQuality: Int = ExportOptions.DEFAULT_QUALITY,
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
    var dialogFocusManager by remember { mutableStateOf<FocusManager?>(null) }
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
                        quality = initialQuality,
                    ),
                )
            )
        },
        dismissButton = { onDismissRequest() },
        title = {
            Text("Change filename")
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
                        if (overwriteMode) {
                            Text(
                                text = format.label,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(end = 16.dp),
                            )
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
