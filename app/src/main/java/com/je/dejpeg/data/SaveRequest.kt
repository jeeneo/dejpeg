/*
 * SPDX-FileCopyrightText: 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.data

data class SaveRequest(
    val name: String?,
    val disablePrompt: Boolean = false,
    val options: ExportOptions = ExportOptions(),
)
