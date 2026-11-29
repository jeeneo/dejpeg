/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.onnx

import ai.onnxruntime.NodeInfo
import ai.onnxruntime.OnnxJavaType
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtException
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.ceil

/**
 * Semi-frozen deprecated ONNX tile processor
 */
class OnnxProcessor(context: Context) {
    private val appContext = context.applicationContext
    private var currentSession: OrtSession? = null
    private var currentPath: String? = null

    @Synchronized
    private fun loadSession(modelPath: String): OrtSession {
        currentSession?.takeIf { currentPath == modelPath }?.let { return it }
        closeSession()
        val modelFile = File(modelPath)
        if (!modelFile.exists()) {
            throw IllegalStateException("ONNX model does not exist: $modelPath")
        }
        val environment = OrtEnvironment.getEnvironment()
        val options = OrtSession.SessionOptions()
        configureSessionOptions(options, modelFile.name)
        currentSession = environment.createSession(modelFile.absolutePath, options)
        currentPath = modelPath
        Log.d(TAG, "Loaded ONNX model: ${modelFile.name}")
        return currentSession!!
    }

    @Synchronized
    private fun closeSession() {
        runCatching { currentSession?.close() }.onFailure {
            Log.e(TAG, "Error closing ONNX session", it)
        }
        currentSession = null
        currentPath = null
    }

    private fun configureSessionOptions(options: OrtSession.SessionOptions, modelName: String) {
        try {
            options.setIntraOpNumThreads(1)
            options.setInterOpNumThreads(1)
        } catch (e: OrtException) {
            Log.e(TAG, "Error setting ONNX thread counts", e)
        }
        try {
            when {
                modelName.endsWith(".ort") -> options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.NO_OPT)

                modelName.startsWith("fbcnn_") -> options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)

                modelName.startsWith("scunet_") -> options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.NO_OPT)

                modelName.contains("rmbg") -> options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.NO_OPT)

                else -> options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
            }
        } catch (e: OrtException) {
            Log.e(TAG, "Error setting ONNX optimization level", e)
        }
    }

    fun run(
        bitmap: Bitmap,
        modelPath: String,
        strength: Float,
        chunkSize: Int,
        overlapSize: Int,
        workers: Int,
        onProgress: (done: Int, total: Int) -> Unit,
        onMerging: () -> Unit,
    ): Bitmap {
        val session = loadSession(modelPath)
        val info = ModelInfo(
            modelName = File(modelPath).name,
            strength = strength,
            session = session,
            chunkSize = chunkSize,
            overlapSize = overlapSize,
        )
        return try {
            processBitmap(session, bitmap, info, workers, onProgress, onMerging)
        } catch (e: Exception) {
            Log.e(TAG, "ONNX processing failed", e)
            throw e
        }
    }

    private fun processBitmap(
        session: OrtSession,
        inputBitmap: Bitmap,
        info: ModelInfo,
        workers: Int,
        onProgress: (done: Int, total: Int) -> Unit,
        onMerging: () -> Unit,
    ): Bitmap {
        val width = inputBitmap.width
        val height = inputBitmap.height
        if (width <= 0 || height <= 0) throw IllegalArgumentException("Empty input image")

        val hasTransparency = inputBitmap.hasAlpha()
        val processingConfig = Bitmap.Config.ARGB_8888
        val bitmapToProcess = if (inputBitmap.config != processingConfig) {
            inputBitmap.copy(processingConfig, true)
                ?: throw IllegalStateException("Failed to copy input bitmap")
        } else {
            inputBitmap
        }

        try {
            val isBackgroundRemover = info.isSequentialOnly
            val expectedWidth = info.expectedWidth
            val expectedHeight = info.expectedHeight
            val expNotNull = expectedWidth != null && expectedHeight != null

            if (isBackgroundRemover && expectedWidth != null && expectedHeight != null) {
                return processChunk(
                    session, bitmapToProcess, processingConfig, hasTransparency, info
                )
            }

            val effectiveMaxChunkSize = if (expectedWidth != null && expectedHeight != null) {
                minOf(expectedWidth, expectedHeight)
            } else {
                info.chunkSize
            }
            val mustTile = if (expectedWidth != null && expectedHeight != null) {
                width > expectedWidth || height > expectedHeight
            } else {
                width > effectiveMaxChunkSize || height > effectiveMaxChunkSize
            }

            if (!mustTile) {
                return processChunk(
                    session, bitmapToProcess, processingConfig, hasTransparency, info
                )
            }

            return processTiled(
                session = session,
                inputBitmap = bitmapToProcess,
                info = info,
                config = processingConfig,
                hasTransparency = hasTransparency,
                maxChunkSize = effectiveMaxChunkSize,
                workers = workers,
                onProgress = onProgress,
                onMerging = onMerging,
            )
        } finally {
            if (bitmapToProcess !== inputBitmap) bitmapToProcess.recycle()
        }
    }

    private fun computeEvenTileBoundaries(
        totalSize: Int,
        maxTileSize: Int,
    ): List<Pair<Int, Int>> {
        if (totalSize <= maxTileSize) return listOf(0 to totalSize)

        val count = ceil(totalSize.toFloat() / maxTileSize).toInt().coerceAtLeast(1)
        val baseSize = totalSize / count
        val remainder = totalSize % count

        val result = mutableListOf<Pair<Int, Int>>()
        var offset = 0
        for (i in 0 until count) {
            val size = if (i < count - remainder) baseSize else baseSize + 1
            result.add(offset to size)
            offset += size
        }
        return result
    }

    private fun processTiled(
        session: OrtSession,
        inputBitmap: Bitmap,
        info: ModelInfo,
        config: Bitmap.Config,
        hasTransparency: Boolean,
        maxChunkSize: Int,
        workers: Int,
        onProgress: (done: Int, total: Int) -> Unit,
        onMerging: () -> Unit,
    ): Bitmap {
        val width = inputBitmap.width
        val height = inputBitmap.height
        val overlap = info.overlap
        val maxTileSize = (maxChunkSize - 2 * overlap).coerceAtLeast(1)
        val colBounds = computeEvenTileBoundaries(width, maxTileSize)
        val rowBounds = computeEvenTileBoundaries(height, maxTileSize)
        val cols = colBounds.size
        val rows = rowBounds.size
        Log.d(
            TAG,
            "Tiled ONNX: image=${width}x${height}, maxChunkSize=$maxChunkSize, " + "maxTileSize=$maxTileSize, grid=${cols}x${rows}, overlap=$overlap"
        )

        val chunksDir = File(appContext.cacheDir, CHUNKS_DIR)
        chunksDir.deleteRecursively()
        chunksDir.mkdirs()
        val chunkInfoList = mutableListOf<ChunkInfo>()

        try {
            var chunkIndex = 0
            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    val (tileX, tileW) = colBounds[col]
                    val (tileY, tileH) = rowBounds[row]
                    if (tileW <= 0 || tileH <= 0) continue

                    val expandLeft = if (col > 0) minOf(overlap, tileX) else 0
                    val expandTop = if (row > 0) minOf(overlap, tileY) else 0
                    val expandRight = if (col < cols - 1) overlap else 0
                    val expandBottom = if (row < rows - 1) overlap else 0

                    val extractX = tileX - expandLeft
                    val extractY = tileY - expandTop
                    val extractRight = (tileX + tileW + expandRight).coerceAtMost(width)
                    val extractBottom = (tileY + tileH + expandBottom).coerceAtMost(height)
                    val extractW = extractRight - extractX
                    val extractH = extractBottom - extractY
                    if (extractW <= 0 || extractH <= 0) continue

                    val extract = Bitmap.createBitmap(
                        inputBitmap, extractX, extractY, extractW, extractH
                    )
                    val converted = if (extract.config != config) {
                        val temp = extract.copy(config, true)
                        extract.recycle()
                        temp ?: throw IllegalStateException("Failed to convert tile")
                    } else {
                        extract
                    }
                    val inputFile = File(chunksDir, "chunk_${chunkIndex}.png")
                    val processedFile = File(chunksDir, "chunk_${chunkIndex}_processed.png")
                    FileOutputStream(inputFile).use { output ->
                        converted.compress(Bitmap.CompressFormat.PNG, 100, output)
                    }
                    converted.recycle()

                    chunkInfoList.add(
                        ChunkInfo(
                            index = chunkIndex,
                            inputFile = inputFile,
                            processedFile = processedFile,
                            x = tileX,
                            y = tileY,
                            width = tileW,
                            height = tileH,
                            expandLeft = expandLeft,
                            expandTop = expandTop,
                        )
                    )
                    chunkIndex++
                }
            }

            val totalChunks = chunkInfoList.size
            if (totalChunks == 0) throw IllegalStateException("No tiles to process")
            val parallelWorkers = workers.coerceIn(1, totalChunks)
            val completed = AtomicInteger(0)
            Log.d(
                TAG, "Processing $totalChunks ONNX tile(s) with $parallelWorkers worker(s)"
            )

            if (parallelWorkers <= 1) {
                chunkInfoList.forEach { chunk ->
                    processSingleChunk(
                        session,
                        chunk,
                        config,
                        hasTransparency,
                        info,
                        totalChunks,
                        completed,
                        onProgress
                    )
                }
            } else {
                val pool = Executors.newFixedThreadPool(parallelWorkers)
                try {
                    val futures = pool.invokeAll(
                        chunkInfoList.map { chunk ->
                            Callable {
                                processSingleChunk(
                                    session,
                                    chunk,
                                    config,
                                    hasTransparency,
                                    info,
                                    totalChunks,
                                    completed,
                                    onProgress
                                )
                            }
                        })
                    futures.forEach { future ->
                        try {
                            future.get()
                        } catch (e: ExecutionException) {
                            throw e.cause ?: e
                        }
                    }
                } finally {
                    pool.shutdownNow()
                }
            }

            onMerging()
            val result = Bitmap.createBitmap(width, height, config)
            val canvas = Canvas(result)
            for (chunk in chunkInfoList) {
                val processed = BitmapFactory.decodeFile(chunk.processedFile.absolutePath)
                    ?: throw IllegalStateException("Failed to load processed tile ${chunk.index}")
                canvas.drawBitmap(processed, chunk.x.toFloat(), chunk.y.toFloat(), null)
                processed.recycle()
            }
            return result
        } finally {
            chunksDir.deleteRecursively()
        }
    }

    private fun processSingleChunk(
        session: OrtSession,
        chunkInfo: ChunkInfo,
        config: Bitmap.Config,
        hasAlpha: Boolean,
        info: ModelInfo,
        totalChunks: Int,
        completed: AtomicInteger,
        onProgress: (done: Int, total: Int) -> Unit,
    ) {
        val loaded = BitmapFactory.decodeFile(chunkInfo.inputFile.absolutePath)
            ?: throw IllegalStateException("Failed to load tile ${chunkInfo.index}")
        val processed = try {
            processChunk(session, loaded, config, hasAlpha, info)
        } finally {
            loaded.recycle()
        }

        val cropped =
            if (chunkInfo.expandLeft > 0 || chunkInfo.expandTop > 0 || processed.width > chunkInfo.width || processed.height > chunkInfo.height) {
                val result = Bitmap.createBitmap(
                    processed,
                    chunkInfo.expandLeft,
                    chunkInfo.expandTop,
                    chunkInfo.width,
                    chunkInfo.height,
                )
                processed.recycle()
                result
            } else {
                processed
            }

        try {
            FileOutputStream(chunkInfo.processedFile).use { output ->
                cropped.compress(Bitmap.CompressFormat.PNG, 100, output)
            }
            chunkInfo.inputFile.delete()
        } finally {
            cropped.recycle()
        }
        synchronized(completed) {
            onProgress(completed.incrementAndGet(), totalChunks)
        }
    }

    private fun scaleBitmap(src: Bitmap, width: Int, height: Int): Bitmap {
        var current = src
        while (current.width > width * 2 || current.height > height * 2) {
            val next = drawScaled(
                current,
                (current.width / 2).coerceAtLeast(width),
                (current.height / 2).coerceAtLeast(height),
            )
            if (current !== src) current.recycle()
            current = next
        }
        val result = drawScaled(current, width, height)
        if (current !== src) current.recycle()
        return result
    }

    private fun drawScaled(src: Bitmap, width: Int, height: Int): Bitmap {
        val dst = Bitmap.createBitmap(
            width, height, src.config ?: Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(dst)
        val paint = Paint().apply {
            isAntiAlias = true
            isFilterBitmap = true
        }
        canvas.drawBitmap(
            src,
            android.graphics.Rect(0, 0, src.width, src.height),
            android.graphics.Rect(0, 0, width, height),
            paint,
        )
        return dst
    }

    private fun processChunk(
        session: OrtSession,
        chunk: Bitmap,
        config: Bitmap.Config,
        hasAlpha: Boolean,
        info: ModelInfo,
    ): Bitmap {
        val originalW = chunk.width
        val originalH = chunk.height

        val isRmbg = info.modelName?.contains("rmbg", ignoreCase = true) == true
        val isU2Net = info.modelName?.contains("u2net", ignoreCase = true) == true
        val isBackgroundRemover = isRmbg || isU2Net
        val modelW = info.expectedWidth
        val modelH = info.expectedHeight

        if (isBackgroundRemover && modelW != null && modelH != null) {
            val scaled = scaleBitmap(chunk, modelW, modelH)
            val pixels = IntArray(modelW * modelH)
            scaled.getPixels(pixels, 0, modelW, 0, 0, modelW, modelH)
            scaled.recycle()

            val inputArray = FloatArray(3 * modelW * modelH)
            val normOffset = if (isRmbg) 0.5f else 0f
            for (i in 0 until modelW * modelH) {
                val color = pixels[i]
                inputArray[i] = (Color.red(color) / 255f) - normOffset
                inputArray[modelW * modelH + i] = (Color.green(color) / 255f) - normOffset
                inputArray[2 * modelW * modelH + i] = (Color.blue(color) / 255f) - normOffset
            }

            val environment = OrtEnvironment.getEnvironment()
            val inputShape = longArrayOf(1, 3, modelH.toLong(), modelW.toLong())
            val inputTensor = OnnxTensor.createTensor(
                environment, FloatBuffer.wrap(inputArray), inputShape
            )
            val inputs = mapOf(info.inputName to inputTensor)

            return inputTensor.use {
                session.run(inputs).use { sessionResult ->
                    val (outputArray, _) = extractOutputArray(
                        sessionResult[0].value, 1, modelH, modelW
                    )
                    var max = outputArray[0]
                    var min = outputArray[0]
                    for (value in outputArray) {
                        if (value > max) max = value
                        if (value < min) min = value
                    }
                    val range = (max - min).coerceAtLeast(1e-6f)
                    val mask = Bitmap.createBitmap(
                        modelW, modelH, Bitmap.Config.ARGB_8888
                    )
                    val maskPixels = IntArray(modelW * modelH)
                    for (i in 0 until modelW * modelH) {
                        val alpha = clamp255(((outputArray[i] - min) / range) * 255f)
                        maskPixels[i] = Color.argb(255, alpha, alpha, alpha)
                    }
                    mask.setPixels(maskPixels, 0, modelW, 0, 0, modelW, modelH)

                    val scaledMask = Bitmap.createScaledBitmap(
                        mask, originalW, originalH, true
                    )
                    mask.recycle()
                    val originalPixels = IntArray(originalW * originalH)
                    chunk.getPixels(
                        originalPixels, 0, originalW, 0, 0, originalW, originalH
                    )
                    val maskPixelsScaled = IntArray(originalW * originalH)
                    scaledMask.getPixels(
                        maskPixelsScaled, 0, originalW, 0, 0, originalW, originalH
                    )
                    scaledMask.recycle()

                    val result = Bitmap.createBitmap(originalW, originalH, config)
                    val outPixels = IntArray(originalW * originalH)
                    for (i in 0 until originalW * originalH) {
                        outPixels[i] = Color.argb(
                            Color.red(maskPixelsScaled[i]),
                            Color.red(originalPixels[i]),
                            Color.green(originalPixels[i]),
                            Color.blue(originalPixels[i]),
                        )
                    }
                    result.setPixels(outPixels, 0, originalW, 0, 0, originalW, originalH)
                    result
                }
            }
        }

        val w = info.expectedWidth?.takeIf { it > 0 } ?: maxOf(
            roundUp(originalW, MODEL_PAD_FACTOR), info.minSpatialSize
        )
        val h = info.expectedHeight?.takeIf { it > 0 } ?: maxOf(
            roundUp(originalH, MODEL_PAD_FACTOR), info.minSpatialSize
        )
        val needsPadding = w != originalW || h != originalH

        val paddedChunk = if (needsPadding) {
            val padded = Bitmap.createBitmap(w, h, config)
            val canvas = Canvas(padded)
            canvas.drawBitmap(chunk, 0f, 0f, null)
            if (w > originalW) {
                val rightStrip = Bitmap.createBitmap(chunk, originalW - 1, 0, 1, originalH)
                for (x in originalW until w) {
                    canvas.drawBitmap(rightStrip, x.toFloat(), 0f, null)
                }
                rightStrip.recycle()
            }
            if (h > originalH) {
                val bottomStrip = Bitmap.createBitmap(padded, 0, originalH - 1, w, 1)
                for (y in originalH until h) {
                    canvas.drawBitmap(bottomStrip, 0f, y.toFloat(), null)
                }
                bottomStrip.recycle()
            }
            padded
        } else {
            chunk
        }

        val inputChannels = info.inputChannels
        val outputChannels = info.outputChannels
        val pixels = IntArray(w * h)
        paddedChunk.getPixels(pixels, 0, w, 0, 0, w, h)
        val inputArray = FloatArray(inputChannels * w * h)
        val alphaChannel = if (hasAlpha) FloatArray(w * h) else null
        for (i in 0 until w * h) {
            val color = pixels[i]
            if (inputChannels == 1) {
                val gray = (Color.red(color) + Color.green(color) + Color.blue(color)) / 3
                inputArray[i] = gray / 255f
            } else {
                inputArray[i] = Color.red(color) / 255f
                inputArray[w * h + i] = Color.green(color) / 255f
                inputArray[2 * w * h + i] = Color.blue(color) / 255f
            }
            if (hasAlpha) {
                alphaChannel!![i] = Color.alpha(color) / 255f
            }
        }

        val environment = OrtEnvironment.getEnvironment()
        val inputShape = longArrayOf(1, inputChannels.toLong(), h.toLong(), w.toLong())
        val inputs = mutableMapOf<String, OnnxTensor>()
        val inputTensor = if (info.isFp16) {
            val fp16Array = ShortArray(inputArray.size) { i -> floatToFloat16(inputArray[i]) }
            val byteBuffer =
                ByteBuffer.allocateDirect(fp16Array.size * 2).order(ByteOrder.nativeOrder())
            byteBuffer.asShortBuffer().put(fp16Array)
            byteBuffer.rewind()
            OnnxTensor.createTensor(
                environment, byteBuffer, inputShape, OnnxJavaType.FLOAT16
            )
        } else {
            OnnxTensor.createTensor(
                environment, FloatBuffer.wrap(inputArray), inputShape
            )
        }
        inputs[info.inputName] = inputTensor

        for ((key, nodeInfo) in info.inputInfoMap) {
            if (key == info.inputName) continue
            val tensorInfo = nodeInfo.info as? TensorInfo ?: continue
            if (tensorInfo.type == OnnxJavaType.FLOAT || tensorInfo.type == OnnxJavaType.FLOAT16) {
                val shape = tensorInfo.shape.clone()
                for (i in shape.indices) {
                    if (shape[i] == -1L) shape[i] = 1L
                }
                if (shape.size == 2 && shape[0] == 1L && shape[1] == 1L) {
                    val strengthTensor = if (tensorInfo.type == OnnxJavaType.FLOAT16) {
                        val strengthFp16 = floatToFloat16(info.strength / 100f)
                        val byteBuffer = ByteBuffer.allocateDirect(2).order(ByteOrder.nativeOrder())
                        byteBuffer.asShortBuffer().put(strengthFp16)
                        byteBuffer.rewind()
                        OnnxTensor.createTensor(
                            environment, byteBuffer, shape, OnnxJavaType.FLOAT16
                        )
                    } else {
                        OnnxTensor.createTensor(
                            environment,
                            FloatBuffer.wrap(floatArrayOf(info.strength / 100f)),
                            shape,
                        )
                    }
                    inputs[key] = strengthTensor
                }
            }
        }

        val result = try {
            session.run(inputs).use { sessionResult ->
                val (outputArray, actualOutputChannels) = extractOutputArray(
                    sessionResult[0].value, outputChannels, h, w
                )
                val fullResult = Bitmap.createBitmap(w, h, config)
                val outPixels = IntArray(w * h)
                for (i in 0 until w * h) {
                    val alpha = if (hasAlpha) clamp255(alphaChannel!![i] * 255f) else 255

                    if (actualOutputChannels == 1) {
                        val gray = clamp255(outputArray[i] * 255f)
                        outPixels[i] = Color.argb(alpha, gray, gray, gray)
                    } else {
                        val r = clamp255(outputArray[i] * 255f)
                        val g = clamp255(outputArray[w * h + i] * 255f)
                        val b = clamp255(outputArray[2 * w * h + i] * 255f)
                        outPixels[i] = if (info.forcesGrayscale) {
                            val gray =
                                (0.299f * r + 0.587f * g + 0.114f * b).toInt().coerceIn(0, 255)
                            Color.argb(alpha, gray, gray, gray)
                        } else {
                            Color.argb(alpha, r, g, b)
                        }
                    }
                }
                fullResult.setPixels(outPixels, 0, w, 0, 0, w, h)

                if (needsPadding) {
                    val cropped = Bitmap.createBitmap(fullResult, 0, 0, originalW, originalH)
                    fullResult.recycle()
                    cropped
                } else {
                    fullResult
                }
            }
        } finally {
            inputs.values.forEach { it.close() }
            if (needsPadding) paddedChunk.recycle()
        }
        return result
    }

    private fun clamp255(value: Float): Int = 0.coerceAtLeast(255.coerceAtMost(value.toInt()))

    @Suppress("UNCHECKED_CAST")
    private fun extractOutputArray(
        outputValue: Any,
        channels: Int,
        h: Int,
        w: Int,
    ): Pair<FloatArray, Int> = when (outputValue) {
        is FloatArray -> outputValue to channels

        is ShortArray -> {
            FloatArray(outputValue.size) { i -> float16ToFloat(outputValue[i]) } to channels
        }

        is Array<*> -> {
            try {
                val array = outputValue as Array<Array<Array<FloatArray>>>
                val actualChannels = array[0].size
                val out = FloatArray(channels * h * w)
                val channelsToProcess = minOf(channels, actualChannels)
                for (channel in 0 until channelsToProcess) {
                    for (y in 0 until h) {
                        for (x in 0 until w) {
                            out[channel * h * w + y * w + x] = array[0][channel][y][x]
                        }
                    }
                }
                out to actualChannels
            } catch (e: Exception) {
                try {
                    val array = outputValue as Array<Array<Array<ShortArray>>>
                    val actualChannels = array[0].size
                    val out = FloatArray(channels * h * w)
                    val channelsToProcess = minOf(channels, actualChannels)
                    for (channel in 0 until channelsToProcess) {
                        for (y in 0 until h) {
                            for (x in 0 until w) {
                                out[channel * h * w + y * w + x] =
                                    float16ToFloat(array[0][channel][y][x])
                            }
                        }
                    }
                    out to actualChannels
                } catch (e2: Exception) {
                    throw RuntimeException(
                        "Failed to extract ONNX output: ${e.message}, ${e2.message}"
                    )
                }
            }
        }

        else -> throw RuntimeException(
            "Unexpected ONNX output type: ${outputValue.javaClass}"
        )
    }

    private data class ChunkInfo(
        val index: Int,
        val inputFile: File,
        val processedFile: File,
        val x: Int,
        val y: Int,
        val width: Int,
        val height: Int,
        val expandLeft: Int,
        val expandTop: Int,
    )

    private class ModelInfo(
        val modelName: String?,
        val strength: Float,
        session: OrtSession,
        chunkSize: Int,
        overlapSize: Int,
    ) {
        val inputName: String
        val inputInfoMap: Map<String, NodeInfo>
        val inputChannels: Int
        val outputChannels: Int
        val isFp16: Boolean
        val chunkSize: Int = chunkSize
        val overlap: Int
        val expectedWidth: Int?
        val expectedHeight: Int?
        val minSpatialSize: Int
        val forcesGrayscale: Boolean
        val isSequentialOnly: Boolean

        init {
            inputInfoMap = session.inputInfo
            var foundInputName: String? = null
            var foundInputChannels = 3
            var foundOutputChannels = 3
            var foundIsFp16 = false
            var foundExpectedWidth: Int? = null
            var foundExpectedHeight: Int? = null

            for ((key, nodeInfo) in inputInfoMap) {
                val tensorInfo = nodeInfo.info as? TensorInfo ?: continue
                val shape = tensorInfo.shape
                if ((tensorInfo.type == OnnxJavaType.FLOAT || tensorInfo.type == OnnxJavaType.FLOAT16) && shape.size == 4) {
                    foundInputName = key
                    foundInputChannels = if (shape[1] == 1L) 1 else 3
                    foundIsFp16 = tensorInfo.type == OnnxJavaType.FLOAT16
                    if (shape[2] > 0) foundExpectedHeight = shape[2].toInt()
                    if (shape[3] > 0) foundExpectedWidth = shape[3].toInt()
                    break
                }
            }

            for ((_, nodeInfo) in session.outputInfo) {
                val tensorInfo = nodeInfo.info as? TensorInfo ?: continue
                val shape = tensorInfo.shape
                if ((tensorInfo.type == OnnxJavaType.FLOAT || tensorInfo.type == OnnxJavaType.FLOAT16) && shape.size == 4) {
                    foundOutputChannels = if (shape[1] == 1L) 1 else 3
                    break
                }
            }

            inputName =
                foundInputName ?: throw IllegalStateException("Could not find a 4D input tensor")
            inputChannels = foundInputChannels
            outputChannels = foundOutputChannels
            isFp16 = foundIsFp16

            val normalizedName = modelName?.lowercase()
            val fixedSize = normalizedName?.let { name ->
                FIXED_INPUT_SIZE_BY_NAME.entries.firstOrNull { name.contains(it.key) }?.value
            }
            expectedWidth = fixedSize?.first ?: foundExpectedWidth
            expectedHeight = fixedSize?.second ?: foundExpectedHeight

            val minimumOverlap = normalizedName?.let { name ->
                MIN_OVERLAP_SIZE_BY_NAME.entries.firstOrNull { name.contains(it.key) }?.value
            } ?: 0
            overlap = maxOf(overlapSize, minimumOverlap)

            minSpatialSize = normalizedName?.let { name ->
                MIN_SPATIAL_SIZE_BY_NAME.entries.firstOrNull { name.contains(it.key) }?.value
            } ?: DEFAULT_MIN_SPATIAL_SIZE

            forcesGrayscale =
                normalizedName != null && FORCE_GRAYSCALE_BY_NAME.any { normalizedName.contains(it) }
            isSequentialOnly =
                normalizedName != null && SEQUENTIAL_ONLY_MODELS.any { normalizedName.contains(it) }
        }
    }

    private fun floatToFloat16(value: Float): Short {
        val bits = java.lang.Float.floatToIntBits(value)
        val sign = (bits ushr 16) and 0x8000
        val exponent = ((bits ushr 23) and 0xFF) - 127 + 15
        var mantissa = bits and 0x7FFFFF
        if (exponent <= 0) {
            if (exponent < -10) {
                return sign.toShort()
            }
            mantissa = mantissa or 0x800000
            mantissa = mantissa shr (1 - exponent)
            return (sign or (mantissa shr 13)).toShort()
        } else if (exponent >= 0x1F) {
            return (sign or 0x7C00).toShort()
        }
        return (sign or (exponent shl 10) or (mantissa shr 13)).toShort()
    }

    private fun float16ToFloat(fp16: Short): Float {
        val bits = fp16.toInt() and 0xFFFF
        val sign = (bits and 0x8000) shl 16
        val exponent = (bits and 0x7C00) ushr 10
        val mantissa = bits and 0x3FF
        if (exponent == 0) {
            if (mantissa == 0) {
                return java.lang.Float.intBitsToFloat(sign)
            }
            var e = -14
            var m = mantissa
            while ((m and 0x400) == 0) {
                m = m shl 1
                e--
            }
            m = m and 0x3FF
            return java.lang.Float.intBitsToFloat(sign or ((e + 127) shl 23) or (m shl 13))
        } else if (exponent == 0x1F) {
            return java.lang.Float.intBitsToFloat(sign or 0x7F800000 or (mantissa shl 13))
        }
        return java.lang.Float.intBitsToFloat(
            sign or ((exponent - 15 + 127) shl 23) or (mantissa shl 13)
        )
    }

    private companion object {
        const val TAG = "OnnxProcessor"
        const val CHUNKS_DIR = "onnx_chunks"
        const val MODEL_PAD_FACTOR = 8
        const val DEFAULT_MIN_SPATIAL_SIZE = 256

        val MIN_SPATIAL_SIZE_BY_NAME = mapOf("nafnet" to 512)
        val MIN_OVERLAP_SIZE_BY_NAME = mapOf("scunet" to 128)
        val FIXED_INPUT_SIZE_BY_NAME = mapOf(
            "rmbg" to (1024 to 1024),
            "u2net" to (320 to 320),
        )
        val FORCE_GRAYSCALE_BY_NAME = setOf("1xBook-Compact")
        val SEQUENTIAL_ONLY_MODELS = setOf("rmbg", "u2net")

        fun roundUp(value: Int, multiple: Int): Int = ((value + multiple - 1) / multiple) * multiple
    }
}
