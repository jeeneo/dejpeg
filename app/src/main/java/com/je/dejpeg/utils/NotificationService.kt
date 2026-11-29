/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.utils

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.je.dejpeg.MainActivity
import com.je.dejpeg.R
import com.je.dejpeg.processing.ProcessingService

object NotificationService {
    const val CHANNEL_ID = "processing_channel"
    const val NOTIFICATION_ID = 1001
    private const val COMPLETION_ID = 1002

    fun checkChannel(context: Context) {
        val mgr = context.getSystemService(NotificationManager::class.java) ?: return
        if (mgr.getNotificationChannel(CHANNEL_ID) != null) return
        mgr.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notification_channel_description)
                setShowBadge(false)
            }
        )
    }

    private fun base(context: Context): NotificationCompat.Builder {
        checkChannel(context)
        val open = Intent(context, MainActivity::class.java)
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .setContentTitle(context.getString(R.string.notification_title_processing))
            .setContentIntent(
                PendingIntent.getActivity(
                    context,
                    0,
                    open,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .addAction(cancelAction(context))
    }

    private fun cancelAction(context: Context) = NotificationCompat.Action(
        android.R.drawable.ic_menu_close_clear_cancel,
        context.getString(R.string.cancel),
        PendingIntent.getService(
            context,
            0,
            Intent(
                context,
                ProcessingService::class.java
            ).setAction(ProcessingService.ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        ),
    )

    fun build(context: Context): Notification = base(context)
        .setContentText(context.getString(R.string.processing))
        .setProgress(0, 0, true)
        .build()

    fun update(context: Context, done: Int, total: Int, message: Int = R.string.processing) {
        val builder = base(context).setContentText(
            if (total > 1) context.getString(
                R.string.processing_chunk_x_of_y,
                done.coerceIn(1, total),
                total
            ) else context.getString(message)
        )
        if (total > 1) builder.setProgress(
            total,
            done.coerceIn(0, total),
            false
        ) else builder.setProgress(0, 0, true)
        context.getSystemService(NotificationManager::class.java)
            ?.notify(NOTIFICATION_ID, builder.build())
    }

    fun complete(context: Context) {
        val notification = base(context)
            .setContentText(context.getString(R.string.processing_complete_notification))
            .setOngoing(false)
            .setAutoCancel(true)
            .build()
        context.getSystemService(NotificationManager::class.java)
            ?.notify(COMPLETION_ID, notification)
    }
}
