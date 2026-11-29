/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.processing.litert

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapRegionDecoder
import android.graphics.Rect
import android.util.Log
import com.je.dejpeg.utils.ExifOrientation
import com.je.dejpeg.utils.ImageLoadingHelper
import com.je.dejpeg.utils.ImageSource
import com.je.dejpeg.utils.recycleIfNeeded
import java.io.File

internal data class Region(val x: Int, val y: Int, val width: Int, val height: Int)

internal interface PixelSource : AutoCloseable {
    val width: Int
    val height: Int
    val hasAlpha: Boolean

    fun getPixels(region: Region, pixels: IntArray, stride: Int)
    fun decodeRegion(region: Region): Bitmap

    override fun close() {}

    companion object {
        private const val TAG = "PixelSource"
        fun open(file: File): PixelSource = try {
            RegionFilePixelSource(file)
        } catch (e: Exception) {
            Log.w(TAG, "Region decode unavailable for ${file.name}", e)
            BitmapPixelSource.owning(
                ImageLoadingHelper.loadBitmap(ImageSource.FromFile(file))
                    ?: throw IllegalStateException("Failed to decode bitmap")
            )
        }
    }
}

internal class BitmapPixelSource private constructor(
    private val bitmap: Bitmap,
    private val ownsBitmap: Boolean,
) : PixelSource {
    companion object {
        fun owning(bitmap: Bitmap): BitmapPixelSource =
            BitmapPixelSource(bitmap, ownsBitmap = true)
    }

    override val width: Int get() = bitmap.width
    override val height: Int get() = bitmap.height
    override val hasAlpha: Boolean get() = bitmap.hasAlpha()

    override fun getPixels(region: Region, pixels: IntArray, stride: Int) {
        bitmap.getPixels(pixels, 0, stride, region.x, region.y, region.width, region.height)
    }

    override fun decodeRegion(region: Region): Bitmap {
        val cropped = Bitmap.createBitmap(bitmap, region.x, region.y, region.width, region.height)
        return if (cropped === bitmap) {
            bitmap.copy(bitmap.config ?: Bitmap.Config.ARGB_8888, false)
                ?: throw IllegalStateException("Failed to copy bitmap")
        } else {
            cropped
        }
    }

    override fun close() {
        if (ownsBitmap) bitmap.recycleIfNeeded()
    }
}

internal class RegionFilePixelSource(file: File) : PixelSource {
    private val decoder: BitmapRegionDecoder =
        BitmapRegionDecoder.newInstance(file.absolutePath, false)
    private val orientation = ExifOrientation.getOrientation(file)
    private val sourceWidth = decoder.width
    private val sourceHeight = decoder.height
    override val width: Int =
        if (ExifOrientation.isTransposed(orientation)) sourceHeight else sourceWidth
    override val height: Int =
        if (ExifOrientation.isTransposed(orientation)) sourceWidth else sourceHeight
    override val hasAlpha: Boolean = file.extension.lowercase() in ALPHA_EXTENSIONS
    private val options = BitmapFactory.Options().apply {
        inPreferredConfig = Bitmap.Config.ARGB_8888
        inMutable = false
    }

    override fun getPixels(region: Region, pixels: IntArray, stride: Int) {
        val decoded = decodeRegion(region)
        try {
            decoded.getPixels(pixels, 0, stride, 0, 0, region.width, region.height)
        } finally {
            decoded.recycle()
        }
    }

    override fun decodeRegion(region: Region): Bitmap {
        val rect = mapRegion(region)
        val aligned = Rect(rect.left and 1.inv(), rect.top and 1.inv(), rect.right, rect.bottom)
        val decoded = decoder.decodeRegion(aligned, options)
            ?: throw IllegalStateException("Failed to decode tile")
        val offsetX = rect.left - aligned.left
        val offsetY = rect.top - aligned.top
        val trimmed = if (offsetX == 0 && offsetY == 0 &&
            decoded.width == rect.width() && decoded.height == rect.height()
        ) {
            decoded
        } else {
            if (decoded.width < offsetX + rect.width() ||
                decoded.height < offsetY + rect.height()
            ) {
                val size = "${decoded.width}x${decoded.height}"
                decoded.recycle()
                throw IllegalStateException(
                    "Region decode produced $size, expected at least " +
                            "${offsetX + rect.width()}x${offsetY + rect.height()}"
                )
            }
            Bitmap.createBitmap(decoded, offsetX, offsetY, rect.width(), rect.height())
                .also { decoded.recycle() }
        }
        val oriented = ExifOrientation.applyOrientation(trimmed, orientation)
        val width = oriented.width
        val height = oriented.height
        if (width != region.width || height != region.height) {
            oriented.recycle()
            throw IllegalStateException(
                "Orientation produced ${width}x${height}, expected " +
                        "${region.width}x${region.height}"
            )
        }
        return oriented
    }

    private fun mapRegion(region: Region): Rect {
        val x = region.x
        val y = region.y
        val w = region.width
        val h = region.height
        return when (orientation) {
            2 -> Rect(sourceWidth - x - w, y, sourceWidth - x, y + h)
            3 -> Rect(
                sourceWidth - x - w,
                sourceHeight - y - h,
                sourceWidth - x,
                sourceHeight - y,
            )

            4 -> Rect(x, sourceHeight - y - h, x + w, sourceHeight - y)
            5 -> Rect(y, x, y + h, x + w)
            6 -> Rect(y, sourceHeight - x - w, y + h, sourceHeight - x)
            7 -> Rect(
                sourceWidth - y - h,
                sourceHeight - x - w,
                sourceWidth - y,
                sourceHeight - x,
            )

            8 -> Rect(sourceWidth - y - h, x, sourceWidth - y, x + w)
            else -> Rect(x, y, x + w, y + h)
        }
    }

    override fun close() {
        decoder.recycle()
    }

    private companion object {
        val ALPHA_EXTENSIONS = setOf(
            "png", "webp", "gif"
        )
    }
}
