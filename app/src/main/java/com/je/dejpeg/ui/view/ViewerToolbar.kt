/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.ui.view

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SaveAs
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.je.dejpeg.R
import com.je.dejpeg.data.ExportFormat
import com.je.dejpeg.data.ExportOptions
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.ui.components.ExpandableHorizontalFloatingToolbar
import com.je.dejpeg.ui.components.GroupedListSpacing
import com.je.dejpeg.ui.components.MorphButton
import com.je.dejpeg.ui.components.SaveImageDialog
import com.je.dejpeg.ui.components.ScreenHorizontalPadding
import com.je.dejpeg.ui.components.segmentedListShapes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ViewerToolbar(
    modifier: Modifier = Modifier,
    fileName: String,
    onFileNameChange: (String) -> Unit,
    format: ExportFormat,
    onFormatChange: (ExportFormat) -> Unit,
    quality: Int,
    onQualityChange: (Int) -> Unit,
    onRequestSave: () -> Unit,
    onSaveAs: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    glassSlider: Boolean = false,
    onGlassSliderChange: (Boolean) -> Unit = {},
) {
    var barExpanded by remember { mutableStateOf(false) }
    var formatMenuExpanded by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val chevronRotation by animateFloatAsState(
        targetValue = if (barExpanded) -180f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "menu_chevron",
    )
    val formatChevronRotation by animateFloatAsState(
        targetValue = if (formatMenuExpanded) 180f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "format_chevron",
    )
    val collapse: () -> Unit = {
        barExpanded = false
        formatMenuExpanded = false
    }
    val fastFloat = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val backProgress = remember { Animatable(0f) }
    PredictiveBackHandler(enabled = barExpanded) { progress ->
        try {
            progress.collect { event -> backProgress.snapTo(event.progress) }
            collapse()
            scope.launch { backProgress.animateTo(0f, fastFloat) }
        } catch (e: CancellationException) {
            scope.launch { backProgress.animateTo(0f, fastFloat) }
            throw e
        }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .zIndex(1f),
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (barExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { HapticPatterns.tap(); collapse() },
            )
        }
        ExpandableHorizontalFloatingToolbar(
            modifier = Modifier.padding(horizontal = ScreenHorizontalPadding),
            backProgress = { backProgress.value },
            expanded = barExpanded,
            colors = FloatingToolbarDefaults.standardFloatingToolbarColors(),
            content = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(4.dp))
                    MorphButton(
                        onClick = {
                            HapticPatterns.tap()
                            showSaveDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.edit_line),
                            contentDescription = stringResource(R.string.rename_file)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("Rename")
                    }
                    IconButton(onClick = { HapticPatterns.tap(); onShare() }) {
                        Icon(
                            Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.share_image_desc)
                        )
                    }
                    if (barExpanded) Spacer(Modifier.weight(1f))
                    IconButton(onClick = {
                        HapticPatterns.tap()
                        if (barExpanded) collapse() else barExpanded = true
                    }) {
                        Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.more_options),
                            modifier = Modifier.rotate(chevronRotation),
                        )
                    }
                }
            },
            expandedContent = {
                val hasQuality = if (format.supportsQuality) 2 else 1
                val entries = ExportFormat.entries.size + hasQuality
                if (formatMenuExpanded) {
                    if (format.supportsQuality) {
                        Spacer(Modifier.height(8.dp))
                        QualitySlider(
                            quality = quality,
                            onQualityChange = onQualityChange,
                            shapes = segmentedListShapes(1, entries)
                        )
                        Spacer(Modifier.height(GroupedListSpacing))
                    }
                    ExportFormat.entries.forEachIndexed { index, option ->
                        MenuItem(
                            active = option == format,
                            painter = formatIcon(option),
                            rotate = formatIconRotation(option),
                            label = option.label,
                            shapes = segmentedListShapes(
                                index + hasQuality, entries
                            ),
                            trailingIcon = if (option == format) Icons.Rounded.Check else null,
                        ) {
                            HapticPatterns.tap()
                            onFormatChange(option)
                        }
                        if (index < ExportFormat.entries.lastIndex) {
                            Spacer(Modifier.height(GroupedListSpacing))
                        }
                    }
                }
                Spacer(Modifier.height(GroupedListSpacing))
                val menuCount = if (formatMenuExpanded) 2 else 1
                MenuItem(
                    painter = formatIcon(format),
                    rotate = formatIconRotation(format),
                    label = format.label,
                    shapes = segmentedListShapes(menuCount, menuCount),
                    trailingIcon = Icons.Rounded.KeyboardArrowDown,
                    trailingRotation = formatChevronRotation,
                ) {
                    HapticPatterns.tap()
                    formatMenuExpanded = !formatMenuExpanded
                }
                Spacer(Modifier.height(ListSectionSpacing))
                val itemCount = 3
                MenuItem(
                    painter = rememberVectorPainter(Icons.Rounded.SaveAs),
                    label = stringResource(R.string.save_as),
                    shapes = segmentedListShapes(1, itemCount)
                ) {
                    HapticPatterns.tap()
                    collapse()
                    onSaveAs()
                }
                Spacer(Modifier.height(GroupedListSpacing))
                MenuItem(
                    painter = rememberVectorPainter(Icons.Rounded.ContentCopy),
                    label = stringResource(R.string.copy_to_clipboard),
                    shapes = segmentedListShapes(2, itemCount)
                ) {
                    HapticPatterns.tap()
                    collapse()
                    onCopy()
                }
                Spacer(Modifier.height(GroupedListSpacing))
                MenuItem(
                    painter = rememberVectorPainter(Icons.Rounded.Opacity),
                    label = stringResource(R.string.glass_slider),
                    shapes = segmentedListShapes(3, itemCount),
                    trailingIcon = if (glassSlider) Icons.Rounded.Check else null,
                ) {
                    HapticPatterns.tap()
                    onGlassSliderChange(!glassSlider)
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
                                    onRequestSave()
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
            },
        )

        if (showSaveDialog) {
            SaveImageDialog(
                defaultFilename = fileName,
                initialFormat = format,
                initialQuality = quality,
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

private val ListSectionSpacing = 8.dp

@Composable
private fun formatIcon(format: ExportFormat): Painter = when (format) {
    ExportFormat.JPEG -> painterResource(R.drawable.jpeg_block)
    ExportFormat.PNG -> rememberVectorPainter(Icons.Rounded.Gradient)
    ExportFormat.WEBP -> rememberVectorPainter(Icons.Rounded.Language)
}

private fun formatIconRotation(format: ExportFormat): Float =
    if (format == ExportFormat.PNG) 90f else 0f

@Composable
private fun MenuItem(
    modifier: Modifier = Modifier,
    painter: Painter,
    label: String,
    active: Boolean? = null,
    shapes: ListItemShapes,
    rotate: Float = 0f,
    trailingIcon: ImageVector? = null,
    trailingRotation: Float = 0f,
    onClick: () -> Unit,
) {
    SegmentedListItem(
        selected = active == true,
        modifier = modifier,
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        shapes = shapes,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ListSectionSpacing),
        ) {
            Icon(painter, contentDescription = null, modifier = Modifier.rotate(rotate))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.weight(1f))
            if (trailingIcon != null) {
                Icon(
                    trailingIcon,
                    contentDescription = null,
                    modifier = Modifier.rotate(trailingRotation),
                )
            }
        }
    }
}

@Composable
private fun QualitySlider(
    quality: Int,
    onQualityChange: (Int) -> Unit,
    shapes: ListItemShapes,
) {
    val state = rememberSliderState(
        value = quality.toFloat(),
        steps = ExportOptions.QUALITY_STEPS,
        trackRange = ExportOptions.MIN_QUALITY.toFloat()..ExportOptions.MAX_QUALITY.toFloat(),
    )
    LaunchedEffect(quality) {
        state.value = quality.toFloat()
    }
    SegmentedListItem(
        modifier = Modifier.fillMaxWidth(),
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        shapes = shapes,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.quality),
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = quality.toString(),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(Modifier.height(2.dp))
            Slider(
                state = state,
                onValueChange = {
                    HapticPatterns.tap()
                    onQualityChange(it.roundToInt())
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
        var format by remember { mutableStateOf(ExportFormat.WEBP) }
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
                onRequestSave = {},
                onSaveAs = {},
                onCopy = {},
                onShare = {},
                glassSlider = false,
                onGlassSliderChange = {},
            )
        }
    }
}
