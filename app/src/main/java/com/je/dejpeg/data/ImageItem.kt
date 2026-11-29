/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.data

import android.graphics.Bitmap
import android.net.Uri
import com.je.dejpeg.utils.Thumbnail
import com.je.dejpeg.utils.modelSuffix
import com.je.dejpeg.utils.withoutExtension
import java.io.File

sealed interface CardState {
    data object Idle : CardState
    data object Complete : CardState
    data object Cancelled : CardState
    data object Failed : CardState
    data object Stale : CardState
    data class Processing(val chunkProgress: Float?) : CardState
}

sealed interface ImageStatus {
    data object Idle : ImageStatus
    data object Queued : ImageStatus
    data class Running(
        val done: Int = 0,
        val total: Int = 0,
        val creatingGPU: Boolean = false,
    ) : ImageStatus

    data object Merging : ImageStatus
    data object Cancelling : ImageStatus
    data object Failed : ImageStatus
    data object Cancelled : ImageStatus
}

data class ImageItem(
    val id: String,
    val uri: Uri?,
    val filename: String,
    val thumbnailBitmap: Bitmap,
    val sourceWidth: Int,
    val sourceHeight: Int,
    val outputBitmap: Bitmap? = null,
    val outputPath: String? = null,
    val processedWith: String? = null,
    val status: ImageStatus = ImageStatus.Idle,
    val hasBeenSaved: Boolean = false,
    val isOutputStale: Boolean = false,
    val hasBeenViewed: Boolean = false,
) {
    val outputFile: File?
        get() = outputPath?.let(::File)?.takeIf(File::isFile)
    val hasOutput: Boolean
        get() = outputFile != null || outputBitmap != null
    val size: String
        get() = "${sourceWidth}x${sourceHeight}"
    val baseName: String
        get() = withoutExtension(filename)
    val exportName: String
        get() = baseName + modelSuffix(processedWith)

    val isProcessing: Boolean
        get() = when (status) {
            ImageStatus.Queued, ImageStatus.Merging, ImageStatus.Cancelling, is ImageStatus.Running -> true

            else -> false
        }

    val cardState: CardState
        get() = when (val current = status) {
            ImageStatus.Queued, ImageStatus.Merging, ImageStatus.Cancelling -> CardState.Processing(
                null
            )

            is ImageStatus.Running -> CardState.Processing(if (current.total > 1) current.done.toFloat() / current.total else null)

            ImageStatus.Failed -> CardState.Failed
            ImageStatus.Cancelled -> CardState.Cancelled
            ImageStatus.Idle -> when {
                hasOutput && isOutputStale -> CardState.Stale
                hasOutput -> CardState.Complete
                else -> CardState.Idle
            }
        }

    companion object {
        internal fun fromThumbnail(
            id: String,
            uri: Uri?,
            filename: String,
            thumbnail: Thumbnail,
            outputBitmap: Bitmap? = null,
            outputPath: String? = null,
            processedWith: String? = null,
            hasBeenSaved: Boolean = false,
        ): ImageItem = ImageItem(
            id = id,
            uri = uri,
            filename = filename,
            thumbnailBitmap = thumbnail.bitmap,
            sourceWidth = thumbnail.sourceWidth,
            sourceHeight = thumbnail.sourceHeight,
            outputBitmap = outputBitmap,
            outputPath = outputPath,
            processedWith = processedWith,
            hasBeenSaved = hasBeenSaved,
        )
    }
}
