package com.je.dejpeg.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val GroupedListSpacing: Dp = 2.dp
val ScreenHorizontalPadding: Dp = 16.dp

@Composable
fun segmentedListShapes(
    index: Int,
    count: Int,
    outer: CornerBasedShape = MaterialTheme.shapes.medium,
    inner: CornerBasedShape = MaterialTheme.shapes.extraSmall,
): ListItemShapes = CornerRole.forPosition(index, count).toListItemShapes(outer, inner)

data class CornerRole(
    val topStart: Boolean = false,
    val topEnd: Boolean = false,
    val bottomStart: Boolean = false,
    val bottomEnd: Boolean = false,
) {
    companion object {
        val None = CornerRole()
        val All = CornerRole(topStart = true, topEnd = true, bottomStart = true, bottomEnd = true)
        fun vertical(index: Int, count: Int): CornerRole = when {
            count <= 1 -> All
            index == 1 -> CornerRole(topStart = true, topEnd = true) // leading
            index == count -> CornerRole(bottomStart = true, bottomEnd = true) // trailing
            else -> None // center
        }

        fun forPosition(index: Int, count: Int): CornerRole = vertical(index, count)
    }
}

@Composable
fun CornerRole.toShape(
    outer: CornerBasedShape = MaterialTheme.shapes.medium,
    inner: CornerBasedShape = MaterialTheme.shapes.extraSmall,
): RoundedCornerShape = remember(this, outer, inner) {
    RoundedCornerShape(
        topStart = if (topStart) outer.topStart else inner.topStart,
        topEnd = if (topEnd) outer.topEnd else inner.topEnd,
        bottomStart = if (bottomStart) outer.bottomStart else inner.bottomStart,
        bottomEnd = if (bottomEnd) outer.bottomEnd else inner.bottomEnd,
    )
}

@Composable
fun CornerRole.toListItemShapes(
    outer: CornerBasedShape = MaterialTheme.shapes.medium,
    inner: CornerBasedShape = MaterialTheme.shapes.extraSmall,
    pressedOuter: CornerBasedShape = MaterialTheme.shapes.large,
    pressedInner: CornerBasedShape = MaterialTheme.shapes.medium,
): ListItemShapes {
    val defaults = ListItemDefaults.shapes()
    val idle = toShape(outer, inner)
    val pressed = toShape(pressedOuter, pressedInner)
    return remember(this, idle, pressed, defaults) {
        defaults.copy(shape = idle, pressedShape = pressed)
    }
}

@SuppressLint("MissingHapticFeedback")
@Composable
fun MorphButton(
    modifier: Modifier = Modifier,
    label: String,
    icon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    colors: ButtonColors = ButtonDefaults.buttonColors()
) {
    Button(
        onClick = onClick, modifier = modifier, enabled = enabled, shapes = ButtonShapes(
            shape = RoundedCornerShape(21.dp), pressedShape = RoundedCornerShape(8.dp)
        ), interactionSource = interactionSource, colors = colors
    ) {
        if (icon != null) {
            icon()
            Spacer(Modifier.width(5.dp))
        }
        Text(label)
    }
}

@SuppressLint("MissingHapticFeedback")
@Composable
fun MorphButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shapes = ButtonShapes(
            shape = RoundedCornerShape(21.dp),
            pressedShape = RoundedCornerShape(8.dp)
        ),
        interactionSource = interactionSource,
        colors = colors,
        content = content,
    )
}
