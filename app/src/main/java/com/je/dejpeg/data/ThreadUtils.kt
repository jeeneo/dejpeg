/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.data

object ThreadUtils {
    fun resolveThreadCount(configuredThreads: Int?): Int {
        val detected = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val configured = configuredThreads ?: 0
        return if (configured <= 0) {
            when {
                detected >= 8 -> 4
                detected >= 6 -> 2
                else -> 1
            }
        } else {
            configured.coerceIn(1, detected)
        }
    }
}
