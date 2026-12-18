/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.je.dejpeg.App
import com.je.dejpeg.R
import com.je.dejpeg.data.AppPreferences
import com.je.dejpeg.data.AppTheme
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.ui.components.GroupedListSpacing
import com.je.dejpeg.ui.components.Heading
import com.je.dejpeg.ui.components.LabeledSwitch
import com.je.dejpeg.ui.components.ScreenHorizontalPadding
import com.je.dejpeg.ui.components.segmentedListShapes

@Composable
fun AppSettingsDialog(
    swapSwipeActions: Boolean,
    onSwapSwipeActionsChange: (Boolean) -> Unit,
    glassSlider: Boolean,
    onGlassSliderChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val appPreferences = remember { AppPreferences() }
    val colors = ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        selectedContainerColor = MaterialTheme.colorScheme.inversePrimary
    )
    var hapticsEnabled by remember { mutableStateOf(appPreferences.loadHapticFeedbackEnabled()) }
    var showSaveDialog by remember { mutableStateOf(appPreferences.loadShowSaveDialog()) }
    val currentTheme = App.state.appTheme.value
    val themeOptions = AppTheme.entries.map { theme ->
        theme to when (theme) {
            AppTheme.Dynamic -> stringResource(R.string.theme_dynamic)
            AppTheme.Light -> stringResource(R.string.theme_light)
            AppTheme.Dark -> stringResource(R.string.theme_dark)
            AppTheme.OLED -> stringResource(R.string.theme_oled)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(ScreenHorizontalPadding),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        title = { Text(stringResource(R.string.settings)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SegmentedListItem(
                    colors = colors,
                    selected = hapticsEnabled,
                    shapes = segmentedListShapes(1, 4),
                    onClick = {
                        if (!hapticsEnabled) {
                            HapticPatterns.tap(true)
                        }
                        hapticsEnabled = !hapticsEnabled
                        appPreferences.saveHapticToggle(hapticsEnabled)
                        HapticPatterns.appHapticsEnabled = hapticsEnabled
                    }) {
                    LabeledSwitch(
                        title = stringResource(R.string.vibration_on_touch),
                        checked = hapticsEnabled,
                        onCheckedChange = { new ->
                            run {
                                if (!hapticsEnabled) {
                                    HapticPatterns.tap(true)
                                }
                                hapticsEnabled = new
                                appPreferences.saveHapticToggle(hapticsEnabled)
                                HapticPatterns.appHapticsEnabled = hapticsEnabled
                            }
                        })
                }
                Spacer(modifier = Modifier.height(GroupedListSpacing))
                SegmentedListItem(
                    colors = colors,
                    selected = showSaveDialog,
                    shapes = segmentedListShapes(2, 4),
                    onClick = {
                        HapticPatterns.tap(); showSaveDialog =
                        !showSaveDialog; appPreferences.saveShowSaveDialog(showSaveDialog)
                    }) {
                    LabeledSwitch(
                        title = stringResource(R.string.show_save_dialog),
                        checked = showSaveDialog,
                        onCheckedChange = { new ->
                            run {
                                HapticPatterns.tap(); showSaveDialog =
                                new; appPreferences.saveShowSaveDialog(showSaveDialog)
                            }
                        })
                }
                Spacer(modifier = Modifier.height(GroupedListSpacing))
                SegmentedListItem(
                    colors = colors,
                    selected = swapSwipeActions,
                    shapes = segmentedListShapes(3, 4),
                    onClick = {
                        HapticPatterns.tap(); onSwapSwipeActionsChange(!swapSwipeActions)
                    }) {
                    LabeledSwitch(
                        title = stringResource(R.string.swap_swipe_actions),
                        checked = swapSwipeActions,
                        onCheckedChange = { new ->
                            run {
                                HapticPatterns.tap(); onSwapSwipeActionsChange(new)
                            }
                        })
                }
                Spacer(modifier = Modifier.height(GroupedListSpacing))
                SegmentedListItem(
                    colors = colors,
                    selected = glassSlider,
                    shapes = segmentedListShapes(4, 4),
                    onClick = {
                        HapticPatterns.tap(); onGlassSliderChange(!glassSlider)
                    }) {
                    LabeledSwitch(
                        title = stringResource(R.string.glass_slider),
                        checked = glassSlider,
                        onCheckedChange = { new ->
                            run {
                                HapticPatterns.tap(); onGlassSliderChange(new)
                            }
                        })
                }
                Spacer(modifier = Modifier.height(GroupedListSpacing))
                Heading(stringResource(R.string.theme))
                Spacer(modifier = Modifier.height(GroupedListSpacing))
                SegmentedOptionGrid(
                    options = themeOptions,
                    selected = currentTheme,
                    colors = colors,
                    onSelect = { theme ->
                        appPreferences.saveAppTheme(theme)
                        App.state.appTheme.value = theme
                    })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                HapticPatterns.tap()
                onDismiss()
            }) {
                Text(stringResource(R.string.close))
            }
        },
    )
}
