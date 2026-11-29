/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.data

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import com.je.dejpeg.utils.CacheManager
import com.je.dejpeg.utils.ImageLoadingHelper
import com.je.dejpeg.utils.ImagePickerHelper
import com.je.dejpeg.utils.ImageSource
import com.je.dejpeg.utils.withoutExtension
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "ImageRepository"

class ImageRepository {
    val images = MutableStateFlow<List<ImageItem>>(emptyList())
    val sharedUris = MutableStateFlow<List<Uri>>(emptyList())
    val isLoadingImages = MutableStateFlow(false)
    val loadingImagesProgress = MutableStateFlow<Pair<Int, Int>?>(null)

    fun addImage(item: ImageItem) {
        images.value += item
    }

    fun addSharedUri(uri: Uri) {
        if (sharedUris.value.any { it == uri }) return
        sharedUris.value += uri
    }

    suspend fun addImagesFromUris(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return
        isLoadingImages.value = true
        loadingImagesProgress.value = 0 to uris.size
        try {
            val loaded = withContext(Dispatchers.IO) {
                uris.mapIndexedNotNull { index, uri ->
                    try {
                        val thumbnail =
                            ImageLoadingHelper.loadThumbnail(ImageSource.FromUri(context, uri))
                                ?: return@mapIndexedNotNull null
                        val imageId = UUID.randomUUID().toString()
                        ImagePickerHelper.adoptCameraCapture(
                            context = context,
                            fileName = uri.path?.substringAfterLast('/'),
                            imageId = imageId,
                        )
                        loadingImagesProgress.value = (index + 1) to uris.size
                        ImageItem.fromThumbnail(
                            imageId,
                            uri,
                            ImageLoadingHelper.getFileNameFromUri(context, uri),
                            thumbnail,
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to load image: $uri", e)
                        null
                    }
                }
            }
            if (loaded.isNotEmpty()) images.update { it + loaded }
        } finally {
            isLoadingImages.value = false
            loadingImagesProgress.value = null
        }
    }

    fun removeImage(id: String) {
        images.value = images.value.filter { it.id != id }
    }

    fun getImageById(id: String) = images.value.find { it.id == id }

    fun updateImageState(id: String, transform: (ImageItem) -> ImageItem) {
        val current = images.value
        val index = current.indexOfFirst { it.id == id }
        if (index < 0) return
        val updated = current.toMutableList()
        updated[index] = transform(updated[index])
        images.value = updated
    }

    fun markImageAsSaved(imageId: String) {
        updateImageState(imageId) { it.copy(hasBeenSaved = true) }
    }

    suspend fun addImageFromOutputCache(
        context: Context,
        sourceImageId: String,
        sourceFilename: String,
    ) {
        val filename = uniqueDerivedFilename(sourceFilename)
        val item = withContext(Dispatchers.IO) {
            val outputFile = CacheManager.getOutputFile(context, sourceImageId)
            if (!outputFile.exists()) return@withContext null
            val thumbnail = ImageLoadingHelper.loadThumbnail(ImageSource.FromFile(outputFile))
                ?: return@withContext null
            ImageItem.fromThumbnail(
                id = UUID.randomUUID().toString(),
                uri = outputFile.toUri(),
                filename = filename,
                thumbnail = thumbnail,
                processedWith = getImageById(sourceImageId)?.processedWith,
            )
        } ?: return
        images.update { it + item }
    }

    private fun uniqueDerivedFilename(sourceFilename: String): String {
        val base = "${withoutExtension(sourceFilename)}_processed"
        val taken = images.value.mapTo(HashSet()) { it.filename }
        var candidate = "$base.png"
        var copy = 2
        while (candidate in taken) {
            candidate = "${base}_$copy.png"
            copy++
        }
        return candidate
    }

    companion object {
        @Volatile
        private var instance: ImageRepository? = null

        fun getInstance(): ImageRepository {
            return instance ?: synchronized(this) {
                instance ?: ImageRepository().also { instance = it }
            }
        }
    }
}
