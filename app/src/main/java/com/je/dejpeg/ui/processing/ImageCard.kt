/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.ui.processing

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.je.dejpeg.data.icons.close
import com.je.dejpeg.data.icons.stop
import com.je.dejpeg.R
import com.je.dejpeg.data.CardState
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.data.ImageItem
import com.je.dejpeg.data.ImageStatus
import com.je.dejpeg.data.icons.add_photo_alternate
import com.je.dejpeg.data.icons.compare
import com.je.dejpeg.data.icons.delete_forever
import com.je.dejpeg.data.icons.keyboard_arrow_down
import com.je.dejpeg.data.icons.play_arrow
import com.je.dejpeg.data.icons.refresh
import com.je.dejpeg.data.icons.save
import com.je.dejpeg.ui.components.CardWrapper
import com.je.dejpeg.ui.components.CornerRole
import com.je.dejpeg.ui.components.GroupedListSpacing
import com.je.dejpeg.ui.components.SwipeConfig
import com.je.dejpeg.ui.components.SwipeSide
import com.je.dejpeg.ui.components.toListItemShapes
import com.je.dejpeg.ui.view.viewerMode

@Composable
fun ImageCard(
    modifier: Modifier = Modifier,
    image: ImageItem,
    isSelected: Boolean,
    selectedIds: List<String>,
    isCompareReady: Boolean,
    cornerRole: CornerRole,
    swapSwipeActions: Boolean,
    actions: ImageCardActions,
) {
    val selectedCount = selectedIds.size
    val hasSelection = (selectedCount >= 1)
    val isProcessing = image.isProcessing
    val cardState = image.cardState
    val buttonSelection = selectedIds
        .takeIf { isSelected && !isProcessing }
        .orEmpty()
    val positiveAction: (List<String>) -> (() -> Unit)? = { target ->
        HapticPatterns.tap()
        if (target.isEmpty()) {
            if (image.hasOutput) {
                actions.onRequestSave(listOf(image.id), false)
            } else {
                actions.onProcess(image.id)
            }
        } else {
            if (image.hasOutput) {
                actions.onRequestSave(target, false)
            } else {
                actions.onProcessIds(target)
            }
        }
        null
    }

    val negativeAction: (List<String>) -> (() -> Unit)? = { target ->
        HapticPatterns.tap()
        when {
            target.isEmpty() && isProcessing && actions.isCurrent(image.id) -> {
                actions.onCancelProcessing(image.id)
                null
            }

            target.isEmpty() && isProcessing -> {
                actions.onCancelQueued(image.id)
                null
            }

            target.isEmpty() && !image.hasOutput -> {
                { actions.onRequestRemoval(listOf(image.id)) }
            }

            else -> {
                actions.onRequestRemoval(target.ifEmpty { listOf(image.id) })
                null
            }
        }
    }

    val config = SwipeConfig(
        right = SwipeSide(
            action = { positiveAction(emptyList()) },
            imageVector = if (image.hasOutput) save else play_arrow,
            iconTint = MaterialTheme.colorScheme.tertiary,
        ),
        left = SwipeSide(
            action = { negativeAction(emptyList()) },
            imageVector = if (isProcessing) close else delete_forever,
            iconTint = MaterialTheme.colorScheme.error,
        ),
        swap = swapSwipeActions,
    )

    val selectedScale by animateFloatAsState(
        targetValue = if (isSelected) 0.98f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "selected_scale",
    )

    CardWrapper(
        modifier = modifier.graphicsLayer {
            scaleX = selectedScale
            scaleY = selectedScale
        },
        config = config,
    ) {
        SegmentedListItem(
            selected = isSelected,
            colors = ListItemDefaults.segmentedColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                selectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
            ),
            shapes = cornerRole.toListItemShapes(),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier,
            onClick = {
                HapticPatterns.tap()
                when {
                    isProcessing -> Unit
                    hasSelection -> actions.onToggleSelection(image.id)
                    else -> actions.onOpenImage(image.viewerMode())
                }
            },
            onLongClick = {
                if (!isProcessing) {
                    actions.onToggleSelection(image.id)
                }
            },
            content = {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp, top = 8.dp, bottom = 8.dp)
                ) {
                    val imagePreview = remember(image.thumbnailBitmap) {
                        image.thumbnailBitmap.asImageBitmap()
                    }
                    Box(
                        Modifier.padding(start = 8.dp, end = 8.dp),
                    ) {
                        Surface(
                            Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(if (isSelected) 24.dp else 12.dp)),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Image(
                                imagePreview,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .height(84.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                image.filename,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .alignByBaseline()
                                    .basicMarquee(
                                        initialDelayMillis = 2600,
                                        repeatDelayMillis = 2300,
                                        velocity = 50.dp,
                                    )
                            )
                            Text(
                                image.size,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.alignByBaseline()
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        ImageCardStatusChip(cardState, image.status, image.hasBeenViewed)
                        Spacer(Modifier.weight(1f))
                        ImageCardSplitButton(
                            image = image,
                            cardState = cardState,
                            onProcess = actions.onProcess,
                            onProcessIds = actions.onProcessIds,
                            onRemove = { negativeAction(buttonSelection) },
                            onBrisque = { actions.onNavigateToBrisque(image.id) },
                            onSave = {
                                actions.onRequestSave(
                                    buttonSelection.ifEmpty { listOf(image.id) }, false
                                )
                            },
                            onImportOutput = { actions.onImportOutput(image.id) },
                            isCompareReady = isCompareReady,
                            selectedIds = buttonSelection,
                            onCompare = actions.onCompareSelection,
                            clearSelection = actions.onClearSelection,
                        )
                    }
                }
            },
        )
    }
}

private const val GapMS = 250L

private class StatusChipSwitchTimer {
    var lastChangeMillis = 0L
    var lastPhase: Any? = null
}

@Composable
private fun ImageCardStatusChip(
    state: CardState,
    status: ImageStatus,
    hasBeenViewed: Boolean,
) {
    val label = when (state) {
        CardState.Complete -> stringResource(
            if (hasBeenViewed) R.string.status_complete_viewed else R.string.status_complete_ui
        )

        CardState.Cancelled -> stringResource(R.string.status_cancelled)
        CardState.Failed -> stringResource(R.string.status_failed)
        is CardState.Processing -> when (status) {
            ImageStatus.Queued -> stringResource(R.string.status_queued)
            ImageStatus.Merging -> stringResource(R.string.merging)
            ImageStatus.Cancelling -> stringResource(R.string.status_canceling)
            is ImageStatus.Running -> if (status.creatingGPU) {
                stringResource(R.string.creating_gpu_cache)
            } else if (status.total > 1) {
                stringResource(
                    R.string.processing_chunk_x_of_y,
                    (status.done + 1).coerceAtMost(status.total),
                    status.total,
                )
            } else {
                stringResource(R.string.processing)
            }

            else -> ""
        }

        else -> stringResource(R.string.status_ready)
    }
    val visible = state !is CardState.Processing || label.isNotEmpty()
    val colors = MaterialTheme.colorScheme
    val (containerColor, contentColor) = when (state) {
        CardState.Failed -> colors.errorContainer to colors.onErrorContainer
        CardState.Cancelled -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.primaryContainer to colors.onPrimaryContainer
    }
    val fastFloat = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fastOffset = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()
    val target = visible to label
    val phase: Any = when {
        state !is CardState.Processing -> state
        status is ImageStatus.Running -> if (status.creatingGPU) "running_gpu" else "running"
        else -> status
    }
    val switchTimer = remember { StatusChipSwitchTimer() }
    val animateSwitch = remember(target, phase) {
        val now = System.currentTimeMillis()
        val gap = now - switchTimer.lastChangeMillis
        val phaseChanged = phase != switchTimer.lastPhase
        switchTimer.lastChangeMillis = now
        switchTimer.lastPhase = phase
        phaseChanged || gap >= GapMS
    }
    AnimatedContent(
        targetState = target,
        transitionSpec = {
            if (animateSwitch) {
                fadeIn(fastFloat) + slideInVertically(fastOffset) { it / 2 } togetherWith fadeOut(
                    fastFloat
                ) + slideOutVertically(fastOffset) { -it / 2 }
            } else {
                (EnterTransition.None togetherWith ExitTransition.None).using(
                    SizeTransform(clip = false) { _, _ -> snap() })
            }
        },
        label = "status_chip",
    ) { (show, text) ->
        if (show) {
            Surface(
                shape = RoundedCornerShape(32.dp), color = containerColor
            ) {
                Text(
                    text,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(
                        horizontal = 8.dp, vertical = GroupedListSpacing
                    )
                )
            }
        }
    }
}

@Composable
private fun ImageCardSplitButton(
    modifier: Modifier = Modifier,
    image: ImageItem,
    cardState: CardState,
    onProcess: (String?) -> Unit,
    onProcessIds: (List<String>) -> Unit,
    onRemove: () -> (() -> Unit)?,
    onBrisque: () -> Unit,
    onSave: () -> Unit,
    onImportOutput: () -> Unit,
    isCompareReady: Boolean = false,
    onCompare: () -> Unit = {},
    selectedIds: List<String>,
    clearSelection: () -> Unit = {},
) {
    val selectedCount = selectedIds.size
    var menuExpanded by remember { mutableStateOf(false) }
    val fastSpatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fastOffsetSpec = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()
    val containerColor by animateColorAsState(
        targetValue = when (cardState) {
            is CardState.Processing, CardState.Failed -> MaterialTheme.colorScheme.errorContainer
            CardState.Stale -> MaterialTheme.colorScheme.tertiaryContainer
            CardState.Complete -> MaterialTheme.colorScheme.primaryContainer
            CardState.Idle, CardState.Cancelled -> MaterialTheme.colorScheme.secondaryContainer
        },
        label = "container_color",
    )
    val contentColor by animateColorAsState(
        targetValue = when (cardState) {
            is CardState.Processing, CardState.Failed -> MaterialTheme.colorScheme.onErrorContainer
            CardState.Stale -> MaterialTheme.colorScheme.onTertiaryContainer
            CardState.Complete -> MaterialTheme.colorScheme.onPrimaryContainer
            CardState.Idle, CardState.Cancelled -> MaterialTheme.colorScheme.onSecondaryContainer
        },
        label = "content_color",
    )

    val saveLabel = stringResource(R.string.save).let { label ->
        if (selectedCount > 0) "$label ($selectedCount)" else label
    }
    val removeLabel = stringResource(R.string.remove).let { label ->
        if (selectedCount > 0) "$label ($selectedCount)" else label
    }
    val reprocessLabel = stringResource(R.string.reprocess).let { label ->
        if (selectedCount > 0) "$label ($selectedCount)" else label
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.5.dp)
    ) {
        SplitButtonDefaults.LeadingButton(
            onClick = {
                HapticPatterns.tap()
                when (cardState) {
                    is CardState.Processing -> {}
                    CardState.Complete -> onSave()
                    CardState.Idle, CardState.Stale, CardState.Cancelled, CardState.Failed -> {
                        if (selectedCount > 1) onProcessIds(selectedIds)
                        else onProcess(image.id)
                    }
                }
                if (selectedCount >= 1) clearSelection()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
            modifier = Modifier
                .weight(1f)
                .height(36.dp),
        ) {
            AnimatedContent(
                targetState = cardState,
                contentKey = { it::class },
                transitionSpec = {
                    fadeIn(fastSpatialSpec) + slideInVertically(fastOffsetSpec) { it / 2 } togetherWith fadeOut(
                        fastSpatialSpec
                    ) + slideOutVertically(fastOffsetSpec) { -it / 2 }
                },
                label = "leading_button_content",
            ) { state ->
                when (state) {
                    is CardState.Processing -> {
                        val chunkProgress = state.chunkProgress
                        if (chunkProgress != null && chunkProgress >= 0f && chunkProgress < 1f) {
                            val anmProgress by animateFloatAsState(
                                targetValue = chunkProgress.coerceIn(0f, 1f),
                                animationSpec = WavyProgressIndicatorDefaults.ProgressAnimationSpec,
                                label = "chunk_progress"
                            )
                            LinearWavyProgressIndicator(
                                progress = { anmProgress },
                                color = contentColor,
                                trackColor = contentColor.copy(alpha = 0.3f),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            LinearWavyProgressIndicator(
                                color = contentColor,
                                trackColor = contentColor.copy(alpha = 0.3f),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    CardState.Complete, CardState.Idle, CardState.Stale, CardState.Cancelled, CardState.Failed -> {
                        val icon = when (state) {
                            CardState.Complete -> save
                            else -> play_arrow
                        }
                        val label = when (state) {
                            CardState.Stale -> stringResource(R.string.reprocess)
                            CardState.Complete -> stringResource(R.string.save_image)
                            else -> stringResource(R.string.process)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        //noinspection MissingHapticFeedback
        Box {
            SplitButtonDefaults.TrailingButton(
                checked = menuExpanded,
                onCheckedChange = {
                    if (cardState is CardState.Processing) {
                        onRemove()?.invoke()
                    } else {
                        HapticPatterns.tap()
                        menuExpanded = it
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor = contentColor,
                ),
                modifier = Modifier.height(36.dp),
            ) {
                AnimatedContent(
                    targetState = cardState,
                    contentKey = { it is CardState.Processing },
                    transitionSpec = {
                        fadeIn(fastSpatialSpec) + slideInVertically(fastOffsetSpec) { it / 2 } togetherWith fadeOut(
                            fastSpatialSpec
                        ) + slideOutVertically(fastOffsetSpec) { -it / 2 }
                    },
                    label = "trailing_button_content",
                ) { state ->
                    if (state is CardState.Processing) {
                        Icon(
                            stop,
                            contentDescription = stringResource(R.string.cancel),
                            modifier = Modifier.size(SplitButtonDefaults.TrailingIconSize)
                        )
                    } else if (state == CardState.Complete || state == CardState.Idle || state == CardState.Stale || state == CardState.Cancelled || state == CardState.Failed) {
                        val chevronRotation by animateFloatAsState(
                            targetValue = if (menuExpanded) 0f else -90f,
                            animationSpec = fastSpatialSpec,
                            label = "chevronRotation"
                        )
                        Icon(
                            keyboard_arrow_down,
                            contentDescription = stringResource(R.string.more_options),
                            modifier = Modifier
                                .size(SplitButtonDefaults.TrailingIconSize)
                                .graphicsLayer { rotationZ = chevronRotation })
                    }
                }
            }
            DropdownMenu(
                expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                if ((selectedCount > 1 && cardState !is CardState.Processing) || cardState == CardState.Stale) {
                    DropdownMenuItem(
                        text = { Text(saveLabel) },
                        leadingIcon = { Icon(save, null) },
                        onClick = {
                            HapticPatterns.tap()
                            menuExpanded = false
                            onSave()
                            clearSelection()
                        })
                }
                if (cardState !is CardState.Processing) {
                    DropdownMenuItem(text = { Text(removeLabel) }, leadingIcon = {
                        Icon(
                            delete_forever, null, tint = MaterialTheme.colorScheme.error
                        )
                    }, onClick = {
                        menuExpanded = false
                        onRemove()?.invoke()
                        clearSelection()
                    })
                }
                if (cardState == CardState.Complete) {
                    DropdownMenuItem(text = { Text(reprocessLabel) }, leadingIcon = {
                        Icon(refresh, null, modifier = Modifier.size(26.dp))
                    }, onClick = {
                        HapticPatterns.tap()
                        menuExpanded = false
                        if (selectedCount > 1) onProcessIds(selectedIds)
                        else onProcess(image.id)
                        clearSelection()
                    })
                }
                if (isCompareReady) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.compare)) },
                        leadingIcon = { Icon(compare, null) },
                        onClick = {
                            menuExpanded = false
                            HapticPatterns.tap()
                            onCompare()
                            clearSelection()
                        })
                }
                if ((cardState == CardState.Complete || cardState == CardState.Stale) && selectedCount == 0) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.import_output)) },
                        leadingIcon = { Icon(add_photo_alternate, null) },
                        onClick = {
                            HapticPatterns.tap()
                            menuExpanded = false
                            onImportOutput()
                            clearSelection()
                        })
                }
                if (selectedCount <= 1) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.brisque_analysis)) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "B",
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        onClick = {
                            HapticPatterns.tap()
                            menuExpanded = false
                            onBrisque()
                            clearSelection()
                        })
                }
            }
        }
    }
}
