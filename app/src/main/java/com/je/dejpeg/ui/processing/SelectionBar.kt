/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.processing

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.je.dejpeg.R
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.ui.components.ScreenHorizontalPadding

@SuppressLint("MissingHapticFeedback")
@Composable
fun SelectionBar(
    selectedImageIds: List<String>,
    actions: ProcessingActions,
) {
    val colors = MaterialTheme.colorScheme
    AnimatedVisibility(
        visible = selectedImageIds.isNotEmpty(),
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(colors.background)
                .padding(
                    start = ScreenHorizontalPadding,
                    end = ScreenHorizontalPadding,
                    top = 4.dp,
                    bottom = 4.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = {
                HapticPatterns.tap()
                actions.onClearSelection()
            }) {
                Icon(Icons.Rounded.Close, stringResource(R.string.cancel))
            }
            SelectionTitle(selectedImageIds.size.toString(), Modifier.weight(1f))
            IconButton(onClick = {
                HapticPatterns.tap()
                actions.onRequestSave(selectedImageIds, false)
            }) { Icon(Icons.Rounded.Save, stringResource(R.string.save)) }
            IconButton(onClick = {
                HapticPatterns.tap()
                actions.onRequestRemoval(selectedImageIds)
            }) {
                Icon(
                    Icons.Rounded.Delete, stringResource(R.string.remove),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
            FilledIconButton(
                onClick = {
                    HapticPatterns.tap()
                    actions.onProcess(null)
                },
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ),
            ) { Icon(Icons.Rounded.PlayArrow, stringResource(R.string.process)) }
        }
    }
}

@Composable
private fun SelectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier.padding(end = 8.dp),
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
    )
}
