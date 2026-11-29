/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.processing.litert

import kotlin.math.ceil

internal data class Tile(val src: Region, val core: Region)

internal fun computeEvenTileBoundaries(totalSize: Int, maxTileSize: Int): List<Pair<Int, Int>> {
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

internal fun planTiles(
    colBounds: List<Pair<Int, Int>>,
    rowBounds: List<Pair<Int, Int>>,
    modelW: Int,
    modelH: Int,
): List<Tile> {
    val width = colBounds.sumOf { it.second }
    val height = rowBounds.sumOf { it.second }
    val windowW = minOf(modelW, width)
    val windowH = minOf(modelH, height)
    val tiles = ArrayList<Tile>(colBounds.size * rowBounds.size)
    for ((tileY, tileH) in rowBounds) {
        if (tileH <= 0) continue
        val srcY = windowStart(tileY, tileH, windowH, height)
        for ((tileX, tileW) in colBounds) {
            if (tileW <= 0) continue
            tiles += Tile(
                src = Region(
                    x = windowStart(tileX, tileW, windowW, width),
                    y = srcY,
                    width = windowW,
                    height = windowH,
                ),
                core = Region(x = tileX, y = tileY, width = tileW, height = tileH),
            )
        }
    }
    return tiles
}

private fun windowStart(coreStart: Int, coreSize: Int, windowSize: Int, totalSize: Int): Int =
    (coreStart + coreSize / 2 - windowSize / 2)
        .coerceIn(0, (totalSize - windowSize).coerceAtLeast(0))
