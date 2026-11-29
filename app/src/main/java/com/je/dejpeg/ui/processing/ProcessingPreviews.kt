/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.ui.processing

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.graphics.createBitmap
import com.je.dejpeg.data.AppTheme
import com.je.dejpeg.data.ImageItem
import com.je.dejpeg.data.ImageStatus
import com.je.dejpeg.data.SaveState
import com.je.dejpeg.ui.settings.ActiveModel
import com.je.dejpeg.utils.ModelType

@Preview(
    name = "Processing (portrait)",
    showBackground = true,
    widthDp = 412,
    heightDp = 915,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
@Preview(
    name = "Processing (landscape)",
    showBackground = true,
    widthDp = 915,
    heightDp = 412,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
@Composable
private fun ProcessingScreenSettingsExpandedPreview() {
    val images = remember {
        listOf(
            previewImageItem(
                id = "preview-1",
                filename = "photo.jpg",
                sourceWidth = 2, sourceHeight = 2,
                color = android.graphics.Color.rgb(56, 92, 128),
                outputColor = android.graphics.Color.rgb(78, 124, 168),
            ),
            previewImageItem(
                id = "preview-2",
                filename = "pixel.jpg",
                sourceWidth = 1, sourceHeight = 1,
                color = android.graphics.Color.rgb(112, 82, 60),
                status = ImageStatus.Running(done = 3, total = 8),
            ),
            previewImageItem(
                id = "preview-3",
                filename = "image.jpg",
                sourceWidth = 3, sourceHeight = 2,
                color = android.graphics.Color.rgb(64, 104, 72),
            ),
        )
    }
    val actions = remember {
        ProcessingActions(
            onProcess = {},
            onRequestCancel = {},
            onConfirmDialog = {},
            onDismissDialog = {},
            onPickSource = {},
            onConfirmSave = {},
            onConfirmOverwrite = {},
            onConfirmRemoval = {},
            onToggleSelection = {},
            onClearSelection = {},
            onRequestSave = { _, _ -> false },
            onRequestRemoval = {},
            onCancelQueued = {},
            onSaveSelection = {},
            onRemoveSelection = {},
            onCompareSelection = {},
            onImportOutput = {},
            onOpenImage = {},
            onOpenBrisque = {},
            onFbcnnStrengthChange = {},
            onOidnScaleChange = {},
            isCurrent = { false },
        )
    }

    AppTheme {
        ProcessingScreenContent(
            state = ProcessingScreenState(
                images = images,
                isLoadingImages = false,
                loadingImagesProgress = null,
                selectedImageIds = emptyList(),
                dialog = null,
                saveState = SaveState.Idle,
                isProcessing = false,
                fbcnnStrength = 50f,
                activeModel = ActiveModel(ModelType.LITERT, "fbcnn"),
                oidnInputScale = 0f,
                swapSwipeActions = false,
            ),
            actions = actions,
        )
    }
}

private fun previewImageItem(
    id: String,
    filename: String,
    sourceWidth: Int,
    sourceHeight: Int,
    color: Int,
    outputColor: Int? = null,
    status: ImageStatus = ImageStatus.Idle,
): ImageItem {
    val input = createBitmap(160, 120).apply {
        eraseColor(color)
    }
    val output = outputColor?.let { outputTint ->
        createBitmap(160, 120).apply {
            eraseColor(outputTint)
        }
    }
    return ImageItem(
        id = id,
        uri = null,
        filename = filename,
        thumbnailBitmap = input,
        outputBitmap = output,
        sourceWidth = sourceWidth,
        sourceHeight = sourceHeight,
        status = status,
    )
}
