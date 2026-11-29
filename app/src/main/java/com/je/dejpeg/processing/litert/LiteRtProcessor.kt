/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.processing.litert

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.util.Log
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import com.je.dejpeg.processing.ProcessingParams
import com.je.dejpeg.utils.ModelManager
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.cbrt
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt

class LiteRtProcessor(private val context: Context) {

    private var currentModels: List<CompiledModel> = emptyList()
    private var currentPath: String? = null
    private var currentGpu = true
    private var currentWorkers = 1

    fun run(
        file: File,
        params: ProcessingParams.LiteRT,
        onProgress: (done: Int, total: Int) -> Unit,
        onMerging: () -> Unit,
    ): Bitmap = PixelSource.open(file).use { source ->
        val sessions = createSessions(params, source)
        try {
            runModel(sessions, source, onProgress, onMerging)
        } finally {
            sessions.forEach { session -> runCatching { session.close() } }
        }
    }

    private fun createSessions(
        params: ProcessingParams.LiteRT,
        source: PixelSource,
    ): List<Session> {
        val modelPath = params.modelPath
        val modelName = File(modelPath).name
        val useGpu = params.useGpu && !ModelManager.forcesCpu(modelName)
        if (params.useGpu && !useGpu) {
            Log.i(TAG, "$modelName is not GPU compatible, running on CPU")
        }
        val io = TfliteMetadataReader.read(modelPath)
        val maskOffset = MASK_MODELS.entries
            .firstOrNull { modelName.contains(it.key, ignoreCase = true) }?.value
        val forcesGrayscale = ModelManager.forcesGrayscale(modelName)
        val layout = if (io.imageOutputDims.size == 4) {
            OutputLayout.fromDims(io.imageOutputDims)
        } else {
            null
        }
        val scale = resolveOutputScale(layout, io.modelW, io.modelH)
        val maxOverlap = minOf(io.modelW, io.modelH) / 4
        val overlap = params.overlapSize.coerceIn(0, maxOverlap)
        if (overlap != params.overlapSize) {
            Log.w(
                TAG,
                "Overlap ${params.overlapSize}px exceeds ${maxOverlap}px for a " + "${io.modelW}x${io.modelH} tile; using ${overlap}px"
            )
        }
        // Masks and colorizers always see the whole photo in one pass: tiling them flakes.
        val wholeImage = maskOffset != null || layout?.channels == 2
        val workers = resolveWorkers(params, useGpu, source, io, overlap, wholeImage)
        val models = loadModels(modelPath, modelName, useGpu, workers)
        val fixedOutput = layout?.let {
            ResolvedOutput(it, resolveOutputKind(it, maskOffset, forcesGrayscale))
        }
        Log.d(
            TAG,
            "Model layout: ${if (io.isNchw) "NCHW" else "NHWC"}, input tile: " + "${io.modelW}x${io.modelH}x${io.imageInputChannels}, output tile: " + "${
                scale.scaleX(io.modelW)
            }x${scale.scaleY(io.modelH)}, " + "scale: ${scale.x}x${scale.y}"
        )
        return models.map { model ->
            Session(
                model = model,
                buffers = LiteRtIoBuffers(model, io),
                io = io,
                strength = params.strength,
                scale = scale,
                maskOffset = maskOffset,
                forcesGrayscale = forcesGrayscale,
                overlap = overlap,
                fixedOutput = fixedOutput,
            )
        }
    }

    private fun resolveWorkers(
        params: ProcessingParams.LiteRT,
        useGpu: Boolean,
        source: PixelSource,
        io: TfliteSignatureIo,
        overlap: Int,
        wholeImage: Boolean,
    ): Int {
        if (useGpu) return 1
        val tiles = estimateTileCount(source, io, overlap, wholeImage)
        val limit = minOf(Runtime.getRuntime().availableProcessors().coerceAtLeast(1), tiles)
        return params.parallelChunks.coerceIn(1, limit.coerceAtLeast(1))
    }

    private fun estimateTileCount(
        source: PixelSource,
        io: TfliteSignatureIo,
        overlap: Int,
        wholeImage: Boolean,
    ): Int {
        if (wholeImage || (source.width <= io.modelW && source.height <= io.modelH)) return 1
        val cols = computeEvenTileBoundaries(source.width, io.modelW - 2 * overlap).size
        val rows = computeEvenTileBoundaries(source.height, io.modelH - 2 * overlap).size
        return cols * rows
    }

    private fun loadModels(
        modelPath: String,
        modelName: String,
        useGpu: Boolean,
        workers: Int,
    ): List<CompiledModel> {
        if (modelPath == currentPath && useGpu == currentGpu && workers == currentWorkers && currentModels.size == workers) {
            return currentModels
        }
        if (!File(modelPath).exists()) {
            throw IllegalStateException("LiteRT model file does not exist: $modelPath")
        }
        val created = (0 until workers).map { createModel(modelPath, modelName, useGpu, workers) }
        val previous = currentModels
        currentModels = created
        currentPath = modelPath
        currentGpu = useGpu
        currentWorkers = workers
        previous.forEach { model ->
            runCatching { model.close() }.onFailure {
                Log.e(TAG, "Error closing previous LiteRT model", it)
            }
        }
        Log.d(
            TAG, "Successfully loaded LiteRT model: $modelName ($workers instance(s), " + "${
                cpuThreads(
                    workers
                )
            } thread(s) each)"
        )
        return created
    }

    private fun createModel(
        modelPath: String,
        modelName: String,
        useGpu: Boolean,
        workers: Int,
    ): CompiledModel {
        if (useGpu) {
            runCatching {
                CompiledModel.create(modelPath, gpuOptions(modelName, workers))
            }.onFailure {
                Log.w(TAG, "GPU accelerator unavailable for $modelName, using CPU", it)
            }.getOrNull()?.let { return it }
        }
        return CompiledModel.create(modelPath, cpuOptions(workers))
    }

    private fun gpuOptions(modelName: String, workers: Int): CompiledModel.Options =
        CompiledModel.Options(Accelerator.GPU).apply {
            cpuOptions = CompiledModel.CpuOptions(numThreads = cpuThreads(workers))
            gpuOptions = CompiledModel.GpuOptions(
                precision = CompiledModel.GpuOptions.Precision.FP16,
                priority = CompiledModel.GpuOptions.Priority.NORMAL,
                serializationDir = ModelManager.gpuCacheDir(context).let { dir ->
                    runCatching { dir.mkdirs() }
                    dir.absolutePath
                },
                modelCacheKey = ModelManager.gpuCacheToken(modelName),
                serializeProgramCache = true,
            )
        }

    private fun cpuOptions(workers: Int): CompiledModel.Options =
        CompiledModel.Options(Accelerator.CPU).apply {
            cpuOptions = CompiledModel.CpuOptions(numThreads = cpuThreads(workers))
        }

    private fun cpuThreads(workers: Int): Int {
        val budget = Runtime.getRuntime().availableProcessors().coerceIn(1, 4)
        return (budget / workers.coerceAtLeast(1)).coerceAtLeast(1)
    }

    private fun runModel(
        sessions: List<Session>,
        source: PixelSource,
        onProgress: (done: Int, total: Int) -> Unit,
        onMerging: () -> Unit,
    ): Bitmap {
        val session = sessions.first()
        val width = source.width
        val height = source.height
        val mustTile = session.maskOffset == null && !session.labInput &&
                (width > session.io.modelW || height > session.io.modelH)

        return if (!mustTile) {
            processChunk(session, source, Region(0, 0, width, height))
        } else {
            val outputWidth = session.scale.scaleX(width).coerceAtLeast(1)
            val outputHeight = session.scale.scaleY(height).coerceAtLeast(1)
            BitmapTileSink(
                outputWidth = outputWidth,
                outputHeight = outputHeight,
                scale = session.scale,
            ).use { sink ->
                processTiled(sessions, source, onProgress, sink)
                onMerging()
                sink.finish()
            }
        }
    }

    private fun processTiled(
        sessions: List<Session>,
        source: PixelSource,
        onProgress: (done: Int, total: Int) -> Unit,
        sink: BitmapTileSink,
    ) {
        val session = sessions.first()
        val width = source.width
        val height = source.height
        val outputWidth = session.scale.scaleX(width).coerceAtLeast(1)
        val outputHeight = session.scale.scaleY(height).coerceAtLeast(1)
        val maxTileW = session.io.modelW - 2 * session.overlap
        val maxTileH = session.io.modelH - 2 * session.overlap
        val colBounds = computeEvenTileBoundaries(width, maxTileW)
        val rowBounds = computeEvenTileBoundaries(height, maxTileH)
        val tiles = planTiles(colBounds, rowBounds, session.io.modelW, session.io.modelH)
        val totalChunks = tiles.size
        Log.d(
            TAG,
            "Tiling: image=${width}x${height}, output=${outputWidth}x${outputHeight}, " + "tileMax=${maxTileW}x${maxTileH}, scale=${session.scale.x}x${session.scale.y}, " + "grid=${colBounds.size}x${rowBounds.size}, overlap=${session.overlap}"
        )
        onProgress(0, totalChunks)
        val workers = minOf(sessions.size, totalChunks)
        if (workers <= 1) {
            tiles.forEachIndexed { index, tile ->
                val processed = processChunk(session, source, tile.src)
                sink.accept(tile, processed)
                onProgress(index + 1, totalChunks)
            }
            return
        }
        Log.d(TAG, "Processing $totalChunks tiles with $workers parallel workers")
        val tileSource = SynchronizedPixelSource(source)
        val nextTile = AtomicInteger(0)
        val completed = AtomicInteger(0)
        val failure = AtomicReference<Throwable?>(null)
        val progressLock = Any()
        val threads = sessions.take(workers).mapIndexed { workerIndex, workerSession ->
            Thread({
                while (failure.get() == null) {
                    val index = nextTile.getAndIncrement()
                    if (index >= tiles.size) break
                    try {
                        val tile = tiles[index]
                        val processed = processChunk(workerSession, tileSource, tile.src)
                        sink.accept(tile, processed)
                        val done = completed.incrementAndGet()
                        synchronized(progressLock) { onProgress(done, totalChunks) }
                    } catch (t: Throwable) {
                        failure.compareAndSet(null, t)
                    }
                }
            }, "litert-tile-$workerIndex")
        }
        threads.forEach { it.start() }
        threads.forEach { it.join() }
        failure.get()?.let { throw it }
    }

    private fun processChunk(
        session: Session,
        source: PixelSource,
        region: Region,
    ): Bitmap {
        val inputData = encode(session, source, region)
        session.buffers.writeImage(inputData)
        session.buffers.writeStrength(session.strength / 100f)
        session.buffers.run(session.model)
        return decode(session, source, region, session.buffers.readOutput())
    }

    private fun encode(session: Session, source: PixelSource, region: Region): FloatArray {
        val modelW = session.io.modelW
        val modelH = session.io.modelH
        val resize = (session.maskOffset != null || session.labInput) &&
                (region.width != modelW || region.height != modelH)
        val pixels = session.tilePixels
        val readW: Int
        val readH: Int
        if (resize) {
            val regionBitmap = source.decodeRegion(region)
            val scaled = if (session.maskOffset != null) {
                letterboxed(regionBitmap, modelW, modelH)
            } else {
                scaleBitmap(regionBitmap, modelW, modelH)
            }
            regionBitmap.recycle()
            scaled.getPixels(pixels, 0, modelW, 0, 0, modelW, modelH)
            scaled.recycle()
            readW = modelW
            readH = modelH
        } else {
            source.getPixels(region, pixels, modelW)
            readW = region.width
            readH = region.height
        }

        val plane = modelW * modelH
        val nchw = session.io.isNchw
        val channels = session.io.imageInputChannels
        val normOffset = session.maskOffset ?: 0f
        val inputData = session.inputTensor
        for (y in 0 until modelH) {
            val row = minOf(y, readH - 1) * modelW
            for (x in 0 until modelW) {
                val pixel = pixels[row + minOf(x, readW - 1)]
                val i = y * modelW + x
                if (channels == 1) {
                    val luma =
                        0.299f * Color.red(pixel) + 0.587f * Color.green(pixel) + 0.114f * Color.blue(
                            pixel
                        )
                    inputData[idx(0, i, plane, nchw, channels)] = luma / 255f - normOffset
                } else if (session.labInput) {
                    // Colorization models take the photo's L as a neutral grey picture.
                    val gray = LabColor.neutralGray(pixel)
                    inputData[idx(0, i, plane, nchw, channels)] = gray
                    inputData[idx(1, i, plane, nchw, channels)] = gray
                    inputData[idx(2, i, plane, nchw, channels)] = gray
                } else {
                    inputData[idx(0, i, plane, nchw, channels)] =
                        Color.red(pixel) / 255f - normOffset
                    inputData[idx(1, i, plane, nchw, channels)] =
                        Color.green(pixel) / 255f - normOffset
                    inputData[idx(2, i, plane, nchw, channels)] =
                        Color.blue(pixel) / 255f - normOffset
                }
            }
        }
        return inputData
    }

    private fun decode(
        session: Session,
        source: PixelSource,
        region: Region,
        outputArray: FloatArray,
    ): Bitmap {
        val (layout, kind) = session.resolveOutput(outputArray)
        val expectedElements = layout.expectedElements
        if (outputArray.size < expectedElements) {
            throw IllegalStateException(
                "Output tensor has ${outputArray.size} elements, expected $expectedElements " + "(${layout.channels}x${layout.height}x${layout.width})"
            )
        }
        return when (kind) {
            is OutputKind.Mask -> decodeMask(source, region, outputArray, layout)
            is OutputKind.Lab -> decodeLab(source, region, outputArray, layout)
            is OutputKind.Image -> decodeImage(
                session, source, outputArray, layout, kind, session.scale, region
            )
        }
    }

    private fun decodeLab(
        source: PixelSource,
        region: Region,
        outputArray: FloatArray,
        layout: OutputLayout,
    ): Bitmap {
        val plane = layout.plane
        val nchw = layout.nchw
        val origPixels = IntArray(region.width * region.height)
        source.getPixels(region, origPixels, region.width)
        val outPixels = IntArray(origPixels.size)
        for (y in 0 until region.height) {
            val fy = (y + 0.5f) * layout.height / region.height - 0.5f
            val y0 = floor(fy).toInt().coerceIn(0, layout.height - 1)
            val wy = (fy - y0).coerceIn(0f, 1f)
            val row0 = y0 * layout.width
            val row1 = (y0 + 1).coerceAtMost(layout.height - 1) * layout.width
            for (x in 0 until region.width) {
                val fx = (x + 0.5f) * layout.width / region.width - 0.5f
                val x0 = floor(fx).toInt().coerceIn(0, layout.width - 1)
                val x1 = (x0 + 1).coerceAtMost(layout.width - 1)
                val wx = (fx - x0).coerceIn(0f, 1f)
                val i = y * region.width + x
                outPixels[i] = LabColor.toArgb(
                    origPixels[i],
                    bilinear(outputArray, plane, nchw, 0, row0, row1, x0, x1, wx, wy),
                    bilinear(outputArray, plane, nchw, 1, row0, row1, x0, x1, wx, wy),
                )
            }
        }
        val result = createBitmap(region.width, region.height, Bitmap.Config.ARGB_8888)
        result.setPixels(outPixels, 0, region.width, 0, 0, region.width, region.height)
        return result
    }

    private fun bilinear(
        values: FloatArray,
        plane: Int,
        nchw: Boolean,
        channel: Int,
        row0: Int,
        row1: Int,
        x0: Int,
        x1: Int,
        wx: Float,
        wy: Float,
    ): Float {
        val a = idx(channel, row0 + x0, plane, nchw, 2)
        val b = idx(channel, row0 + x1, plane, nchw, 2)
        val c = idx(channel, row1 + x0, plane, nchw, 2)
        val d = idx(channel, row1 + x1, plane, nchw, 2)
        val top = values[a] + (values[b] - values[a]) * wx
        val bottom = values[c] + (values[d] - values[c]) * wx
        return top + (bottom - top) * wy
    }

    private fun decodeMask(
        source: PixelSource,
        region: Region,
        outputArray: FloatArray,
        layout: OutputLayout,
    ): Bitmap {
        val fit = fitRect(region.width, region.height, layout.width, layout.height)
        var max = outputArray[fit.top * layout.width + fit.left]
        var min = max
        for (y in fit.top until fit.bottom) {
            val row = y * layout.width
            for (x in fit.left until fit.right) {
                val value = outputArray[row + x]
                if (value > max) max = value
                if (value < min) min = value
            }
        }
        val range = (max - min).coerceAtLeast(1e-6f)
        val alpha =
            IntArray(layout.plane) { i -> clamp255(((outputArray[i] - min) / range) * 255f) }
        return applyMask(source, region, alpha, layout)
    }

    private fun applyMask(
        source: PixelSource,
        region: Region,
        alpha: IntArray,
        layout: OutputLayout,
    ): Bitmap {
        val maskPixels = IntArray(alpha.size) { i ->
            val a = alpha[i]
            Color.argb(255, a, a, a)
        }
        val maskBitmap = createBitmap(layout.width, layout.height, Bitmap.Config.ARGB_8888)
        maskBitmap.setPixels(
            maskPixels, 0, layout.width, 0, 0, layout.width, layout.height
        )
        val fit = fitRect(region.width, region.height, layout.width, layout.height)
        val content = if (fit.width() != layout.width || fit.height() != layout.height) {
            Bitmap.createBitmap(maskBitmap, fit.left, fit.top, fit.width(), fit.height())
                .also { maskBitmap.recycle() }
        } else {
            maskBitmap
        }
        val scaledMask = if (content.width != region.width || content.height != region.height) {
            val resized = content.scale(region.width, region.height)
            content.recycle()
            resized
        } else {
            content
        }

        val origPixels = IntArray(region.width * region.height)
        source.getPixels(region, origPixels, region.width)
        val maskAlphas = IntArray(region.width * region.height)
        scaledMask.getPixels(
            maskAlphas, 0, region.width, 0, 0, region.width, region.height
        )
        scaledMask.recycle()
        for (i in origPixels.indices) {
            val orig = origPixels[i]
            val maskAlpha = Color.red(maskAlphas[i])
            origPixels[i] = Color.argb(
                maskAlpha, Color.red(orig), Color.green(orig), Color.blue(orig)
            )
        }
        val result = createBitmap(region.width, region.height, Bitmap.Config.ARGB_8888)
        result.setPixels(origPixels, 0, region.width, 0, 0, region.width, region.height)
        return result
    }

    private fun decodeImage(
        session: Session,
        source: PixelSource,
        outputArray: FloatArray,
        layout: OutputLayout,
        kind: OutputKind.Image,
        scale: OutputScale,
        region: Region,
    ): Bitmap {
        val plane = layout.plane
        val channels = layout.channels
        val expectedW = scale.scaleX(region.width).coerceIn(1, layout.width)
        val expectedH = scale.scaleY(region.height).coerceIn(1, layout.height)
        val alphas = sourceAlpha(source, region, scale, expectedW, expectedH)
        val outPixels = session.pixelBuffer(plane)
        for (y in 0 until layout.height) {
            val row = y * layout.width
            val alphaRow = if (alphas != null && y < expectedH) y * expectedW else -1
            for (x in 0 until layout.width) {
                val i = row + x
                val r: Int
                val g: Int
                val b: Int
                if (channels == 1) {
                    val value =
                        clamp255(outputArray[idx(0, i, plane, layout.nchw, channels)] * 255f)
                    r = value
                    g = value
                    b = value
                } else {
                    r = clamp255(outputArray[idx(0, i, plane, layout.nchw, channels)] * 255f)
                    g = clamp255(outputArray[idx(1, i, plane, layout.nchw, channels)] * 255f)
                    b = clamp255(outputArray[idx(2, i, plane, layout.nchw, channels)] * 255f)
                }
                val a = if (alphas != null && alphaRow >= 0 && x < expectedW) {
                    alphas[alphaRow + x]
                } else {
                    255
                }
                outPixels[i] = if (kind.grayscale) {
                    val gray = (0.299f * r + 0.587f * g + 0.114f * b).toInt().coerceIn(0, 255)
                    Color.argb(a, gray, gray, gray)
                } else {
                    Color.argb(a, r, g, b)
                }
            }
        }
        val fullResult = createBitmap(layout.width, layout.height, Bitmap.Config.ARGB_8888)
        fullResult.setPixels(outPixels, 0, layout.width, 0, 0, layout.width, layout.height)
        return if (expectedW != layout.width || expectedH != layout.height) {
            val cropped = Bitmap.createBitmap(fullResult, 0, 0, expectedW, expectedH)
            fullResult.recycle()
            cropped
        } else {
            fullResult
        }
    }

    private fun sourceAlpha(
        source: PixelSource,
        region: Region,
        scale: OutputScale,
        expectedW: Int,
        expectedH: Int,
    ): IntArray? {
        if (!source.hasAlpha || region.width <= 0 || region.height <= 0) return null
        val pixels = IntArray(region.width * region.height)
        source.getPixels(region, pixels, region.width)
        var hasTransparency = false
        for (i in pixels.indices) {
            val alpha = Color.alpha(pixels[i])
            pixels[i] = alpha
            if (alpha != 255) hasTransparency = true
        }
        if (!hasTransparency) return null
        if (scale.x == 1f && scale.y == 1f && region.width == expectedW && region.height == expectedH) {
            return pixels
        }
        for (i in pixels.indices) pixels[i] = Color.argb(pixels[i], 0, 0, 0)
        val mask = createBitmap(region.width, region.height, Bitmap.Config.ARGB_8888)
        mask.setPixels(pixels, 0, region.width, 0, 0, region.width, region.height)
        val scaled = scaleBitmap(mask, expectedW, expectedH)
        mask.recycle()
        val scaledPixels = IntArray(expectedW * expectedH)
        scaled.getPixels(scaledPixels, 0, expectedW, 0, 0, expectedW, expectedH)
        scaled.recycle()
        for (i in scaledPixels.indices) scaledPixels[i] = Color.alpha(scaledPixels[i])
        return scaledPixels
    }

    private fun resolveOutputScale(
        layout: OutputLayout?,
        modelW: Int,
        modelH: Int,
    ): OutputScale {
        if (layout == null) return OutputScale(1f, 1f)
        return OutputScale(
            x = if (modelW > 0 && layout.width > 0) layout.width.toFloat() / modelW else 1f,
            y = if (modelH > 0 && layout.height > 0) layout.height.toFloat() / modelH else 1f,
        )
    }

    private fun letterboxed(src: Bitmap, w: Int, h: Int): Bitmap {
        val fit = fitRect(src.width, src.height, w, h)
        val scaled = scaleBitmap(src, fit.width(), fit.height())
        val padded = createBitmap(w, h, Bitmap.Config.ARGB_8888)
        Canvas(padded).drawBitmap(
            scaled,
            fit.left.toFloat(),
            fit.top.toFloat(),
            Paint().apply {
                isAntiAlias = true
                isFilterBitmap = true
            },
        )
        scaled.recycle()
        return padded
    }

    private fun fitRect(srcW: Int, srcH: Int, dstW: Int, dstH: Int): Rect {
        if (srcW <= 0 || srcH <= 0 || dstW <= 0 || dstH <= 0) return Rect(0, 0, dstW, dstH)
        val scale = minOf(dstW.toFloat() / srcW, dstH.toFloat() / srcH)
        val w = (srcW * scale).roundToInt().coerceIn(1, dstW)
        val h = (srcH * scale).roundToInt().coerceIn(1, dstH)
        val left = (dstW - w) / 2
        val top = (dstH - h) / 2
        return Rect(left, top, left + w, top + h)
    }

    private fun scaleBitmap(src: Bitmap, w: Int, h: Int): Bitmap {
        var current = src
        while (current.width > w * 2 || current.height > h * 2) {
            val next = drawScaled(
                current, (current.width / 2).coerceAtLeast(w), (current.height / 2).coerceAtLeast(h)
            )
            if (current !== src) current.recycle()
            current = next
        }
        val result = drawScaled(current, w, h)
        if (current !== src) current.recycle()
        return result
    }

    private fun drawScaled(src: Bitmap, w: Int, h: Int): Bitmap {
        val dst = createBitmap(w, h, src.config ?: Bitmap.Config.ARGB_8888)
        val canvas = Canvas(dst)
        val paint = Paint().apply {
            isAntiAlias = true
            isFilterBitmap = true
        }
        canvas.drawBitmap(
            src, Rect(0, 0, src.width, src.height), Rect(0, 0, w, h), paint
        )
        return dst
    }

    private fun idx(channel: Int, index: Int, plane: Int, nchw: Boolean, channels: Int): Int =
        if (nchw) channel * plane + index else index * channels + channel

    private fun clamp255(v: Float): Int = v.toInt().coerceIn(0, 255)

    private companion object {
        const val TAG = "LiteRtProcessor"
        val MASK_MODELS = mapOf("rmbg" to 0.5f, "u2net" to 0f)
    }
}

private data class OutputScale(val x: Float, val y: Float) {
    fun scaleX(value: Int): Int = (value * x).roundToInt()
    fun scaleY(value: Int): Int = (value * y).roundToInt()
}

private data class OutputLayout(
    val channels: Int,
    val width: Int,
    val height: Int,
    val nchw: Boolean,
) {
    val plane: Int get() = width * height
    val expectedElements: Int get() = channels * plane

    companion object {
        fun fromDims(dims: IntArray): OutputLayout {
            val nchw = dims.size == 4 && dims[3] !in OUTPUT_CHANNELS && dims[1] in OUTPUT_CHANNELS
            return OutputLayout(
                channels = if (nchw) dims[1] else dims[3],
                width = if (nchw) dims[3] else dims[2],
                height = if (nchw) dims[2] else dims[1],
                nchw = nchw,
            )
        }
    }
}

private object LabColor {
    private const val EPSILON = 0.008856f
    private val linearFromSrgb = FloatArray(256) { i ->
        val v = i / 255f
        if (v <= 0.04045f) v / 12.92f else ((v + 0.055f) / 1.055f).pow(2.4f)
    }

    fun neutralGray(pixel: Int): Float {
        val y = luminance(pixel)
        return if (y <= 0.0031308f) y * 12.92f else 1.055f * y.pow(1f / 2.4f) - 0.055f
    }

    fun toArgb(pixel: Int, a: Float, b: Float): Int {
        val y = luminance(pixel)
        val fy = ((if (y > EPSILON) 116f * cbrt(y) - 16f else 903.3f * y) + 16f) / 116f
        val x = 0.95047f * invert(fy + a / 500f)
        val z = 1.08883f * invert(fy - b / 200f)
        return Color.argb(
            Color.alpha(pixel),
            encode(3.2406f * x - 1.5372f * y - 0.4986f * z),
            encode(-0.9689f * x + 1.8758f * y + 0.0415f * z),
            encode(0.0557f * x - 0.2040f * y + 1.0570f * z),
        )
    }

    private fun luminance(pixel: Int): Float =
        0.2126f * linearFromSrgb[Color.red(pixel)] +
                0.7152f * linearFromSrgb[Color.green(pixel)] +
                0.0722f * linearFromSrgb[Color.blue(pixel)]

    private fun invert(t: Float): Float {
        val cube = t * t * t
        return if (cube > EPSILON) cube else (116f * t - 16f) / 903.3f
    }

    private fun encode(linear: Float): Int {
        val v = linear.coerceIn(0f, 1f)
        val s = if (v <= 0.0031308f) v * 12.92f else 1.055f * v.pow(1f / 2.4f) - 0.055f
        return (s * 255f + 0.5f).toInt()
    }
}

private sealed interface OutputKind {
    data class Image(val grayscale: Boolean) : OutputKind
    object Mask : OutputKind
    object Lab : OutputKind
}

private data class ResolvedOutput(val layout: OutputLayout, val kind: OutputKind)

private fun resolveOutputKind(
    layout: OutputLayout,
    maskOffset: Float?,
    forcesGrayscale: Boolean,
): OutputKind = when {
    maskOffset != null -> OutputKind.Mask
    layout.channels == 2 -> OutputKind.Lab
    layout.channels == 1 -> OutputKind.Image(grayscale = true)
    else -> OutputKind.Image(grayscale = forcesGrayscale)
}

private class Session(
    val model: CompiledModel,
    val buffers: LiteRtIoBuffers,
    val io: TfliteSignatureIo,
    val strength: Float,
    val scale: OutputScale,
    /** Non-null for mask models; the value is the model's input normalization offset. */
    val maskOffset: Float?,
    val forcesGrayscale: Boolean,
    val overlap: Int,
    private val fixedOutput: ResolvedOutput?,
) : AutoCloseable {
    val labInput: Boolean get() = fixedOutput?.kind is OutputKind.Lab
    private var legacyOutput: ResolvedOutput? = null

    val tilePixels: IntArray = IntArray(io.modelW * io.modelH)
    val inputTensor: FloatArray = FloatArray(io.imageInputChannels * io.modelW * io.modelH)
    private var pixelBuffer = IntArray(0)

    fun pixelBuffer(size: Int): IntArray {
        if (pixelBuffer.size < size) pixelBuffer = IntArray(size)
        return pixelBuffer
    }

    fun resolveOutput(outputArray: FloatArray): ResolvedOutput {
        fixedOutput?.let { return it }
        legacyOutput?.let { return it }
        val layout = OutputLayout(
            channels = if (outputArray.size == io.modelW * io.modelH * 3) 3 else 1,
            width = io.modelW,
            height = io.modelH,
            nchw = false,
        )
        val resolved = ResolvedOutput(
            layout, resolveOutputKind(layout, maskOffset, forcesGrayscale)
        )
        legacyOutput = resolved
        return resolved
    }

    override fun close() {
        buffers.close()
    }
}

private class BitmapTileSink(
    outputWidth: Int,
    outputHeight: Int,
    private val scale: OutputScale,
) : AutoCloseable {
    private var result: Bitmap? = createBitmap(outputWidth, outputHeight, Bitmap.Config.ARGB_8888)
    private val canvas = Canvas(result!!)
    private val paint = Paint().apply {
        isAntiAlias = false
        isFilterBitmap = false
        xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC)
    }

    @Synchronized
    fun accept(tile: Tile, processed: Bitmap) {
        try {
            check(result != null) { "Tile sink is already finished" }
            val expandLeft = tile.core.x - tile.src.x
            val expandTop = tile.core.y - tile.src.y
            val cropLeft =
                scale.scaleX(expandLeft).coerceIn(0, (processed.width - 1).coerceAtLeast(0))
            val cropTop =
                scale.scaleY(expandTop).coerceIn(0, (processed.height - 1).coerceAtLeast(0))
            val destX = scale.scaleX(tile.core.x)
            val destY = scale.scaleY(tile.core.y)
            val cropW = (scale.scaleX(tile.core.x + tile.core.width) - destX)
                .coerceIn(1, processed.width - cropLeft)
            val cropH = (scale.scaleY(tile.core.y + tile.core.height) - destY)
                .coerceIn(1, processed.height - cropTop)
            canvas.drawBitmap(
                processed,
                Rect(cropLeft, cropTop, cropLeft + cropW, cropTop + cropH),
                Rect(destX, destY, destX + cropW, destY + cropH),
                paint
            )
        } finally {
            processed.recycle()
        }
    }

    fun finish(): Bitmap {
        val bitmap = checkNotNull(result) { "Tile sink is already finished" }
        result = null
        return bitmap
    }

    override fun close() {
        result?.recycle()
        result = null
    }
}

private class SynchronizedPixelSource(private val delegate: PixelSource) : PixelSource {
    override val width: Int get() = delegate.width
    override val height: Int get() = delegate.height
    override val hasAlpha: Boolean get() = delegate.hasAlpha

    @Synchronized
    override fun getPixels(region: Region, pixels: IntArray, stride: Int) =
        delegate.getPixels(region, pixels, stride)

    @Synchronized
    override fun decodeRegion(region: Region): Bitmap = delegate.decodeRegion(region)
}
