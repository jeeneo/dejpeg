/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.ui.processing

import android.content.ClipData
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.je.dejpeg.R
import com.je.dejpeg.data.SaveRequest
import com.je.dejpeg.data.SaveState
import com.je.dejpeg.ui.components.CancelProcessingDialog
import com.je.dejpeg.ui.components.RemoveImageDialog
import com.je.dejpeg.ui.components.SaveImageDialog
import com.je.dejpeg.ui.components.StyledAlertDialog
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SaveProgressDialog(saveState: SaveState.Saving) {
    val progress = if (saveState.total > 0) saveState.current.toFloat() / saveState.total.toFloat()
    else 0f
    val thickStrokeWidth = with(LocalDensity.current) { 8.dp.toPx() }
    val thickStroke = remember(thickStrokeWidth) {
        Stroke(width = thickStrokeWidth, cap = StrokeCap.Round)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress, animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessVeryLow,
            visibilityThreshold = 1f / 1000f
        ), label = "save_progress"
    )
    BasicAlertDialog(
        onDismissRequest = {}, properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ), content = {
            Box(
                modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    tonalElevation = 6.dp,
                    modifier = Modifier.size(240.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            stringResource(R.string.saving_images),
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                        Box(
                            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    ContainedLoadingIndicator(
                                        modifier = Modifier.size(80.dp)
                                    )
                                    if (saveState.total > 1) {
                                        CircularWavyProgressIndicator(
                                            progress = { animatedProgress },
                                            modifier = Modifier.size(88.dp),
                                            stroke = thickStroke,
                                            trackStroke = thickStroke,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    } else {
                                        CircularWavyProgressIndicator(
                                            modifier = Modifier.size(88.dp),
                                            stroke = thickStroke,
                                            trackStroke = thickStroke,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                                if (saveState.total > 1) {
                                    Text(
                                        stringResource(
                                            R.string.saving_image_progress,
                                            saveState.current,
                                            saveState.total
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        })
}

@Immutable
data class ProcessingDialogActions(
    val onConfirm: () -> Unit = {},
    val onDismiss: () -> Unit = {},
    val onConfirmSave: (SaveRequest) -> Unit = {},
    val onConfirmOverwrite: (String) -> Unit = {},
    val onConfirmRemoval: (Boolean) -> Unit = {},
)

@Composable
fun ProcessingDialogHost(
    dialog: ProcessingDialog?,
    saveState: SaveState,
    actions: ProcessingDialogActions,
) {
    when (dialog) {
        is ProcessingDialog.CancelImage -> CancelProcessingDialog(
            imageFilename = dialog.filename,
            dismiss = actions.onDismiss,
            onConfirm = actions.onConfirm,
        )

        ProcessingDialog.CancelAll -> CancelProcessingDialog(
            imageFilename = null,
            dismiss = actions.onDismiss,
            onConfirm = actions.onConfirm,
        )

        is ProcessingDialog.Error -> ErrorDialog(
            title = stringResource(dialog.titleRes),
            message = dialog.message,
            copyText = stringResource(R.string.copy),
            onDismiss = actions.onDismiss,
        )

        ProcessingDialog.GpuCacheCreating -> ErrorDialog(
            title = stringResource(R.string.gpu_cache_title),
            message = stringResource(R.string.gpu_cache_text),
            onDismiss = actions.onDismiss,
        )

        is ProcessingDialog.SaveOptions -> SaveImageDialog(
            title = stringResource(R.string.save_image),
            defaultFilename = dialog.defaultFilename,
            overwriteMode = false,
            onDismissRequest = actions.onDismiss,
            onSave = actions.onConfirmSave,
        )

        is ProcessingDialog.ConfirmOverwrite -> SaveImageDialog(
            title = stringResource(R.string.overwrite_image),
            defaultFilename = dialog.filename,
            initialFormat = dialog.options.format,
            initialQuality = dialog.options.quality,
            overwriteMode = true,
            onDismissRequest = actions.onDismiss,
            onSave = { request -> actions.onConfirmOverwrite(request.name.orEmpty()) },
        )

        is ProcessingDialog.ConfirmRemoval -> RemoveImageDialog(
            imageFilename = dialog.filename,
            count = dialog.imageIds.size,
            onDismissRequest = actions.onDismiss,
            onDismissButton = { actions.onConfirmRemoval(false) },
            onSaveAndRemove = { actions.onConfirmRemoval(true) },
        )

        null -> Unit
    }
    if (dialog !is ProcessingDialog.Error || !dialog.isSaveError) {
        (saveState as? SaveState.Saving)?.let { SaveProgressDialog(it) }
    }
}

@Composable
private fun ErrorDialog(
    title: String,
    message: String,
    copyText: String? = null,
    onDismiss: () -> Unit,
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    StyledAlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = onDismiss,
        dismissButton = {
            scope.launch {
                try {
                    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(null, message)))
                } finally {
                    onDismiss()
                }
            }
        },
        title = { Text(title) },
        contents = { Text(message) },
        confirmButtonText = stringResource(R.string.ok),
        dismissButtonText = copyText.orEmpty(),
    )
}
