/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.je.dejpeg.R
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.ui.components.ScreenHorizontalPadding
import com.je.dejpeg.utils.ModelType

@Composable
fun ModeSettingsDialog(
    modelType: ModelType,
    settingsViewModel: SettingsViewModel,
    onDismiss: () -> Unit,
) {
    val colors = ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        selectedContainerColor = MaterialTheme.colorScheme.inversePrimary
    )
    val modeName = when (modelType) {
        ModelType.LITERT -> stringResource(R.string.settings_item_processing)
        ModelType.ONNX -> stringResource(R.string.settings_item_onnx_processing)
        ModelType.OIDN -> stringResource(R.string.oidn_settings)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(ScreenHorizontalPadding),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = { Text(stringResource(R.string.mode_settings_title, modeName)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                when (modelType) {
                    ModelType.LITERT -> LiteRTSettings(settingsViewModel, colors)
                    ModelType.ONNX -> ONNXSettings(settingsViewModel, colors)
                    ModelType.OIDN -> OidnSettings(settingsViewModel, colors)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                HapticPatterns.tap()
                onDismiss()
            }) {
                Text(stringResource(R.string.close))
            }
        },
    )
}
