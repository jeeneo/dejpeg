/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.data

sealed class SaveState {
    data class Saving(val current: Int, val total: Int) : SaveState()
    data class Error(val message: String) : SaveState()
    object Idle : SaveState()
}
