/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.processing.onnx

import android.graphics.Bitmap
import com.je.dejpeg.processing.ProcessingParams
import java.io.File

interface OnnxRunner {
    fun run(
        file: File,
        params: ProcessingParams.ONNX,
        onProgress: (done: Int, total: Int) -> Unit,
        onMerging: () -> Unit,
    ): Bitmap
}
