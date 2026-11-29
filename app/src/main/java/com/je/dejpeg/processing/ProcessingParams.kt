/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.processing

import android.os.Parcelable
import com.je.dejpeg.data.AppPreferences
import kotlinx.parcelize.Parcelize

@Suppress("SpellCheckingInspection")
sealed interface ProcessingParams : Parcelable {
    @Parcelize
    data class LiteRT(
        val modelPath: String,
        val strength: Float = 50f,
        val overlapSize: Int = AppPreferences.DEFAULT_OVERLAP_SIZE,
        val parallelChunks: Int = AppPreferences.DEFAULT_PARALLEL_CHUNKS,
        val useGpu: Boolean = true,
    ) : ProcessingParams

    @Parcelize
    data class ONNX(
        val modelPath: String,
        val strength: Float = 50f,
        val chunkSize: Int = AppPreferences.DEFAULT_CHUNK_SIZE,
        val overlapSize: Int = AppPreferences.DEFAULT_OVERLAP_SIZE,
        val onnxDeviceThreads: Int = AppPreferences.DEFAULT_ONNX_DEVICE_THREADS,
    ) : ProcessingParams

    @Parcelize
    data class OIDN(
        val weightsPath: String? = null,
        val hdr: Boolean = false,
        val sRGB: Boolean = false,
        val quality: Int = 0,
        val numThreads: Int = 0,
        val inputScale: Float = 0f,
    ) : ProcessingParams
}
