/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.processing

import android.graphics.Bitmap
import com.je.dejpeg.BuildConfig
import com.je.dejpeg.utils.ImageLoadingHelper
import com.je.dejpeg.utils.ImageSource
import com.je.dejpeg.utils.PortableFloatMap
import com.je.dejpeg.utils.recycleIfNeeded
import java.io.File

class OIDNProcessor {
    companion object {
        init {
            if (BuildConfig.OIDN_ENABLED) {
                System.loadLibrary("oidn_jni")
            }
        }
    }

    private external fun nativeDenoise(
        color: FloatArray,
        width: Int,
        height: Int,
        weightsPath: String?,
        numThreads: Int,
        quality: Int,
        maxMemoryMB: Int,
        hdr: Boolean,
        srgb: Boolean,
        inputScale: Float
    ): FloatArray?

    fun run(file: File, params: ProcessingParams.OIDN): Bitmap {
        val source = ImageLoadingHelper.loadBitmap(ImageSource.FromFile(file))
            ?: throw IllegalStateException("Failed to decode bitmap")
        try {
            val (pfm, alphaBuf) = PortableFloatMap.fromBitmap(source)
            val denoised = nativeDenoise(
                pfm.pixels,
                pfm.width,
                pfm.height,
                params.weightsPath,
                params.numThreads,
                params.quality,
                0,
                params.hdr,
                params.sRGB,
                params.inputScale
            ) ?: throw RuntimeException("Oidn native denoise failed (is a model loaded?)")
            return PortableFloatMap.toBitmap(
                denoised, pfm.width, pfm.height, alphaBuf, Bitmap.Config.ARGB_8888
            )
        } finally {
            source.recycleIfNeeded()
        }
    }
}
