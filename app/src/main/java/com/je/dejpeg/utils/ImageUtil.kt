/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.utils

import android.content.ClipData
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.content.FileProvider
import com.je.dejpeg.R
import com.je.dejpeg.data.ExportFormat
import com.je.dejpeg.data.ExportOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

sealed interface ImageSource {
    fun open(): InputStream?
    fun orientation(): Int

    data class FromUri(val context: Context, val uri: Uri) : ImageSource {
        override fun open(): InputStream? = try {
            context.contentResolver.openInputStream(uri)
        } catch (_: Exception) {
            null
        }

        override fun orientation(): Int = open()?.use { stream ->
            ExifOrientation.getOrientation(stream)
        } ?: ExifOrientation.ORIENTATION_NORMAL
    }

    data class FromFile(val file: File) : ImageSource {
        override fun open(): InputStream? = try {
            file.inputStream()
        } catch (_: Exception) {
            null
        }

        override fun orientation(): Int = ExifOrientation.getOrientation(file)
    }
}

data class Thumbnail(val bitmap: Bitmap, val sourceWidth: Int, val sourceHeight: Int)

internal fun Bitmap.recycleIfNeeded() {
    if (!isRecycled) recycle()
}

object ImageLoadingHelper {
    private const val THUMBNAIL_MAX_DIMENSION = 512
    private const val TAG = "ImageLoadingHelper"
    fun loadBitmap(source: ImageSource): Bitmap? {
        val bitmap = source.decode() ?: return null
        return ExifOrientation.applyOrientation(bitmap, source.orientation())
    }

    fun loadFullImage(context: Context, imageId: String, uri: Uri?): Bitmap? {
        val cached = CacheManager.getUnprocessedImage(context, imageId)
        return if (cached != null) {
            loadBitmap(ImageSource.FromFile(cached))
        } else {
            uri?.let { loadBitmap(ImageSource.FromUri(context, it)) }
        }
    }

    fun loadThumbnail(
        source: ImageSource,
        maxDimension: Int = THUMBNAIL_MAX_DIMENSION,
    ): Thumbnail? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        try {
            source.open()?.use { BitmapFactory.decodeStream(it, null, bounds) }
        } catch (e: Exception) {
            Log.d(TAG, "Thumbnail bounds decode failed", e)
        }
        val width = bounds.outWidth
        val height = bounds.outHeight
        if (width <= 0 || height <= 0) return null

        val orientation = source.orientation()
        val longest = maxOf(width, height)
        val target = maxDimension.coerceAtLeast(1)
        var sample = 1
        while (longest / sample > target) sample *= 2

        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = source.decode(options) ?: return null
        val oriented = ExifOrientation.applyOrientation(decoded, orientation)
        val transposed = ExifOrientation.isTransposed(orientation)
        return Thumbnail(
            bitmap = oriented,
            sourceWidth = if (transposed) height else width,
            sourceHeight = if (transposed) width else height,
        )
    }

    private fun ImageSource.decode(options: BitmapFactory.Options? = null): Bitmap? = try {
        open()?.use { BitmapFactory.decodeStream(it, null, options) }
    } catch (_: Exception) {
        null
    }

    fun getFileNameFromUri(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val columnIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (columnIndex >= 0) {
                        cursor.getString(columnIndex) ?: "unknown"
                    } else {
                        uri.lastPathSegment ?: "unknown"
                    }
                } else {
                    uri.lastPathSegment ?: "unknown"
                }
            } ?: uri.lastPathSegment ?: "unknown"
        } catch (_: Exception) {
            uri.lastPathSegment ?: "unknown"
        }
    }

}

object ImagePickerHelper {
    private const val CAMERA_CAPTURE_PREFIX = "temp_camera_"
    private const val TAG = "ImagePickerHelper"

    fun galleryIntent() = Intent(Intent.ACTION_PICK).apply {
        setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
    }

    fun internalPhotoPickerIntent() = Intent(Intent.ACTION_GET_CONTENT).apply {
        type = "image/*"
        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
    }

    fun documentsPickerIntent() = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
        type = "image/*"
        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
    }

    fun cameraIntent(context: Context): Result<Pair<Intent, Uri>> = try {
        val tempFile =
            File(context.cacheDir, "$CAMERA_CAPTURE_PREFIX${System.currentTimeMillis()}.jpg")
        val photoUri = FileProvider.getUriForFile(
            context, "${context.packageName}.provider", tempFile
        )
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        }
        Result.success(intent to photoUri)
    } catch (e: IOException) {
        Result.failure(e)
    }

    fun adoptCameraCapture(context: Context, fileName: String?, imageId: String) {
        if (fileName == null || !fileName.startsWith(CAMERA_CAPTURE_PREFIX)) return
        val tempFile = File(context.cacheDir, fileName)
        if (!tempFile.exists()) return
        val target = File(context.cacheDir, "${imageId}_unprocessed.jpg")
        if (tempFile.renameTo(target)) {
            Log.d(TAG, "Renamed camera capture to ${target.name}")
        }
    }
}

object ImageActions {
    private fun findExistingImageIds(context: Context, finalName: String): List<Long> {
        val selection = "${MediaStore.Images.Media.DISPLAY_NAME} = ?"
        val selectionArgs = arrayOf(finalName)
        return try {
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Images.Media._ID),
                selection,
                selectionArgs,
                null
            )?.use { cursor ->
                buildList {
                    while (cursor.moveToNext()) {
                        add(cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)))
                    }
                }
            } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun finalName(filename: String?, options: ExportOptions): String =
        "${sanitizeFilename(withoutImageExtension(filename.orEmpty()))}.${options.format.extension}"

    fun checkFileExists(
        context: Context,
        filename: String,
        options: ExportOptions = ExportOptions(),
    ): Boolean = filename.isNotBlank() && findExistingImageIds(
        context, finalName(filename, options)
    ).isNotEmpty()

    suspend fun saveImage(
        context: Context,
        filename: String? = null,
        overwrite: Boolean = false,
        options: ExportOptions = ExportOptions(),
        write: (OutputStream) -> Unit,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) {
            saveImageBlocking(context, filename, overwrite, options, write)
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: SaveImageException) {
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(
            SaveImageException(
                context.getString(
                    R.string.error_saving_image, e.message
                )
            )
        )
    }

    suspend fun saveImage(
        context: Context,
        bitmap: Bitmap,
        filename: String? = null,
        overwrite: Boolean = false,
        options: ExportOptions = ExportOptions(),
    ): Result<Unit> = saveImage(context, filename, overwrite, options) { output ->
        encode(bitmap, options, output)
    }

    suspend fun saveImage(
        context: Context,
        file: File,
        filename: String? = null,
        overwrite: Boolean = false,
        options: ExportOptions = ExportOptions(),
    ): Result<Unit> = saveImage(context, filename, overwrite, options) { output ->
        writeImage(file, options, output)
    }

    suspend fun saveToUri(
        context: Context,
        file: File,
        uri: Uri,
        options: ExportOptions = ExportOptions(),
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { output ->
                writeImage(file, options, output)
            } ?: throw IOException("Failed to open output stream")
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun writeImage(source: File, options: ExportOptions, output: OutputStream) {
        if (options.format == ExportFormat.PNG) {
            // skip re-encode
            source.inputStream().use { it.copyTo(output) }
            return
        }
        val bitmap = BitmapFactory.decodeFile(source.absolutePath)
            ?: throw IOException("Failed to decode ${source.name}")
        try {
            encode(bitmap, options, output)
        } finally {
            bitmap.recycleIfNeeded()
        }
    }

    private fun encode(bitmap: Bitmap, options: ExportOptions, output: OutputStream) {
        val format = options.format
        val quality = options.effectiveQuality
        if (!bitmap.compress(format.compressFormat(quality), quality, output)) {
            throw IOException("Failed to encode as ${format.label}")
        }
    }

    private class SaveImageException(message: String) : Exception(message)

    private fun saveImageBlocking(
        context: Context,
        filename: String?,
        overwrite: Boolean,
        options: ExportOptions,
        write: (OutputStream) -> Unit,
    ) {
        val finalName = finalName(filename, options)
        val existingIds = findExistingImageIds(context, finalName)
        if (existingIds.isNotEmpty() && !overwrite) {
            throw SaveImageException(context.getString(R.string.already_exists))
        }

        if (overwrite) {
            existingIds.forEach { id ->
                val deleteUri = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id
                )
                context.contentResolver.delete(deleteUri, null, null)
            }
        }

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, finalName)
            put(MediaStore.Images.Media.MIME_TYPE, options.format.mime)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val uri = context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
        ) ?: throw IOException("Failed to create MediaStore entry")

        context.contentResolver.openOutputStream(uri)?.use(write)
            ?: throw IOException("Failed to open output stream")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
        } else {
            val path =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).absolutePath + "/$finalName"
            MediaScannerConnection.scanFile(context, arrayOf(path), null, null)
        }

    }

    suspend fun shareImage(
        context: Context,
        file: File,
        options: ExportOptions = ExportOptions(),
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                stageForSharing(context, file, options),
            )
            withContext(Dispatchers.Main) {
                context.startActivity(
                    Intent.createChooser(
                        shareIntent(contentUri, options.format.mime),
                        context.getString(R.string.share_image),
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    e.message?.takeIf { it.isNotBlank() }
                        ?: context.getString(R.string.error_sharing_image_generic),
                    e,
                )
            )
        }
    }

    suspend fun clipboardUri(
        context: Context,
        file: File,
        options: ExportOptions = ExportOptions(),
    ): Result<Uri> = try {
        val uri = withContext(Dispatchers.IO) {
            val staged = stageForSharing(context, file, options)
            FileProvider.getUriForFile(context, "${context.packageName}.provider", staged)
        }
        Result.success(uri)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun stageForSharing(context: Context, source: File, options: ExportOptions): File {
        val target = CacheManager.getShareFile(context, source, options.format.extension)
        target.outputStream().use { output -> writeImage(source, options, output) }
        return target
    }

    private fun shareIntent(contentUri: Uri, mime: String): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = ClipData.newRawUri(null, contentUri)
        }
}
