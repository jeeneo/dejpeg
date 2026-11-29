/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.data

import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.annotation.RequiresApi
import com.je.dejpeg.App

object HapticPatterns {
    var appHapticsEnabled = true
    private val vibrator: Vibrator?
        get() = App.ctx.getSystemService(Vibrator::class.java)
    private val useHaptics get() = appHapticsEnabled
    private const val TAP_DURATION_MS = 20L

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun vibratePredefined(effectId: Int) {
        val vibrator = vibrator ?: return
        val effect = VibrationEffect.createPredefined(effectId)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(
                effect,
                VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_TOUCH).build()
            )
        } else {
            @Suppress("DEPRECATION") vibrator.vibrate(effect)
        }
    }

    private fun vibrateOldSdk() {
        if (!useHaptics) return
        val vibrator = vibrator ?: return
        @Suppress("DEPRECATION") vibrator.vibrate(TAP_DURATION_MS)
    }

    fun tap(force: Boolean = false) {
        if (!useHaptics && !force) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibratePredefined(VibrationEffect.EFFECT_TICK)
        } else {
            vibrateOldSdk()
        }
    }

    fun longPress(force: Boolean = false) {
        if (!useHaptics && !force) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibratePredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
        } else {
            vibrateOldSdk()
        }
    }
}
