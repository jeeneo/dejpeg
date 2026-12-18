package com.je.dejpeg.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.SegmentedListItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.je.dejpeg.R
import com.je.dejpeg.data.HapticPatterns
import com.je.dejpeg.data.ThreadUtils
import com.je.dejpeg.ui.components.GroupedListSpacing
import com.je.dejpeg.ui.components.Heading
import com.je.dejpeg.ui.components.LabeledSwitch
import com.je.dejpeg.ui.components.PowerSlider
import com.je.dejpeg.ui.components.segmentedListShapes
import com.je.dejpeg.utils.ModelManager

@Composable
fun LiteRTSettings(
    settingsViewModel: SettingsViewModel,
    colors: ListItemColors,
) {
    val useGPU by settingsViewModel.useGPU.collectAsState()
    val activeModel by settingsViewModel.activeModel.collectAsState()
    val supports = !ModelManager.forcesCpu(activeModel.modelName)
    val gpuActive = useGPU && supports
    val parallelChunks by settingsViewModel.parallelChunks.collectAsState()
    val maxChunks = remember { Runtime.getRuntime().availableProcessors().coerceAtLeast(1) }
    val itemCount = if (gpuActive) 1 else 2
    SegmentedListItem(
        colors = colors,
        selected = gpuActive,
        shapes = segmentedListShapes(1, itemCount),
        onClick = {
            if (supports) {
                HapticPatterns.tap(); settingsViewModel.setUseGpu(!useGPU)
            }
        },
    ) {
        LabeledSwitch(
            title = stringResource(R.string.use_gpu),
            desc = gpuDetail(
                activeModel.toString(), active = gpuActive, supports = supports
            ),
            checked = gpuActive,
            enabled = supports,
            onCheckedChange = {
                run {
                    if (supports) {
                        HapticPatterns.tap(); settingsViewModel.setUseGpu(
                            it
                        )
                    }
                }
            },
        )
    }
    Spacer(modifier = Modifier.height(GroupedListSpacing))
    AnimatedVisibility(
        visible = !gpuActive,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
    ) {
        val chunkValue = parallelChunks.coerceAtMost(maxChunks)
        SegmentedListItem(colors = colors, shapes = segmentedListShapes(2, itemCount)) {
            PowerSlider(
                label = "${stringResource(R.string.parallel_chunks)}: $chunkValue",
                hideValue = true,
                value = parallelChunks,
                powers = (1..maxChunks).toList(),
                onChange = settingsViewModel::setParallelChunks
            )
        }
    }
}

private val FBCNN_regex = Regex("fbcnn.*int8hybrid", RegexOption.IGNORE_CASE)

@Composable
private fun gpuDetail(activeModel: String, active: Boolean, supports: Boolean): String? =
    if (FBCNN_regex.containsMatchIn(activeModel) && !active) {
        stringResource(R.string.model_issues_cpu)
    } else if (!supports) {
        stringResource(R.string.use_gpu_unavailable)
    } else {
        null
    }

@Composable
fun ONNXSettings(
    settingsViewModel: SettingsViewModel,
    colors: ListItemColors,
) {
    val chunkSize by settingsViewModel.chunkSize.collectAsState()
    val overlapSize by settingsViewModel.overlapSize.collectAsState()
    val onnxDeviceThreads by settingsViewModel.onnxDeviceThreads.collectAsState()
    val maxThreads = remember { Runtime.getRuntime().availableProcessors().coerceAtLeast(1) }
    val threadValue = if (onnxDeviceThreads == 0) {
        stringResource(
            R.string.thread_value_auto, ThreadUtils.resolveThreadCount(onnxDeviceThreads)
        )
    } else {
        onnxDeviceThreads.toString()
    }
    SegmentedListItem(colors = colors, shapes = segmentedListShapes(1, 3)) {
        PowerSlider(
            label = stringResource(R.string.chunk_size),
            value = chunkSize,
            powers = listOf(512, 1024, 2048),
            onChange = {
                HapticPatterns.tap(); settingsViewModel.setChunkSize(it)
            })
    }
    Spacer(modifier = Modifier.height(GroupedListSpacing))
    SegmentedListItem(colors = colors, shapes = segmentedListShapes(2, 3)) {
        PowerSlider(
            label = stringResource(R.string.overlap_size),
            value = overlapSize,
            powers = listOf(16, 32, 64, 128),
            onChange = {
                HapticPatterns.tap(); settingsViewModel.setOverlapSize(it)
            })
    }
    Spacer(modifier = Modifier.height(GroupedListSpacing))
    SegmentedListItem(colors = colors, shapes = segmentedListShapes(3, 3)) {
        PowerSlider(
            label = "${stringResource(R.string.processing_threads_desc)} • $threadValue",
            value = onnxDeviceThreads,
            hideValue = true,
            powers = (0..maxThreads).toList(),
            onChange = {
                HapticPatterns.tap(); settingsViewModel.setOnnxDeviceThreads(it)
            })
    }
}

@Composable
fun OidnSettings(
    settingsViewModel: SettingsViewModel,
    colors: ListItemColors,
) {
    val hdr by settingsViewModel.oidnHdr.collectAsState()
    val sRGB by settingsViewModel.oidnSrgb.collectAsState()
    val quality by settingsViewModel.oidnQuality.collectAsState()
    val threads by settingsViewModel.oidnNumThreads.collectAsState()
    SegmentedListItem(colors = colors, shapes = segmentedListShapes(1, 2)) {
        LabeledSwitch(
            title = stringResource(R.string.oidn_hdr),
            desc = stringResource(R.string.oidn_hdr_desc),
            checked = hdr,
            onCheckedChange = {
                run {
                    HapticPatterns.tap(); settingsViewModel.setOidnHdrPref(
                    it
                )
                }
            })
    }
    Spacer(modifier = Modifier.height(GroupedListSpacing))
    SegmentedListItem(colors = colors, shapes = segmentedListShapes(2, 2)) {
        LabeledSwitch(
            title = stringResource(R.string.oidn_srgb),
            desc = stringResource(R.string.oidn_srgb_desc),
            checked = sRGB,
            onCheckedChange = {
                run {
                    HapticPatterns.tap(); settingsViewModel.setOidnSrgbPref(
                    it
                )
                }
            })
    }
    Spacer(Modifier.height(GroupedListSpacing))
    Heading(stringResource(R.string.oidn_quality))
    Spacer(modifier = Modifier.height(GroupedListSpacing))
    val qualityOptions = listOf(
        0 to stringResource(R.string.oidn_quality_default),
        4 to stringResource(R.string.oidn_quality_fast),
        5 to stringResource(R.string.oidn_quality_balanced),
        6 to stringResource(R.string.oidn_quality_high)
    )
    SegmentedOptionGrid(
        options = qualityOptions,
        selected = quality,
        colors = colors,
        onSelect = { value -> settingsViewModel.setOidnQualityPref(value) })
    Spacer(Modifier.height(GroupedListSpacing))
    val resolvedOidnThreads = ThreadUtils.resolveThreadCount(threads)
    val maxThreads = remember {
        Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
    }
    val threadValue = if (threads == 0) {
        stringResource(
            R.string.thread_value_auto, resolvedOidnThreads
        )
    } else {
        threads.toString()
    }
    Heading(stringResource(R.string.oidn_num_threads) + " • $threadValue")
    Spacer(modifier = Modifier.height(GroupedListSpacing))
    SegmentedListItem(colors = colors, shapes = segmentedListShapes(1, 1)) {
        PowerSlider(
            hideValue = true, value = threads, powers = (0..maxThreads).toList(), onChange = {
                run {
                    HapticPatterns.tap(); settingsViewModel.setOidnNumThreadsPref(
                    it
                )
                }
            })
    }
    Spacer(modifier = Modifier.height(GroupedListSpacing))
}
