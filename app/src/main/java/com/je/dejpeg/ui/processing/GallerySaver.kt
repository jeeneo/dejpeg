/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.processing

import android.content.Context
import com.je.dejpeg.R
import com.je.dejpeg.data.ExportOptions
import com.je.dejpeg.data.ImageRepository
import com.je.dejpeg.utils.ImageActions
import java.io.File
import java.io.IOException
import java.util.Locale

internal data class SaveOutcome(val savedCount: Int, val error: String?)

internal class GallerySaver(
    private val context: Context,
    private val repository: ImageRepository,
    private val save: suspend (
        file: File,
        filename: String,
        overwrite: Boolean,
        options: ExportOptions,
    ) -> Result<Unit> = { file, filename, overwrite, options ->
        ImageActions.saveImage(
            context = context,
            file = file,
            filename = filename,
            overwrite = overwrite,
            options = options,
        )
    },
) {
    suspend fun saveAll(
        imageIds: List<String>,
        baseFilename: String?,
        overwrite: Boolean,
        options: ExportOptions = ExportOptions(),
        onProgress: (completed: Int, total: Int) -> Unit = { _, _ -> },
    ): SaveOutcome {
        val targets = imageIds.mapNotNull { id ->
            repository.getImageById(id)?.takeIf { it.hasOutput }
        }
        if (targets.isEmpty()) return SaveOutcome(savedCount = 0, error = null)

        var savedCount = 0
        var error: String? = null
        val usedBatchNames = mutableSetOf<String>()
        val chosen = baseFilename?.takeIf { it.isNotBlank() }
        onProgress(0, targets.size)
        for ((index, image) in targets.withIndex()) {
            val base = chosen ?: image.exportName
            val name = if (targets.size > 1) uniqueBatchFilename(base, usedBatchNames) else base
            onProgress(index + 1, targets.size)
            val outputFile = image.outputFile
            val result = if (outputFile != null) {
                save(outputFile, name, overwrite, options)
            } else {
                Result.failure(IOException(context.getString(R.string.error_output_missing)))
            }
            result.onSuccess {
                repository.markImageAsSaved(image.id)
                savedCount++
            }.onFailure { failure ->
                if (error == null) error = failure.message.orEmpty()
            }
        }
        return SaveOutcome(savedCount, error)
    }
}

internal fun uniqueBatchFilename(filename: String, usedNames: MutableSet<String>): String {
    val key = filename.lowercase(Locale.ROOT)
    if (usedNames.add(key)) return filename
    var suffix = 2
    var candidate = "${filename}_$suffix"
    while (!usedNames.add(candidate.lowercase(Locale.ROOT))) {
        suffix++
        candidate = "${filename}_$suffix"
    }
    return candidate
}
