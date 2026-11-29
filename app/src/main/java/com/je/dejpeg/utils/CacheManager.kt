/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object CacheManager {
    private const val TAG = "CacheManager"
    private const val UNPROCESSED_SUFFIX = "_unprocessed"
    private const val OUTPUTS_DIR = "outputs"
    private const val PROCESSED_SUFFIX = "_processed.png"
    private const val SHARE_SUFFIX = "_share"
    private const val LEGACY_SHARE_FILE = "shared_image.png"

    fun clearAbandonedImages(context: Context) {
        abandonedImages(context).forEach { file ->
            if (file.delete()) {
                Log.d(TAG, "Deleted abandoned image: ${file.name}")
            }
        }
    }

    suspend fun saveUnprocessedImage(context: Context, imageId: String, uri: Uri): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val extension = getFileExtension(context, uri)
                val file = File(context.cacheDir, "${imageId}${UNPROCESSED_SUFFIX}.${extension}")
                if (file.exists()) {
                    Log.d(
                        TAG,
                        "Unprocessed image already exists for given imageId ($imageId), skipping save: ${file.name}"
                    )
                    return@withContext true
                }
                val copied = context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                    true
                } ?: false
                if (copied) {
                    Log.d(TAG, "Saved unprocessed for restore: ${file.name}")
                } else {
                    Log.e(TAG, "Failed to save unprocessed image for $imageId: source unavailable")
                }
                copied
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save unprocessed image for $imageId", e)
                false
            }
        }

    private fun getFileExtension(context: Context, uri: Uri): String {
        val path = uri.path
        if (path != null) {
            val ext = path.substringAfterLast('.', "")
            if (ext.isNotEmpty() && ext.length <= 4) {
                return ext.lowercase()
            }
        }
        val mimeType = context.contentResolver.getType(uri)
        return when (mimeType) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
    }

    fun deleteImageFiles(context: Context, imageId: String) {
        context.cacheDir.listFiles()?.forEach { file ->
            if (file.name.startsWith("${imageId}${UNPROCESSED_SUFFIX}.")) {
                if (file.delete()) {
                    Log.d(TAG, "Deleted unprocessed image cache: ${file.name}")
                }
            }
        }
        val outputFile = getOutputFile(context, imageId)
        if (outputFile.exists() && outputFile.delete()) {
            Log.d(TAG, "Deleted processed output: ${outputFile.name}")
        }
    }

    fun getRecoveryImages(context: Context): List<Pair<String, File>> {
        val result = mutableListOf<Pair<String, File>>()
        getOutputsDir(context).listFiles()?.forEach { file ->
            if (file.isFile && file.name.endsWith(PROCESSED_SUFFIX)) {
                val imageId = file.name.removeSuffix(PROCESSED_SUFFIX)
                result.add(imageId to file)
            }
        }
        return result
    }

    fun getOutputsDir(context: Context): File {
        return File(context.filesDir, OUTPUTS_DIR).apply {
            if (!exists()) mkdirs()
        }
    }

    fun getOutputFile(context: Context, imageId: String): File =
        File(getOutputsDir(context), "$imageId$PROCESSED_SUFFIX")

    fun getUnprocessedImage(context: Context, imageId: String): File? {
        return context.cacheDir.listFiles()?.find { file ->
            file.name.startsWith("${imageId}${UNPROCESSED_SUFFIX}.")
        }
    }

    fun abandonedImages(context: Context): List<File> {
        val result = mutableListOf<File>()
        context.cacheDir.listFiles()?.forEach { file ->
            if (file.isFile && file.name.contains(UNPROCESSED_SUFFIX)) {
                val imageId = file.name.substringBefore(UNPROCESSED_SUFFIX)
                val processedFile = getOutputFile(context, imageId)
                if (!processedFile.exists()) {
                    result.add(file)
                }
            }
        }
        clearSharedImage(context)
        return result
    }

    fun getShareFile(context: Context, source: File, extension: String): File =
        File(context.cacheDir, "${source.nameWithoutExtension}$SHARE_SUFFIX.$extension")

    fun clearSharedImage(context: Context) {
        context.cacheDir.listFiles()?.forEach { file ->
            val isStagedShare =
                file.name == LEGACY_SHARE_FILE || file.nameWithoutExtension.endsWith(SHARE_SUFFIX)
            if (isStagedShare && file.delete()) {
                Log.d(TAG, "Deleted shared file: ${file.name}")
            }
        }
    }
}
