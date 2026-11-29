/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.utils

import java.util.Locale

private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp")
private val CONTROL_CHARACTERS = Regex("\\p{Cntrl}")
internal const val MAX_FILENAME_LENGTH = 96

internal fun sanitizeFilename(input: String, fallback: String = "image"): String {
    return input.trim().replace(Regex("[/\\\\:*?\"<>|]"), "_").takeIf { it.isNotBlank() }
        ?: fallback
}

internal fun withoutExtension(filename: String?): String =
    sanitizeFilename(filename.orEmpty().substringBeforeLast('.'))

internal fun displayFilename(input: String?): String {
    val sanitized = sanitizeFilename(CONTROL_CHARACTERS.replace(input.orEmpty(), ""))
    if (sanitized.length <= MAX_FILENAME_LENGTH) return sanitized
    val extension = sanitized.substringAfterLast('.', "")
    val stem = sanitized.substringBeforeLast('.').take(MAX_FILENAME_LENGTH)
    return if (extension.isEmpty() || extension.length > 4) stem else "$stem.$extension"
}

internal fun withoutImageExtension(filename: String): String {
    val trimmed = filename.trim()
    val dot = trimmed.lastIndexOf('.')
    if (dot <= 0) return trimmed
    val extension = trimmed.substring(dot + 1).lowercase(Locale.ROOT)
    return if (extension in IMAGE_EXTENSIONS) trimmed.substring(0, dot) else trimmed
}

internal fun modelSuffix(modelName: String?): String =
    modelName?.substringBeforeLast('.')?.trim()?.takeIf { it.isNotBlank() }?.let { "_$it" }
        .orEmpty()
