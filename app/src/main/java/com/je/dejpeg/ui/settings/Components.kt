/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.ui.components.CornerRole
import com.je.dejpeg.ui.components.GroupedListSpacing
import com.je.dejpeg.ui.components.toListItemShapes

private val urlRegex = Regex("""https?://[^\s<>"]+""")

@Composable
fun makeAsLink(text: String): AnnotatedString {
    val linkStyles = TextLinkStyles(
        style = SpanStyle(
            color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline
        )
    )
    return remember(text, linkStyles) {
        buildAnnotatedString {
            var last = 0
            for (match in urlRegex.findAll(text)) {
                val url = match.value.trimEnd('.', ',', ';', ':', '!', '?', ')')
                val start = match.range.first
                val end = start + url.length
                append(text.substring(last, start))
                withLink(LinkAnnotation.Url(url, linkStyles)) {
                    append(url)
                }
                last = end
            }
            append(text.substring(last))
        }
    }
}

@Composable
fun <T> SegmentedOptionGrid(
    options: List<Pair<T, String>>,
    selected: T,
    colors: ListItemColors,
    columns: Int = 2,
    onSelect: (T) -> Unit,
) {
    val rows = options.chunked(columns)
    rows.forEachIndexed { rowIndex, rowOptions ->
        val isTopRow = rowIndex == 0
        val isBottomRow = rowIndex == rows.lastIndex
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(GroupedListSpacing)
        ) {
            rowOptions.forEachIndexed { colIndex, (value, label) ->
                val isFirstCol = colIndex == 0
                val isLastCol = colIndex == rowOptions.lastIndex
                SegmentedListItem(
                    colors = colors,
                    modifier = Modifier.weight(1f),
                    shapes = CornerRole(
                        topStart = isTopRow && isFirstCol,
                        topEnd = isTopRow && isLastCol,
                        bottomStart = isBottomRow && isFirstCol,
                        bottomEnd = isBottomRow && isLastCol
                    ).toListItemShapes(),
                    selected = selected == value,
                    onClick = { HapticPatterns.tap(); onSelect(value) }) {
                    Text(label, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(modifier = Modifier.height(GroupedListSpacing))
    }
}
