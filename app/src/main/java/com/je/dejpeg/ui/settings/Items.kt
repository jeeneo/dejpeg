/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.settings

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.je.dejpeg.R
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.ui.components.MorphButton
import com.je.dejpeg.ui.components.ScreenHorizontalPadding

@Composable
fun OnnxModelsDialog(
    onDelete: () -> Unit,
    onClose: () -> Unit,
    onInfo: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onClose,
        shape = RoundedCornerShape(ScreenHorizontalPadding),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = { Text(stringResource(R.string.onnx_models_message_title)) },
        text = { Text(stringResource(R.string.onnx_models_message)) },
        confirmButton = {
            MorphButton(
                onClick = { HapticPatterns.tap(); onDelete() },
                colors = ButtonDefaults.textButtonColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(stringResource(R.string.delete))
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = { HapticPatterns.tap(); onClose() },
                ) {
                    Text(stringResource(R.string.close))
                }
                TextButton(
                    onClick = { HapticPatterns.tap(); onInfo() },
                ) {
                    Text(stringResource(R.string.more_info))
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportProgressSheet(
    showImportProgress: MutableState<Boolean>,
    importProgress: Int,
    importError: MutableState<String?>,
) {
    if (showImportProgress.value) {
        ModalBottomSheet(onDismissRequest = {
            showImportProgress.value = false
            importError.value = null
        }) {
            Column(Modifier.padding(ScreenHorizontalPadding)) {
                Text(
                    stringResource(R.string.importing_model),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (importError.value != null) {
                    Text(
                        text = "${importError.value}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val animatedProgress by animateFloatAsState(
                        targetValue = importProgress.coerceIn(0, 100) / 100f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "import_progress"
                    )
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (importError.value == null) {
                    Text(
                        "${importProgress.coerceIn(0, 100)}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(ScreenHorizontalPadding))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = {
                        HapticPatterns.tap()
                        showImportProgress.value = false
                        importError.value = null
                    }) {
                        Text(
                            if (importError.value != null) stringResource(R.string.ok)
                            else stringResource(R.string.cancel)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelInfoSheet(
    modelInfoDialog: MutableState<Pair<String, String>?>,
) {
    modelInfoDialog.value?.let { (modelName, infoText) ->
        ModalBottomSheet(onDismissRequest = { modelInfoDialog.value = null }) {
            Column(Modifier.padding(ScreenHorizontalPadding)) {
                Text(
                    modelName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    makeAsLink(infoText),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }
}
