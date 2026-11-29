/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.utils

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.je.dejpeg.BuildConfig
import com.je.dejpeg.R
import com.je.dejpeg.data.AppPreferences
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

enum class ModelType(val extensions: List<String>, val enabled: Boolean = true) {
    OIDN(listOf(".tza"), BuildConfig.OIDN_ENABLED), LITERT(listOf(".tflite")), ONNX(
        listOf(
            ".onnx", ".ort"
        ), BuildConfig.ONNX_ENABLED
    );

    fun matches(filename: String): Boolean {
        if (!enabled) return false
        val lower = filename.lowercase()
        return extensions.any { lower.endsWith(it) }
    }

    companion object {
        fun fromFilename(filename: String): ModelType? =
            entries.find { it.enabled && it.matches(filename) }

        fun fromString(value: String?): ModelType =
            entries.find { it.enabled && it.name == value } ?: LITERT
    }
}

internal fun longestModelInfoKey(keys: Collection<String>, modelName: String): String? =
    keys.filter { modelName.contains(it, ignoreCase = true) }.maxByOrNull { it.length }

class ModelManager private constructor(
    private val context: Context
) {
    private val appPreferences = AppPreferences()
    private fun getTzaModelsDir(context: Context): File = File(context.filesDir, "models/tza")
    private fun getLiteRtModelsDir(context: Context): File = File(context.filesDir, "models/litert")
    private fun getOnnxModelsDir(context: Context): File = File(context.filesDir, "models/onnx")
    private fun getModelsDir(type: ModelType = ModelType.LITERT): File {
        return when (type) {
            ModelType.OIDN -> getTzaModelsDir(context)
            ModelType.LITERT -> getLiteRtModelsDir(context)
            ModelType.ONNX -> getOnnxModelsDir(context)
        }
    }

    companion object {
        private const val STARTER_MODELS_ASSET_DIR = "embedlitert"
        const val STARTER_MODEL_NAME = "1x_StarSample_V2.0_Lite_NS_fp16.tflite"
        private const val GPU_DELEGATE_CACHE_DIR = "gpu_delegate_cache"
        private val MODEL_INFO_RES_IDS = mapOf(
            "fbcnn_color" to R.string.model_info_fbcnn_color,
            "fbcnn_gray" to R.string.model_info_fbcnn_gray,
            "fbcnn_gray_double" to R.string.model_info_fbcnn_gray_double,
            "scunet_color_real_gan" to R.string.model_info_scunet_color_real_gan,
            "scunet_color_real_psnr" to R.string.model_info_scunet_color_real_psnr,
            "scunet_color_15" to R.string.model_info_scunet_color_15,
            "scunet_color_25" to R.string.model_info_scunet_color_25,
            "scunet_color_50" to R.string.model_info_scunet_color_50,
            "scunet_gray_15" to R.string.model_info_scunet_gray_15,
            "scunet_gray_25" to R.string.model_info_scunet_gray_25,
            "scunet_gray_50" to R.string.model_info_scunet_gray_50,
            "NAFNet-GoPro" to R.string.model_info_nafnet_gopro,
            "NAFNet-SIDD" to R.string.model_info_nafnet_sidd,
            "1x-Archivist_AntiLines" to R.string.model_info_1x_archivist_anti_lines,
            "1x-Archivist_Medium" to R.string.model_info_1x_archivist_medium,
            "1x-Archivist_RGB" to R.string.model_info_1x_archivist_rgb,
            "1x-Archivist_Rough" to R.string.model_info_1x_archivist_rough,
            "1x-Archivist_Soft" to R.string.model_info_1x_archivist_soft,
            "1x-AnimeUndeint-Compact" to R.string.model_info_1x_anime_undeint_compact,
            "1x-BroadcastToStudio_Compact-fp16" to R.string.model_info_1x_broadcast_to_studio_compact,
            "1x-Dotzilla-Compact" to R.string.model_info_1x_dotzilla_compact,
            "1x-HurrDeblur-SuperUltraCompact" to R.string.model_info_1x_hurr_deblur_super_ultra_compact,
            "1x-WB-Denoise-fp16" to R.string.model_info_1x_wb_denoise,
            "1xBook-Compact-fp16" to R.string.model_info_1x_book_compact,
            "1xOverExposureCorrection_compact-fp16" to R.string.model_info_1x_over_exposure_correction_compact,
            "1x-RGB-max-Denoise-fp16" to R.string.model_info_1x_rgb_max_denoise,
            "1x-span-anime-pretrain-fp16" to R.string.model_info_1x_span_anime_pretrain,
            "1x-SuperUltraCompact-Pretrain" to R.string.model_info_1x_super_ultra_compact_pretrain,
            "1x-UltraCompact-Pretrain" to R.string.model_info_1x_ultra_compact_pretrain,
            "1x_StarSample_V2.0_Lite_NS" to R.string.model_info_1x_starsample,

            // other compression
            "1x-NMKD-Jaywreck3-Lite" to R.string.model_info_1x_nmkd_jaywreck3_lite,

            // colorization
            "ddcolor_tiny" to R.string.model_info_ddcolor_tiny,

            // "special", like me
            "rmbg" to R.string.model_info_background_removal_bria_rmbg,
            "u2net" to R.string.model_info_background_removal_u2net
        )

        private val FORCE_GRAYSCALE_BY_NAME = setOf(
            "1xBook-Compact"
        )

        fun forcesGrayscale(modelName: String?): Boolean {
            val normalized = modelName?.lowercase() ?: return false
            return FORCE_GRAYSCALE_BY_NAME.any { normalized.contains(it.lowercase()) }
        }

        fun gpuCacheToken(modelName: String): String =
            modelName.replace("[^a-zA-Z0-9_-]".toRegex(), "_").trimEnd('_')

        fun gpuCacheDir(context: Context): File = File(context.cacheDir, GPU_DELEGATE_CACHE_DIR)

        fun gpuCacheFiles(context: Context, modelName: String): List<File> {
            val dir = gpuCacheDir(context)
            if (!dir.exists()) return emptyList()
            val prefix = gpuCacheToken(modelName)
            return dir.listFiles { f -> f.name.startsWith(prefix) }?.toList() ?: emptyList()
        }

        fun gpuCacheExists(context: Context, modelName: String): Boolean =
            gpuCacheFiles(context, modelName).isNotEmpty()

        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var instance: ModelManager? = null

        fun get(context: Context): ModelManager = instance ?: synchronized(this) {
            instance ?: ModelManager(context.applicationContext).also { instance = it }
        }
    }

    fun getLegacyOnnxModels(): List<String> {
        val modelsDir = getOnnxModelsDir(context)
        if (!modelsDir.exists()) return emptyList()
        return modelsDir.listFiles { _, name -> name.lowercase().endsWith(".onnx") }
            ?.map { it.name }.orEmpty()
    }

    fun deleteLegacyOnnxModels(): Boolean {
        val modelsDir = getOnnxModelsDir(context)
        if (!modelsDir.exists()) return true
        val deleted = modelsDir.deleteRecursively()
        Log.d("ModelManager", "Deleted onnx directory: $deleted ($modelsDir)")
        return deleted
    }

    fun hasActiveModel(type: ModelType = ModelType.LITERT): Boolean {
        val activeModel = getActiveModelName(type)
        return activeModel != null && File(getModelsDir(type), activeModel).exists()
    }

    fun getActiveModelName(type: ModelType = ModelType.LITERT): String? {
        val selection = appPreferences.loadActiveModel() ?: return null
        if (selection.type != type) return null
        return selection.modelName
    }

    fun setActiveModel(modelName: String) {
        val modelType = ModelType.fromFilename(modelName)
        if (modelType == null) {
            Log.w(
                "ModelManager",
                "setActiveModel called with filename that doesn't match any known type: $modelName"
            )
            return
        }
        Log.d("ModelManager", "setActiveModel($modelType) called with: $modelName")
        appPreferences.saveActiveModel(modelType, modelName)
        Log.d("ModelManager", "Active $modelType model saved to SharedPreferences: $modelName")
    }

    private fun clearActiveModel(type: ModelType) {
        if (appPreferences.loadActiveModel()?.type == type) appPreferences.clearActiveModel()
    }

    fun getInstalledModels(type: ModelType = ModelType.LITERT): List<String> {
        val modelsDir = getModelsDir(type)
        if (!modelsDir.exists()) return emptyList()
        return modelsDir.listFiles { _, name -> type.matches(name) }?.map { it.name } ?: emptyList()
    }

    fun getActiveModelPath(type: ModelType = ModelType.LITERT): String? {
        val modelName = getActiveModelName(type) ?: return null
        return getModelPath(modelName, type)
    }

    fun getModelPath(modelName: String, type: ModelType = ModelType.LITERT): String? {
        val modelFile = File(getModelsDir(type), modelName)
        return if (modelFile.exists()) modelFile.absolutePath else null
    }

    fun deleteGpuCache(modelName: String, type: ModelType = ModelType.LITERT): Boolean {
        if (type != ModelType.LITERT) return false
        val files = gpuCacheFiles(context, modelName)
        return if (files.isNotEmpty()) {
            val result = files.all { it.delete() }
            Log.d("ModelManager", "GPU cache deleted for $modelName: $result (${files.size} files)")
            result
        } else {
            false
        }
    }

    fun importModel(
        modelUri: Uri,
        onProgress: (Int) -> Unit = {},
        onSuccess: (String, ModelType) -> Unit = { _, _ -> },
        onError: (String) -> Unit = {}
    ) {
        try {
            val filename = resolveFilename(modelUri)
            val type = when {
                ModelType.OIDN.matches(filename) -> {
                    ModelType.OIDN
                }

                ModelType.LITERT.matches(filename) -> ModelType.LITERT
                ModelType.ONNX.matches(filename) -> ModelType.ONNX
                else -> {
                    onError(invalidFileTypeMessage())
                    return
                }
            }
            importModelInternal(
                modelUri,
                filename,
                type,
                onProgress,
                onSuccess = { name -> onSuccess(name, type) },
                onError
            )
        } catch (e: Exception) {
            Log.e("ModelManager", "Failed to import model", e)
            onError(e.message ?: "unknown error")
        }
    }

    private fun invalidFileTypeMessage(): String {
        val supportedTypes =
            ModelType.entries.filter { it.enabled }.flatMap { it.extensions }.joinToString(", ")
        return context.getString(R.string.invalid_file_type, "\n$supportedTypes")
    }

    private fun resolveFilename(uri: Uri): String {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return cursor.getString(idx).trim()
            }
        }
        val path = uri.path
        if (path != null && path.contains("/")) return path.substring(path.lastIndexOf('/') + 1)
            .trim()
        return uri.lastPathSegment?.trim() ?: "model.tflite"
    }

    private fun importModelInternal(
        uri: Uri,
        filename: String,
        type: ModelType,
        onProgress: (Int) -> Unit,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val modelsDir = getModelsDir(type)
            if (!modelsDir.exists()) modelsDir.mkdirs()
            val modelFile = File(modelsDir, filename)
            if (modelFile.exists()) {
                onError(context.getString(R.string.model_already_imported, filename))
                return
            }
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val size =
                    context.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize } ?: 0L
                FileOutputStream(modelFile).use { outputStream ->
                    copyWithProgress(inputStream, outputStream, size, onProgress)
                }
            }
            onProgress(100)
            onSuccess(filename)
        } catch (e: Exception) {
            Log.e("ModelManager", "Failed to import model into storage", e)
            onError(e.message ?: context.getString(R.string.failed_to_import_model))
        }
    }

    private fun copyWithProgress(
        input: InputStream, output: OutputStream, totalSize: Long, onProgress: (Int) -> Unit
    ) {
        val buffer = ByteArray(8192)
        var bytesRead: Int
        var totalRead = 0L
        var lastProgress = 0
        while (input.read(buffer).also { bytesRead = it } != -1) {
            output.write(buffer, 0, bytesRead)
            totalRead += bytesRead
            if (totalSize > 0) {
                val progress = ((totalRead * 100) / totalSize).toInt()
                if (progress != lastProgress) {
                    onProgress(progress)
                    lastProgress = progress
                }
            }
        }
    }

    fun importModels(
        modelUris: List<Uri>,
        onProgress: (Int) -> Unit = {},
        onSuccess: (String, ModelType) -> Unit = { _, _ -> },
        onError: (String) -> Unit = {}
    ) {
        val total = modelUris.size
        var index = 0
        for (uri in modelUris) {
            index++
            importModel(
                modelUri = uri, onProgress = { p ->
                    val adjusted = ((index - 1) * 100 + p) / total
                    onProgress(adjusted)
                }, onSuccess = { name, type -> onSuccess(name, type) }, onError = onError
            )
        }
    }

    private fun nextInstalledModel(type: ModelType, after: String): String? {
        val installed = getInstalledModels(type).sorted()
        return installed.firstOrNull { it > after } ?: installed.firstOrNull()
    }

    private fun anyInstalledModel(excluding: String): String? =
        ModelType.entries.firstNotNullOfOrNull { type ->
            getInstalledModels(type).sorted().firstOrNull { it != excluding }
        }

    fun deleteModel(
        modelName: String, type: ModelType = ModelType.LITERT, onDeleted: (String) -> Unit = {}
    ): String? {
        val modelFile = File(getModelsDir(type), modelName)
        if (modelFile.exists()) {
            modelFile.delete()
            if (type == ModelType.LITERT) {
                deleteGpuCache(modelName, type)
                val cacheDir = gpuCacheDir(context)
                if (cacheDir.exists()) {
                    val modelsDir = getModelsDir(ModelType.LITERT)
                    val installedTokens = if (modelsDir.exists()) {
                        modelsDir.listFiles { f -> ModelType.LITERT.matches(f.name) }
                            ?.map { gpuCacheToken(it.name) }.orEmpty().toSet()
                    } else emptySet()
                    var swept = 0
                    cacheDir.listFiles()?.forEach { file ->
                        if (installedTokens.none { token -> file.name.startsWith(token) }) {
                            file.delete(); swept++
                        }
                    }
                    if (swept > 0) Log.d("ModelManager", "Swept $swept abandoned GPU cache file(s)")
                }
            }
            onDeleted(modelName)
        }
        if (modelName != getActiveModelName(type)) return null
        val next = nextInstalledModel(type, modelName) ?: anyInstalledModel(modelName)
        if (next != null) setActiveModel(next)
        else clearActiveModel(type)
        return next
    }

    fun getModelInfo(modelName: String?): String? {
        if (modelName == null) return null
        val match = longestModelInfoKey(MODEL_INFO_RES_IDS.keys, modelName) ?: return null
        val resId = MODEL_INFO_RES_IDS.getValue(match)
        val info = context.getString(resId)
        return when {
            modelName.contains(
                "fbcnn", ignoreCase = true
            ) -> info + "\n\n" + context.getString(R.string.model_info_fbcnn_suffix)

            modelName.contains(
                "scunet", ignoreCase = true
            ) -> info + "\n\n" + context.getString(R.string.model_info_scunet_suffix)

            else -> info
        }
    }

    fun initializeStarterModel(): List<String> {
        return try {
            if (appPreferences.loadStarterModelExtracted()) {
                Log.d("ModelManager", "initializeStarterModel: already extracted, skipping")
                return emptyList()
            }
            val modelsDir = getModelsDir(ModelType.LITERT)
            Log.d(
                "ModelManager",
                "initializeStarterModel: modelsDir=$modelsDir, exists=${modelsDir.exists()}"
            )
            val hasModels =
                modelsDir.exists() && modelsDir.listFiles { _, name -> ModelType.LITERT.matches(name) }
                    ?.isNotEmpty() == true
            if (hasModels) {
                Log.d(
                    "ModelManager",
                    "initializeStarterModel: LiteRT models already exist on disk, marking extracted"
                )
                appPreferences.saveStarterModelExtracted(true)
                return emptyList()
            }
            Log.d(
                "ModelManager", "initializeStarterModel: no LiteRT models found, extracting starter"
            )
            val result = extractStarterModel()
            Log.d("ModelManager", "initializeStarterModel: extractStarterModel returned $result")
            result
        } catch (e: Exception) {
            Log.e("ModelManager", "Error initializing starter model: ${e.message}", e)
            emptyList()
        }
    }

    fun extractStarterModel(onError: (String) -> Unit = {}): List<String> {
        return try {
            val modelsDir = getModelsDir(ModelType.LITERT)
            Log.d("ModelManager", "extractStarterModel: targetDir=$modelsDir")
            val extracted = copyStarterModelsFromAssets(modelsDir)
            Log.d("ModelManager", "extractStarterModel: copied ${extracted.size} file(s)")
            if (extracted.isEmpty()) {
                return emptyList()
            }
            appPreferences.saveStarterModelExtracted(true)
            extracted
        } catch (e: Exception) {
            Log.e("ModelManager", "Error extracting starter models: ${e.message}", e)
            onError(e.message ?: "unknown error")
            emptyList()
        }
    }

    private fun copyStarterModelsFromAssets(targetDir: File): List<String> {
        return try {
            if (!targetDir.exists()) targetDir.mkdirs()
            val assetFiles = context.assets.list(STARTER_MODELS_ASSET_DIR) ?: emptyArray()
            Log.d(
                "ModelManager",
                "copyStarterModelsFromAssets: assetFiles=${assetFiles.size}, names=${assetFiles.contentToString()}"
            )
            if (assetFiles.isEmpty()) {
                Log.w(
                    "ModelManager",
                    "No starter model files found in assets/$STARTER_MODELS_ASSET_DIR"
                )
                return emptyList()
            }
            for (filename in assetFiles) {
                val outFile = File(targetDir, filename)
                context.assets.open("$STARTER_MODELS_ASSET_DIR/$filename").use { input ->
                    FileOutputStream(outFile).use { output -> input.copyTo(output) }
                }
                Log.d("ModelManager", "Copied starter model: $filename")
            }
            Log.d("ModelManager", "Successfully copied ${assetFiles.size} starter model(s)")
            assetFiles.toList()
        } catch (e: Exception) {
            Log.e("ModelManager", "Error copying starter models from assets: ${e.message}", e)
            emptyList()
        }
    }
}
