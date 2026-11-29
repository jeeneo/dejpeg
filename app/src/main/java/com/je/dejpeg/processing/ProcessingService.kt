/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

package com.je.dejpeg.processing

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.os.BundleCompat
import com.je.dejpeg.BuildConfig
import com.je.dejpeg.R
import com.je.dejpeg.processing.litert.LiteRtProcessor
import com.je.dejpeg.processing.onnx.OnnxRunner
import com.je.dejpeg.utils.NotificationService
import com.je.dejpeg.utils.recycleIfNeeded
import java.io.File
import java.util.concurrent.Executors

class ProcessingService : Service() {
    companion object {
        const val START = 1
        const val CANCEL = 2
        const val PROGRESS = 3
        const val DONE = 4
        const val FAILED = 5
        const val CANCELLED = 6
        const val MERGING = 7
        const val KEY_IN = "in"
        const val KEY_OUT = "out"
        const val KEY_PARAMS = "params"
        const val KEY_MSG = "msg"
        const val ACTION_CANCEL = "com.je.dejpeg.action.CANCEL"
    }

    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper()) { message ->
        when (message.what) {
            START -> start(message)
            CANCEL -> suicide()
        }
        true
    }
    private val inbox = Messenger(main)
    private lateinit var litert: LiteRtProcessor
    private val oidn = OIDNProcessor()
    private var onnx: OnnxRunner? = null

    @Volatile
    private var client: Messenger? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundCompat()
        litert = LiteRtProcessor(this)
        onnx = loadOnnx()
    }

    override fun onBind(intent: Intent?): IBinder = inbox.binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) {
            reply(CANCELLED); main.postDelayed(::suicide, 300)
        }
        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int) {
        reply(FAILED, "timeout"); stopSelf()
    }

    override fun onTimeout(startId: Int, fgsType: Int) = onTimeout(startId)
    override fun onDestroy() = suicide()

    private fun start(message: Message) {
        client = message.replyTo
        val data = (message.data ?: Bundle()).apply {
            classLoader = ProcessingParams::class.java.classLoader
        }
        val params = BundleCompat.getParcelable(data, KEY_PARAMS, ProcessingParams::class.java)
        val input = data.getString(KEY_IN)
        val output = data.getString(KEY_OUT)
        if (params == null || input == null || output == null) {
            reply(FAILED, "Invalid start message"); return
        }
        worker.execute { runJob(File(input), File(output), params) }
    }

    private fun runJob(input: File, output: File, params: ProcessingParams) {
        try {
            val result = when (params) {
                is ProcessingParams.ONNX -> onnx?.run(input, params, ::progress, ::merging)
                    ?: throw IllegalStateException("ONNX support is not available in this build")

                is ProcessingParams.LiteRT -> litert.run(input, params, ::progress, ::merging)
                is ProcessingParams.OIDN -> oidn.run(input, params)
            }
            try {
                output.outputStream().use { result.compress(Bitmap.CompressFormat.PNG, 100, it) }
            } finally {
                result.recycleIfNeeded()
            }
            reply(DONE)
        } catch (e: Exception) {
            reply(FAILED, e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName)
        }
    }

    private fun loadOnnx(): OnnxRunner? {
        if (!BuildConfig.ONNX_ENABLED) return null
        return try {
            Class.forName("com.je.dejpeg.processing.onnx.OnnxProcessorAdapter")
                .getDeclaredConstructor(Context::class.java)
                .newInstance(this) as OnnxRunner
        } catch (e: Exception) {
            Log.e("ProcessingService", "ONNX support is enabled but failed to load", e)
            null
        }
    }

    private fun progress(done: Int, total: Int) {
        reply(PROGRESS, done, total)
        NotificationService.update(this, done, total)
    }

    private fun merging() {
        reply(MERGING); NotificationService.update(this, 0, 0, R.string.merging)
    }

    private fun reply(what: Int, arg1: Int = 0, arg2: Int = 0) =
        send(Message.obtain(null, what, arg1, arg2))

    private fun reply(what: Int, message: String) = send(
        Message.obtain(null, what).apply { data = Bundle().apply { putString(KEY_MSG, message) } })

    private fun send(message: Message) = runCatching { client?.send(message) }

    private fun startForegroundCompat() {
        val notification = NotificationService.build(this)
        try {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM ->
                    startForegroundMediaProcessing(notification)

                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> startForeground(
                    NotificationService.NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )

                else -> startForeground(NotificationService.NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            Log.e("ProcessingService", "Failed to start foreground service", e)
        }
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    private fun startForegroundMediaProcessing(notification: Notification) = startForeground(
        NotificationService.NOTIFICATION_ID,
        notification,
        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING
    )

    private fun suicide() = Process.killProcess(Process.myPid()) // lol fr
}
