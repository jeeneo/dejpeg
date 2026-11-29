package com.je.dejpeg.processing.onnx

import android.content.Context
import android.graphics.Bitmap
import com.je.dejpeg.data.ThreadUtils
import com.je.dejpeg.onnx.OnnxProcessor
import com.je.dejpeg.processing.ProcessingParams
import com.je.dejpeg.utils.ImageLoadingHelper
import com.je.dejpeg.utils.ImageSource
import com.je.dejpeg.utils.recycleIfNeeded
import java.io.File

class OnnxProcessorAdapter(context: Context) : OnnxRunner {
    private val processor = OnnxProcessor(context)

    override fun run(
        file: File,
        params: ProcessingParams.ONNX,
        onProgress: (done: Int, total: Int) -> Unit,
        onMerging: () -> Unit,
    ): Bitmap {
        val bitmap = ImageLoadingHelper.loadBitmap(ImageSource.FromFile(file))
            ?: throw IllegalStateException("Failed to decode image")
        return try {
            processor.run(
                bitmap = bitmap,
                modelPath = params.modelPath,
                strength = params.strength,
                chunkSize = params.chunkSize,
                overlapSize = params.overlapSize,
                workers = ThreadUtils.resolveThreadCount(params.onnxDeviceThreads),
                onProgress = onProgress,
                onMerging = onMerging,
            )
        } finally {
            bitmap.recycleIfNeeded()
        }
    }
}
