/*
 * SPDX-FileCopyrightText: 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.data

import android.graphics.Bitmap
import android.os.Build

enum class ExportFormat(
    val label: String,
    val extension: String,
    val mime: String,
) {
    JPEG("JPEG", "jpg", "image/jpeg"), WEBP(
        "WebP", "webp", "image/webp"
    ),
    PNG("PNG", "png", "image/png");

    val supportsQuality: Boolean get() = this != PNG

    @Suppress("DEPRECATION")
    fun compressFormat(quality: Int): Bitmap.CompressFormat = when (this) {
        JPEG -> Bitmap.CompressFormat.JPEG
        PNG -> Bitmap.CompressFormat.PNG
        WEBP -> if (quality >= ExportOptions.MAX_QUALITY && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSLESS
        } else {
            Bitmap.CompressFormat.WEBP
        }
    }
}

data class ExportOptions(
    val format: ExportFormat = ExportFormat.PNG,
    val quality: Int = DEFAULT_QUALITY,
) {
    val effectiveQuality: Int
        get() = if (format.supportsQuality) quality.coerceIn(
            MIN_QUALITY, MAX_QUALITY
        ) else MAX_QUALITY

    companion object {
        const val MIN_QUALITY = 10
        const val MAX_QUALITY = 100
        const val QUALITY_STEP = 10
        const val DEFAULT_QUALITY = 90
        internal const val QUALITY_STEPS =
            (MAX_QUALITY - MIN_QUALITY) / QUALITY_STEP - 1
    }
}
