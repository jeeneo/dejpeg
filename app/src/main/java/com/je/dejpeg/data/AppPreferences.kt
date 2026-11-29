/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.data

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.edit
import com.je.dejpeg.App
import com.je.dejpeg.utils.ModelType

class AppState(prefs: AppPreferences) {
    val appTheme: MutableState<AppTheme> = mutableStateOf(prefs.loadAppTheme())
}

data class BrisqueSettings(
    val coarseStep: Int = AppPreferences.DEFAULT_BRISQUE_COARSE_STEP,
    val fineStep: Int = AppPreferences.DEFAULT_BRISQUE_FINE_STEP,
    val fineRange: Int = AppPreferences.DEFAULT_BRISQUE_FINE_RANGE,
    val minWidthRatio: Float = AppPreferences.DEFAULT_BRISQUE_MIN_WIDTH_RATIO,
    val brisqueWeight: Float = AppPreferences.DEFAULT_BRISQUE_WEIGHT,
    val sharpnessWeight: Float = AppPreferences.DEFAULT_BRISQUE_SHARPNESS_WEIGHT
)

class AppPreferences {
    companion object {
        const val PREFS_NAME = "app_prefs"
        const val KEY_SHOW_SAVE_DIALOG = "show_save_confirmation"
        const val KEY_DEFAULT_IMAGE_SOURCE = "default_image_picker"
        const val KEY_HAPTIC_FEEDBACK_ENABLED = "haptics_enabled"
        const val KEY_SWAP_SWIPE_ACTIONS = "swap_swipe_actions"
        const val KEY_PARALLEL_CHUNKS = "parallel_chunks"

        const val KEY_CHUNK_SIZE = "chunk_size"
        const val KEY_OVERLAP_SIZE = "overlap_size"
        const val KEY_ONNX_DEVICE_THREADS = "onnx_device_threads"

        const val KEY_USE_GPU = "use_gpu"
        const val KEY_FBCNN_STRENGTH = "fbcnn_strength"
        const val KEY_ACTIVE_MODEL = "active_model"
        const val KEY_ACTIVE_MODEL_TYPE = "active_model_type"
        const val KEY_STARTER_MODEL_EXTRACTED = "starter_models_extracted"
        const val KEY_BRISQUE_COARSE_STEP = "brisque_coarse_step"
        const val KEY_BRISQUE_FINE_STEP = "brisque_fine_step"
        const val KEY_BRISQUE_FINE_RANGE = "brisque_fine_range"
        const val KEY_BRISQUE_MIN_WIDTH_RATIO = "brisque_min_width_ratio"
        const val KEY_BRISQUE_WEIGHT = "brisque_weight"
        const val KEY_BRISQUE_SHARPNESS_WEIGHT = "brisque_sharpness_weight"
        const val KEY_OIDN_HDR = "oidn_hdr"
        const val KEY_OIDN_SRGB = "oidn_srgb"
        const val KEY_OIDN_QUALITY = "oidn_quality"
        const val KEY_OIDN_NUM_THREADS = "oidn_num_threads"
        const val KEY_OIDN_INPUT_SCALE = "oidn_input_scale"
        const val KEY_APP_THEME = "app_theme"
        const val KEY_GLASS_SLIDER = "before_after_screen_glass_slider"
        const val DEFAULT_OVERLAP_SIZE = 16
        const val DEFAULT_PARALLEL_CHUNKS = 1

        const val DEFAULT_CHUNK_SIZE = 512
        const val DEFAULT_ONNX_DEVICE_THREADS = 0

        const val DEFAULT_FBCNN_STRENGTH = 50f
        const val DEFAULT_OIDN_QUALITY = 0
        const val DEFAULT_OIDN_NUM_THREADS = 0
        const val DEFAULT_OIDN_INPUT_SCALE = 0f
        const val DEFAULT_BRISQUE_COARSE_STEP = 20
        const val DEFAULT_BRISQUE_FINE_STEP = 5
        const val DEFAULT_BRISQUE_FINE_RANGE = 30
        const val DEFAULT_BRISQUE_MIN_WIDTH_RATIO = 0.5f
        const val DEFAULT_BRISQUE_WEIGHT = 0.7f
        const val DEFAULT_BRISQUE_SHARPNESS_WEIGHT = 0.3f
    }

    internal fun prefs() = App.ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadShowSaveDialog(): Boolean = prefs().getBoolean(KEY_SHOW_SAVE_DIALOG, true)
    fun saveShowSaveDialog(show: Boolean) = prefs().edit { putBoolean(KEY_SHOW_SAVE_DIALOG, show) }

    fun loadDefaultImageSource(): String? = prefs().getString(KEY_DEFAULT_IMAGE_SOURCE, null)
    fun saveDefaultImageSource(source: String) = prefs().edit {
        putString(KEY_DEFAULT_IMAGE_SOURCE, source)
    }

    fun loadHapticFeedbackEnabled(): Boolean = prefs().getBoolean(KEY_HAPTIC_FEEDBACK_ENABLED, true)
    fun saveHapticToggle(enabled: Boolean) =
        prefs().edit { putBoolean(KEY_HAPTIC_FEEDBACK_ENABLED, enabled) }

    fun loadSwapSwipeActions(): Boolean = prefs().getBoolean(KEY_SWAP_SWIPE_ACTIONS, false)
    fun saveSwapSwipeActions(swap: Boolean) =
        prefs().edit { putBoolean(KEY_SWAP_SWIPE_ACTIONS, swap) }

    fun loadParallelChunks(): Int = prefs().getInt(KEY_PARALLEL_CHUNKS, DEFAULT_PARALLEL_CHUNKS)
    fun saveParallelChunks(count: Int) = prefs().edit { putInt(KEY_PARALLEL_CHUNKS, count) }

    fun loadChunkSize(): Int = prefs().getInt(KEY_CHUNK_SIZE, DEFAULT_CHUNK_SIZE)
    fun saveChunkSize(size: Int) = prefs().edit { putInt(KEY_CHUNK_SIZE, size) }

    fun loadOverlapSize(): Int = prefs().getInt(KEY_OVERLAP_SIZE, DEFAULT_OVERLAP_SIZE)
    fun saveOverlapSize(size: Int) = prefs().edit { putInt(KEY_OVERLAP_SIZE, size) }

    fun loadOnnxDeviceThreads(): Int =
        prefs().getInt(KEY_ONNX_DEVICE_THREADS, DEFAULT_ONNX_DEVICE_THREADS)

    fun saveOnnxDeviceThreads(numThreads: Int) =
        prefs().edit { putInt(KEY_ONNX_DEVICE_THREADS, numThreads) }

    fun loadUseGpu(): Boolean = prefs().getBoolean(KEY_USE_GPU, true)
    fun saveUseGpu(useGpu: Boolean) = prefs().edit { putBoolean(KEY_USE_GPU, useGpu) }

    fun loadFbcnnStrength(): Float = prefs().getFloat(KEY_FBCNN_STRENGTH, DEFAULT_FBCNN_STRENGTH)
    fun saveFbcnnStrength(strength: Float) = prefs().edit { putFloat(KEY_FBCNN_STRENGTH, strength) }

    fun loadActiveModel(): ActiveModelSelection? {
        val storedType = prefs().getString(KEY_ACTIVE_MODEL_TYPE, null)
        val type = ModelType.entries.firstOrNull { it.enabled && it.name == storedType }
        return resolveActiveModel(type, prefs().getString(KEY_ACTIVE_MODEL, null))
    }

    fun saveActiveModel(type: ModelType, modelName: String) = prefs().edit {
        putString(KEY_ACTIVE_MODEL_TYPE, type.name)
        putString(KEY_ACTIVE_MODEL, modelName)
    }

    fun clearActiveModel() = prefs().edit {
        remove(KEY_ACTIVE_MODEL_TYPE)
        remove(KEY_ACTIVE_MODEL)
    }

    fun loadStarterModelExtracted(): Boolean =
        prefs().getBoolean(KEY_STARTER_MODEL_EXTRACTED, false)

    fun saveStarterModelExtracted(extracted: Boolean) =
        prefs().edit { putBoolean(KEY_STARTER_MODEL_EXTRACTED, extracted) }

    fun loadBrisqueSettings(): BrisqueSettings {
        return BrisqueSettings(
            coarseStep = prefs().getInt(KEY_BRISQUE_COARSE_STEP, DEFAULT_BRISQUE_COARSE_STEP),
            fineStep = prefs().getInt(KEY_BRISQUE_FINE_STEP, DEFAULT_BRISQUE_FINE_STEP),
            fineRange = prefs().getInt(KEY_BRISQUE_FINE_RANGE, DEFAULT_BRISQUE_FINE_RANGE),
            minWidthRatio = prefs().getFloat(
                KEY_BRISQUE_MIN_WIDTH_RATIO, DEFAULT_BRISQUE_MIN_WIDTH_RATIO
            ),
            brisqueWeight = prefs().getFloat(KEY_BRISQUE_WEIGHT, DEFAULT_BRISQUE_WEIGHT),
            sharpnessWeight = prefs().getFloat(
                KEY_BRISQUE_SHARPNESS_WEIGHT, DEFAULT_BRISQUE_SHARPNESS_WEIGHT
            )
        )
    }

    fun saveBrisqueSettings(settings: BrisqueSettings) = prefs().edit {
        putInt(KEY_BRISQUE_COARSE_STEP, settings.coarseStep)
        putInt(KEY_BRISQUE_FINE_STEP, settings.fineStep)
        putInt(KEY_BRISQUE_FINE_RANGE, settings.fineRange)
        putFloat(KEY_BRISQUE_MIN_WIDTH_RATIO, settings.minWidthRatio)
        putFloat(KEY_BRISQUE_WEIGHT, settings.brisqueWeight)
        putFloat(KEY_BRISQUE_SHARPNESS_WEIGHT, settings.sharpnessWeight)
    }

    fun loadOidnHdr(): Boolean = prefs().getBoolean(KEY_OIDN_HDR, false)
    fun saveOidnHdr(hdr: Boolean) = prefs().edit { putBoolean(KEY_OIDN_HDR, hdr) }
    fun loadOidnSrgb(): Boolean = prefs().getBoolean(KEY_OIDN_SRGB, false)
    fun saveOidnSrgb(srgb: Boolean) = prefs().edit { putBoolean(KEY_OIDN_SRGB, srgb) }
    fun loadOidnQuality(): Int = prefs().getInt(KEY_OIDN_QUALITY, DEFAULT_OIDN_QUALITY)
    fun saveOidnQuality(quality: Int) = prefs().edit { putInt(KEY_OIDN_QUALITY, quality) }
    fun loadOidnNumThreads(): Int = prefs().getInt(KEY_OIDN_NUM_THREADS, DEFAULT_OIDN_NUM_THREADS)
    fun saveOidnNumThreads(numThreads: Int) =
        prefs().edit { putInt(KEY_OIDN_NUM_THREADS, numThreads) }

    fun loadOidnInputScale(): Float =
        prefs().getFloat(KEY_OIDN_INPUT_SCALE, DEFAULT_OIDN_INPUT_SCALE)

    fun saveOidnInputScale(inputScale: Float) =
        prefs().edit { putFloat(KEY_OIDN_INPUT_SCALE, inputScale) }

    fun loadAppTheme(): AppTheme {
        return when (prefs().getString(KEY_APP_THEME, "dynamic")) {
            "light" -> AppTheme.Light
            "dark" -> AppTheme.Dark
            "oled" -> AppTheme.OLED
            else -> AppTheme.Dynamic
        }
    }

    fun saveAppTheme(theme: AppTheme) = prefs().edit {
        putString(
            KEY_APP_THEME, when (theme) {
                AppTheme.Dynamic -> "dynamic"
                AppTheme.Light -> "light"
                AppTheme.Dark -> "dark"
                AppTheme.OLED -> "oled"
            }
        )
    }

    fun loadGlassSlider(): Boolean = prefs().getBoolean(KEY_GLASS_SLIDER, false)
    fun saveGlassSlider(enabled: Boolean) = prefs().edit { putBoolean(KEY_GLASS_SLIDER, enabled) }
}

data class ActiveModelSelection(val type: ModelType, val modelName: String)

internal fun resolveActiveModel(type: ModelType?, modelName: String?): ActiveModelSelection? =
    if (type != null && modelName != null && type.matches(modelName)) {
        ActiveModelSelection(type, modelName)
    } else {
        null
    }
