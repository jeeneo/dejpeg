/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.data.icons.check_box
import com.je.dejpeg.data.icons.check_box_outline_blank
import kotlin.math.roundToInt

@Composable
fun Heading(title: String, modifier: Modifier = Modifier) {
    Spacer(modifier = Modifier.height(6.dp))
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .padding(horizontal = 12.dp)
            .fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
fun PowerSlider(
    label: String? = null,
    value: Int? = null,
    powers: List<Int>,
    maxAllowed: Int = Int.MAX_VALUE,
    onChange: (Int) -> Unit,
    hideValue: Boolean = false,
) {
    val effectivePowers = remember(powers, maxAllowed) {
        powers.filter { it <= maxAllowed }.ifEmpty { listOf(powers.first()) }
    }
    val clampedValue = value?.coerceAtMost(effectivePowers.last())
    var index by remember(clampedValue, effectivePowers) {
        mutableIntStateOf(maxOf(effectivePowers.indexOf(clampedValue), 0))
    }
    val sliderState = rememberSliderState(
        value = index.toFloat(),
        steps = (effectivePowers.size - 2).coerceAtLeast(0),
        trackRange = 0f..(effectivePowers.lastIndex.toFloat().coerceAtLeast(0f)),
    )
    LaunchedEffect(index) { sliderState.value = index.toFloat() }
    LaunchedEffect(maxAllowed) {
        if (value != null && value >= maxAllowed && effectivePowers.isNotEmpty()) {
            onChange(effectivePowers.last())
        }
    }
    Column {
        Spacer(modifier = Modifier.height(4.dp))
        Row {
            if (label != null) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
            }
            if (!hideValue) Text(
                " • ${effectivePowers[index]}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row {
            Slider(
                state = sliderState, onValueChange = {
                    val newIdx = it.roundToInt().coerceIn(effectivePowers.indices)
                    if (newIdx != index) {
                        index = newIdx
                        HapticPatterns.tap()
                        onChange(effectivePowers[newIdx])
                    }
                }, enabled = effectivePowers.size > 1
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

//noinspection MissingHapticFeedback
@Composable
fun LabeledSwitch(
    title: String,
    desc: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.alpha(if (enabled) 1f else 0.38f),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            if (desc != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(
            checked = checked,
            enabled = enabled,
            thumbContent = {
                Icon(
                    imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                )
            },
            onCheckedChange = {
                onCheckedChange(!checked)
            },
            modifier = Modifier
                .padding(end = GroupedListSpacing)
                .height(24.dp)
                .aspectRatio(2f)
                .wrapContentSize(Alignment.Center),
        )
    }
}

@SuppressLint("MissingHapticFeedback")
@Composable
fun AppCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = CheckboxDefaults.colors()
    val tint = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        checked -> colors.checkedBoxColor
        else -> colors.uncheckedBorderColor
    }
    val interactionSource = remember { MutableInteractionSource() }
    val boxModifier = if (onCheckedChange != null) {
        modifier
            .minimumInteractiveComponentSize()
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = ripple(bounded = false),
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
    } else {
        modifier.minimumInteractiveComponentSize()
    }
    Box(modifier = boxModifier, contentAlignment = Alignment.Center) {
        Icon(
            imageVector = if (checked) check_box else check_box_outline_blank,
            contentDescription = null,
            tint = tint,
        )
    }
}
