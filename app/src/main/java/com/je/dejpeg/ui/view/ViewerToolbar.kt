/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class) @file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.ui.view

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SaveAs
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.je.dejpeg.R
import com.je.dejpeg.data.ExportFormat
import com.je.dejpeg.data.ExportOptions
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.ui.components.FormatSelector
import com.je.dejpeg.ui.components.SaveImageDialog

@Composable
fun ViewerToolbar(
    modifier: Modifier = Modifier,
    fileName: String,
    onFileNameChange: (String) -> Unit,
    format: ExportFormat,
    onFormatChange: (ExportFormat) -> Unit,
    quality: Int,
    onQualityChange: (Int) -> Unit,
    onSave: () -> Unit,
    onSaveAs: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    glassSlider: Boolean = false,
    onGlassSliderChange: (Boolean) -> Unit = {},
) {
    var showOverflow by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var startWithQuality by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .navigationBarsPadding()
            .zIndex(1f)
    ) {
        HorizontalFloatingToolbar(
            expanded = true,
            colors = FloatingToolbarDefaults.standardFloatingToolbarColors(),
            content = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            HapticPatterns.tap()
                            startWithQuality = false
                            showSaveDialog = true
                        }) {
                            Icon(
                                painter = painterResource(R.drawable.rename_icon),
                                contentDescription = stringResource(R.string.rename_file)
                            )
                        }
                        FormatSelector(
                            format = format,
                            onFormatChange = onFormatChange,
                            contentColor = LocalContentColor.current,
                        )

                        IconButton(onClick = { HapticPatterns.tap(); onShare() }) {
                            Icon(
                                Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.share_image_desc)
                            )
                        }

                        Box {
                            IconButton(onClick = { HapticPatterns.tap(); showOverflow = true }) {
                                Icon(
                                    Icons.Rounded.MoreVert,
                                    contentDescription = stringResource(R.string.more_options)
                                )
                            }
                            DropdownMenu(
                                expanded = showOverflow,
                                onDismissRequest = { showOverflow = false },
                            ) {

                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.rename_file)) },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(R.drawable.rename_icon),
                                            contentDescription = stringResource(R.string.rename_file)
                                        )
                                    },
                                    onClick = {
                                        HapticPatterns.tap()
                                        startWithQuality = false
                                        showSaveDialog = true
                                    })

                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.save_as)) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.SaveAs, contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        HapticPatterns.tap()
                                        showOverflow = false
                                        onSaveAs()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.copy_to_clipboard)) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                                    },
                                    onClick = {
                                        HapticPatterns.tap()
                                        showOverflow = false
                                        onCopy()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.glass_slider)) },
                                    trailingIcon = if (glassSlider) {
                                        {
                                            Icon(
                                                Icons.Rounded.Check, contentDescription = null
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        HapticPatterns.tap()
                                        onGlassSliderChange(!glassSlider)
                                    },
                                )
                                if (format.supportsQuality) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.quality)) },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Tune, contentDescription = null)
                                        },
                                        onClick = {
                                            HapticPatterns.tap()
                                            showOverflow = false
                                            startWithQuality = true
                                            showSaveDialog = true
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                val interactionSource = remember { MutableInteractionSource() }
                val colors =
                    FloatingToolbarDefaults.standardFloatingToolbarColors(fabContainerColor = MaterialTheme.colorScheme.surfaceContainer)
                val shape = FloatingActionButtonDefaults.shape
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = shape,
                    color = colors.fabContainerColor,
                    contentColor = colors.fabContentColor,
                    tonalElevation = 3.dp,
                    shadowElevation = 3.dp,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(shape)
                            .combinedClickable(
                                interactionSource = interactionSource,
                                indication = LocalIndication.current,
                                role = Role.Button,
                                onClickLabel = stringResource(R.string.save_image),
                                onLongClickLabel = stringResource(R.string.save_as),
                                onLongClick = {
                                    HapticPatterns.longPress()
                                    onSaveAs()
                                },
                                onClick = {
                                    HapticPatterns.tap()
                                    onSave()
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Save,
                            contentDescription = stringResource(R.string.save_image)
                        )
                    }
                }
            })

        if (showSaveDialog) {
            SaveImageDialog(
                defaultFilename = fileName,
                initialFormat = format,
                initialQuality = quality,
                initialShowQuality = startWithQuality,
                batchOptions = false,
                confirmLabel = stringResource(R.string.apply),
                onDismissRequest = { showSaveDialog = false },
                onSave = { request ->
                    onFileNameChange(request.name.orEmpty().trim())
                    onFormatChange(request.options.format)
                    onQualityChange(request.options.quality)
                    showSaveDialog = false
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ViewerToolbarPreview() {
    MaterialTheme {
        var name by remember { mutableStateOf("photo") }
        var format by remember { mutableStateOf(ExportFormat.PNG) }
        var quality by remember { mutableIntStateOf(ExportOptions.DEFAULT_QUALITY) }
        Box(Modifier.fillMaxSize()) {
            Text("$name.${format.extension}", modifier = Modifier.align(Alignment.Center))
            ViewerToolbar(
                modifier = Modifier.align(Alignment.BottomCenter),
                fileName = name,
                onFileNameChange = { name = it },
                format = format,
                onFormatChange = { format = it },
                quality = quality,
                onQualityChange = { quality = it },
                onSave = {},
                onSaveAs = {},
                onCopy = {},
                onShare = {},
                glassSlider = true,
                onGlassSliderChange = {},
            )
        }
    }
}
