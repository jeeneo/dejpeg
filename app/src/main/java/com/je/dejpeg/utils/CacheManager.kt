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
    private const val PROCESSED_SUFFIX = "_processed"
    private const val OUTPUT_EXTENSION = "png"
    private const val NAME_SUFFIX = "_name.txt"
    private const val SHARE_SUFFIX = "_share"
    private const val LEGACY_SHARE_FILE = "shared_image.png"

    /** An output left on disk by an interrupted session, with the name it was imported as. */
    data class RecoveredImage(val imageId: String, val file: File, val filename: String?)

    fun clearAbandonedImages(context: Context) {
        abandonedImages(context).forEach { file ->
            if (file.delete()) {
                Log.d(TAG, "Deleted abandoned image: ${file.name}")
            }
        }
    }

    fun unprocessedFile(context: Context, imageId: String, extension: String): File =
        File(context.cacheDir, "$imageId$UNPROCESSED_SUFFIX.$extension")

    suspend fun saveUnprocessedImage(
        context: Context,
        imageId: String,
        uri: Uri,
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = unprocessedFile(context, imageId, getFileExtension(context, uri))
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
        context.cacheDir.listFiles().orEmpty()
            .filter { it.name.startsWith("${imageId}${UNPROCESSED_SUFFIX}") }
            .forEach { delete(it, "unprocessed image") }
        getOutputsDir(context).listFiles().orEmpty()
            .filter { it.name.startsWith(imageId) } // output and its name sidecar
            .forEach { delete(it, "processed output") }
    }

    private fun delete(file: File, label: String) {
        if (file.delete()) {
            Log.d(TAG, "Deleted $label: ${file.name}")
        }
    }

    fun getRecoveryImages(context: Context): List<RecoveredImage> {
        val files = getOutputsDir(context).listFiles().orEmpty().filter(File::isFile)
        val recovered = files.mapNotNull { file ->
            val imageId = recoveredImageId(file) ?: return@mapNotNull null
            RecoveredImage(imageId, file, readOutputName(context, imageId))
        }
        val recoveredIds = recovered.mapTo(HashSet()) { it.imageId }
        files.filter { it.name.endsWith(NAME_SUFFIX) && it.name.removeSuffix(NAME_SUFFIX) !in recoveredIds }
            .forEach { it.delete() }
        return recovered
    }

    private fun recoveredImageId(file: File): String? {
        if (!file.name.endsWith(".$OUTPUT_EXTENSION")) return null
        val stem = file.name.removeSuffix(".$OUTPUT_EXTENSION")
        if (!stem.endsWith(PROCESSED_SUFFIX)) return null
        return stem.removeSuffix(PROCESSED_SUFFIX).takeIf { it.isNotEmpty() }
    }

    fun getOutputsDir(context: Context): File {
        return File(context.filesDir, OUTPUTS_DIR).apply {
            if (!exists()) mkdirs()
        }
    }

    /** Destination for a new output. */
    fun getOutputFile(context: Context, imageId: String): File =
        File(getOutputsDir(context), "$imageId$PROCESSED_SUFFIX.$OUTPUT_EXTENSION")

    /** Sidecar so a crash-recovered output can show the name it was imported as. */
    fun saveOutputName(context: Context, imageId: String, filename: String) {
        runCatching { nameFile(context, imageId).writeText(filename) }
            .onFailure { Log.e(TAG, "Failed to store name for $imageId", it) }
    }

    private fun nameFile(context: Context, imageId: String): File =
        File(getOutputsDir(context), "$imageId$NAME_SUFFIX")

    private fun readOutputName(context: Context, imageId: String): String? =
        nameFile(context, imageId).takeIf { it.isFile }
            ?.runCatching { readText() }
            ?.getOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

    fun getUnprocessedImage(context: Context, imageId: String): File? {
        return context.cacheDir.listFiles()?.firstOrNull { file ->
            file.isFile && file.name.startsWith("${imageId}${UNPROCESSED_SUFFIX}")
        }
    }

    fun abandonedImages(context: Context): List<File> {
        val result = mutableListOf<File>()
        context.cacheDir.listFiles()?.forEach { file ->
            if (file.isFile && file.name.contains(UNPROCESSED_SUFFIX)) {
                val imageId = file.name.substringBefore(UNPROCESSED_SUFFIX)
                if (!getOutputFile(context, imageId).isFile) {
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
