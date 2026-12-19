/*
 * SPDX-FileCopyrightText: 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingToolbarColors
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarHorizontalFabPosition
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val FabSlotSize: Dp = 56.dp
private val ToolbarToFabGap: Dp = 8.dp
private val ExpandedContentPadding: Dp = 10.dp
private val ScrollableContentCornerRadius: Dp = 16.dp

private const val BackScaleX = 0.10f   // shrinks to 90% width at full progress
private const val BackScaleY = 0.10f   // shrinks to 90% height
private val BackTransformOrigin = TransformOrigin(0.5f, 1f) // anchor bottom-center

/**
 * A [androidx.compose.material3.HorizontalFloatingToolbar] custom variant whose container
 * height follows its content instead of being pinned to [FloatingToolbarDefaults.ContainerSize].
 */
@Composable
fun ExpandableHorizontalFloatingToolbar(
    modifier: Modifier = Modifier,
    backProgress: () -> Float = { 0f },
    floatingActionButton: @Composable () -> Unit,
    contentPadding: PaddingValues = FloatingToolbarDefaults.ContentPadding,
    colors: FloatingToolbarColors = FloatingToolbarDefaults.standardFloatingToolbarColors(),
    shape: Shape = RoundedCornerShape(FloatingToolbarDefaults.ContainerSize / 2),
    floatingActionButtonPosition: FloatingToolbarHorizontalFabPosition = FloatingToolbarHorizontalFabPosition.End,
    expanded: Boolean = true,
    expandedShadowElevation: Dp = FloatingToolbarDefaults.ContainerExpandedElevationWithFab,
    collapsedShadowElevation: Dp = FloatingToolbarDefaults.ContainerCollapsedElevationWithFab,
    scrollableContentScrollState: LazyListState = rememberLazyListState(),
    scrollableExpandedContent: (LazyListScope.() -> Unit)? = null,
    expandedContent: @Composable ColumnScope.() -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val maxExpandedContentHeight = with(density) {
        (windowInfo.containerSize.height * 0.5f).toDp()
    }
    val layoutDirection = LocalLayoutDirection.current
    val shadowElevationDp by animateDpAsState(
        targetValue = if (expanded) expandedShadowElevation else collapsedShadowElevation,
        animationSpec = FloatingToolbarDefaults.animationSpec(),
        label = "toolbar_shadow",
    )
    Layout(
        content = {
            Column(
                modifier = Modifier
                    .animateContentSize(
                        animationSpec = FloatingToolbarDefaults.animationSpec(),
                        alignment = Alignment.BottomStart,
                    )
                    .background(color = colors.toolbarContainerColor)
                    .pointerInput(Unit) { detectTapGestures { } },
            ) {
                CompositionLocalProvider(LocalContentColor provides colors.toolbarContentColor) {
                    if (expanded) {
                        scrollableExpandedContent?.let { scrollable ->
                            LazyColumn(
                                modifier = Modifier
                                    .padding(
                                        top = ToolbarToFabGap,
                                        bottom = ToolbarToFabGap,
                                        start = contentPadding.calculateStartPadding(layoutDirection),
                                        end = contentPadding.calculateEndPadding(layoutDirection),
                                    )
                                    .heightIn(max = maxExpandedContentHeight)
                                    .clip(
                                        RoundedCornerShape(
                                            bottomStart = ScrollableContentCornerRadius,
                                            bottomEnd = ScrollableContentCornerRadius,
                                        )
                                    ),
                                state = scrollableContentScrollState,
                                content = scrollable,
                            )
                        }
                        Column(
                            modifier = Modifier.padding(
                                start = contentPadding.calculateStartPadding(layoutDirection),
                                end = contentPadding.calculateEndPadding(layoutDirection),
                                top = if (scrollableExpandedContent == null) {
                                    ToolbarToFabGap
                                } else {
                                    0.dp
                                },
                            ),
                            content = expandedContent,
                        )
                    }
                    Row(
                        modifier = Modifier.padding(contentPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        content = content,
                    )
                }
            }
            Box { floatingActionButton() }
        },
        modifier = modifier.defaultMinSize(minHeight = FloatingToolbarDefaults.ContainerSize),
    ) { measurables, constraints ->
        val toolbarMeasurable = measurables[0]
        val fabMeasurable = measurables[1]

        val fabSize = FabSlotSize.roundToPx()
        val gap = ToolbarToFabGap.roundToPx()
        val fabPlaceable = fabMeasurable.measure(
            Constraints(
                minWidth = fabSize,
                maxWidth = fabSize,
                minHeight = fabSize,
                maxHeight = fabSize,
            )
        )
        val toolbarPlaceable = toolbarMeasurable.measure(
            constraints.copy(
                minWidth = 0,
                minHeight = 0,
                maxWidth = (constraints.maxWidth - gap - fabPlaceable.width).coerceAtLeast(0),
            )
        )

        val height = maxOf(toolbarPlaceable.height, fabPlaceable.height, constraints.minHeight)
        val width =
            (toolbarPlaceable.width + gap + fabPlaceable.width).coerceAtMost(constraints.maxWidth)
        val fabAtEnd = floatingActionButtonPosition == FloatingToolbarHorizontalFabPosition.End
        val toolbarX = if (fabAtEnd) 0 else width - toolbarPlaceable.width
        val fabX = if (fabAtEnd) width - fabPlaceable.width else 0
        val fabInset = ((FloatingToolbarDefaults.ContainerSize - FabSlotSize) / 2).roundToPx()
        val fabY =
            (height - FloatingToolbarDefaults.ContainerSize.roundToPx()).coerceAtLeast(0) + fabInset

        layout(width, height) {
            toolbarPlaceable.placeRelativeWithLayer(x = toolbarX, y = 0) {
                this.shape = shape
                clip = true
                this.shadowElevation = shadowElevationDp.toPx()
                val p = backProgress()
                scaleX = 1f - p * BackScaleX
                scaleY = 1f - p * BackScaleY
                transformOrigin = BackTransformOrigin
            }
            fabPlaceable.placeRelative(x = fabX, y = fabY)
        }
    }
}
