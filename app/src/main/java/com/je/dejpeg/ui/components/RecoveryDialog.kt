/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.ui.components

import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.je.dejpeg.R
import com.je.dejpeg.data.ImageItem
import com.je.dejpeg.data.ImageRepository
import com.je.dejpeg.utils.CacheManager
import com.je.dejpeg.utils.ImageLoadingHelper
import com.je.dejpeg.utils.ImageSource
import com.je.dejpeg.utils.Thumbnail
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun RecoveryDialog(
    imageRepository: ImageRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recoveryImages = remember { mutableStateOf<List<RecoveryImage>>(emptyList()) }
    val showDialog = remember { mutableStateOf(false) }
    val discard: () -> Unit = {
        discardRecoveryImages(context, scope, recoveryImages.value) { showDialog.value = false }
    }

    LaunchedEffect(Unit) {
        CacheManager.clearAbandonedImages(context)
        val cachedRecoveryImages = CacheManager.getRecoveryImages(context)
        if (cachedRecoveryImages.isNotEmpty()) {
            val existingIds = imageRepository.images.value.map { it.id }.toSet()
            val newRecoveryImages = cachedRecoveryImages.filter { it.imageId !in existingIds }
            if (newRecoveryImages.isNotEmpty()) {
                val loadedImages = mutableListOf<RecoveryImage>()
                for (recovered in newRecoveryImages) {
                    val imageId = recovered.imageId
                    val file = recovered.file
                    val processed = withContext(Dispatchers.IO) {
                        ImageLoadingHelper.loadThumbnail(ImageSource.FromFile(file))
                    }
                    if (processed != null) {
                        val unprocessedFile = CacheManager.getUnprocessedImage(context, imageId)
                        val unprocessed = if (unprocessedFile != null) {
                            withContext(Dispatchers.IO) {
                                ImageLoadingHelper.loadThumbnail(
                                    ImageSource.FromFile(unprocessedFile)
                                )
                            }
                        } else {
                            null
                        }
                        loadedImages.add(
                            RecoveryImage(
                                imageId,
                                recovered.filename,
                                processed,
                                unprocessed,
                                file.absolutePath,
                            )
                        )
                    }
                }
                recoveryImages.value = loadedImages
                showDialog.value = loadedImages.isNotEmpty()
            }
        }
    }

    if (showDialog.value && recoveryImages.value.isNotEmpty()) {
        val count = recoveryImages.value.size
        val recoveredImagePrefix = stringResource(R.string.recovered_image_prefix)
        val recoverButtonText = stringResource(R.string.recover)
        val discardButtonText = stringResource(R.string.discard)

        StyledAlertDialog(onDismissRequest = { discard() }, blocking = true, confirmButton = {
            Log.d("RecoveryDialog", "User chose to keep recovered images")
            recoveryImages.value.forEach { img ->
                val processed = img.processed
                val sourceFile = CacheManager.getUnprocessedImage(context, img.imageId)
                    ?: File(img.processedPath).takeIf(File::isFile)
                val uri = sourceFile?.let {
                    FileProvider.getUriForFile(
                        context, "${context.packageName}.provider", it
                    )
                }
                imageRepository.addImage(
                    ImageItem.fromThumbnail(
                        id = img.imageId,
                        uri = uri,
                        filename = img.filename ?: recoveredImagePrefix,
                        thumbnail = img.unprocessed ?: processed,
                        outputBitmap = processed.bitmap,
                        outputPath = img.processedPath,
                    )
                )
            }
            showDialog.value = false
        }, dismissButton = { discard() }, title = {
            Text(
                pluralStringResource(
                    R.plurals.recover_images_title, count, count
                )
            )
        }, contents = {
            Column {
                Text(pluralStringResource(R.plurals.recover_images_message, count, count))
                Spacer(modifier = Modifier.height(ScreenHorizontalPadding))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recoveryImages.value.take(3).forEach { img ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            Image(
                                bitmap = img.processed.bitmap.asImageBitmap(),
                                contentDescription = stringResource(R.string.image),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    if (count > 3) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+${count - 3}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }, confirmButtonText = recoverButtonText, dismissButtonText = discardButtonText)
    }
}

private const val TAG = "RecoveryDialog"

private data class RecoveryImage(
    val imageId: String,
    val filename: String?,
    val processed: Thumbnail,
    val unprocessed: Thumbnail?,
    val processedPath: String,
)

private fun discardRecoveryImages(
    context: Context,
    scope: CoroutineScope,
    recovered: List<RecoveryImage>,
    onDiscard: () -> Unit,
) {
    Log.d(TAG, "User chose to discard recovery images")
    onDiscard()
    scope.launch(Dispatchers.IO) {
        recovered.forEach { image ->
            CacheManager.deleteImageFiles(context, image.imageId)
        }
    }
}
