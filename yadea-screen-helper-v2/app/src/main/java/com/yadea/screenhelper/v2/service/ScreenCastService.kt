package com.yadea.screenhelper.v2.service

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.yadea.screenhelper.v2.BlackoutActivity
import com.yadea.screenhelper.v2.MainActivity
import com.yadea.screenhelper.v2.R
import com.yadea.screenhelper.v2.model.CastMode
import com.yadea.screenhelper.v2.model.FillMode
import com.yadea.screenhelper.v2.protocol.YadeaTransportClient
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicBoolean

class ScreenCastService : Service() {

    companion object {
        const val ACTION_START = "com.yadea.screenhelper.v2.action.START_CAST"
        const val ACTION_STOP = "com.yadea.screenhelper.v2.action.STOP_CAST"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        const val EXTRA_IP = "target_ip"
        const val EXTRA_PORT = "target_port"
        const val EXTRA_WIDTH = "target_width"
        const val EXTRA_HEIGHT = "target_height"
        const val EXTRA_MODE = "cast_mode"

        private const val CHANNEL_ID = "yadea_cast_channel"
        private const val NOTIF_ID = 2026

        fun start(
            context: Context,
            resultCode: Int,
            data: Intent,
            ip: String,
            port: Int,
            width: Int,
            height: Int,
            mode: CastMode
        ) {
            val intent = Intent(context, ScreenCastService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtra(EXTRA_RESULT_DATA, data)
                putExtra(EXTRA_IP, ip)
                putExtra(EXTRA_PORT, port)
                putExtra(EXTRA_WIDTH, width)
                putExtra(EXTRA_HEIGHT, height)
                putExtra(EXTRA_MODE, mode.name)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, ScreenCastService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
            CastSessionHub.updateCastState(casting = false, detail = "已一键关闭投屏")
        }
    }

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var workerThread: HandlerThread? = null
    private var workerHandler: Handler? = null
    private val transport = YadeaTransportClient()
    private val running = AtomicBoolean(false)

    private var targetWidth = 800
    private var targetHeight = 400
    private var framesSent = 0L
    private var lastStatTime = 0L
    private var framesInWindow = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopCastInternal("已一键关闭投屏")
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                @Suppress("DEPRECATION")
                val resultData = intent.getParcelableExtra<Intent>(EXTRA_RESULT_DATA)
                val ip = intent.getStringExtra(EXTRA_IP) ?: "192.168.7.1"
                val port = intent.getIntExtra(EXTRA_PORT, 8888)
                targetWidth = intent.getIntExtra(EXTRA_WIDTH, 800)
                targetHeight = intent.getIntExtra(EXTRA_HEIGHT, 400)
                val mode = runCatching {
                    CastMode.valueOf(intent.getStringExtra(EXTRA_MODE) ?: CastMode.MIRROR.name)
                }.getOrDefault(CastMode.MIRROR)

                startForegroundSafe("投屏运行中 · $ip", "点击下方「一键关闭」随时停止")

                if (resultCode != Activity.RESULT_OK || resultData == null) {
                    CastSessionHub.appendLog("未获得系统录屏授权，已取消投屏")
                    stopCastInternal("录屏授权未通过")
                    stopSelf()
                    return START_NOT_STICKY
                }

                startCastInternal(resultCode, resultData, ip, port, mode)
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundSafe(title: String, content: String) {
        ensureNotificationChannel()
        val notification = buildNotification(title, content)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIF_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            )
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun startCastInternal(
        resultCode: Int,
        data: Intent,
        ip: String,
        port: Int,
        mode: CastMode
    ) {
        stopCastInternal(null)
        running.set(true)
        framesSent = 0L
        framesInWindow = 0
        lastStatTime = System.currentTimeMillis()

        val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val projection = mgr.getMediaProjection(resultCode, data)
        if (projection == null) {
            CastSessionHub.appendLog("创建 MediaProjection 失败")
            stopSelf()
            return
        }
        mediaProjection = projection

        val thread = HandlerThread("YadeaCastWorker").apply { start() }
        workerThread = thread
        val handler = Handler(thread.looper)
        workerHandler = handler

        projection.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                stopCastInternal("系统停止了录屏会话")
                stopSelf()
            }
        }, handler)

        val reader = ImageReader.newInstance(targetWidth, targetHeight, PixelFormat.RGBA_8888, 2)
        imageReader = reader

        virtualDisplay = projection.createVirtualDisplay(
            "YadeaScreenCast",
            targetWidth,
            targetHeight,
            resources.displayMetrics.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            handler
        )

        CastSessionHub.updateCastState(true, mode, "正在连接 $ip:$port …")
        CastSessionHub.appendLog("投屏服务已启动：目标 $ip:$port (${targetWidth}×${targetHeight})")

        handler.post {
            val connected = runCatching {
                transport.connectSync(ip, port, targetWidth, targetHeight)
                true
            }.getOrElse { ex ->
                CastSessionHub.appendLog("车机 TCP 连接失败(${ex.message})，进入离线等待重连模式")
                false
            }
            if (connected) {
                CastSessionHub.updateConnection(true, "投屏中 · $ip:$port")
            }
        }

        val jpegOut = ByteArrayOutputStream(64 * 1024)
        var lastSendAt = 0L

        reader.setOnImageAvailableListener({ r ->
            if (!running.get()) return@setOnImageAvailableListener
            val image = r.acquireLatestImage() ?: return@setOnImageAvailableListener
            try {
                val now = System.currentTimeMillis()
                if (now - lastSendAt < 42L) return@setOnImageAvailableListener // ~24 fps cap
                lastSendAt = now

                val plane = image.planes[0]
                val buffer = plane.buffer
                val pixelStride = plane.pixelStride
                val rowStride = plane.rowStride
                val rowPadding = rowStride - pixelStride * image.width

                val rawBmp = Bitmap.createBitmap(
                    image.width + rowPadding / pixelStride,
                    image.height,
                    Bitmap.Config.ARGB_8888
                )
                rawBmp.copyPixelsFromBuffer(buffer)

                val cropped = Bitmap.createBitmap(rawBmp, 0, 0, image.width, image.height)
                rawBmp.recycle()

                val curState = CastSessionHub.status.value
                val finalBmp = transformFrame(cropped, targetWidth, targetHeight, curState.fillMode, curState.rotationDeg)
                if (finalBmp !== cropped) cropped.recycle()

                jpegOut.reset()
                finalBmp.compress(Bitmap.CompressFormat.JPEG, 76, jpegOut)
                finalBmp.recycle()

                val sent = transport.sendCastFrameSync(jpegOut.toByteArray())
                if (sent) {
                    framesSent++
                    framesInWindow++
                }
                if (now - lastStatTime >= 1000L) {
                    CastSessionHub.updateCastMetrics(framesInWindow, framesSent)
                    framesInWindow = 0
                    lastStatTime = now
                }
            } catch (_: Throwable) {
                // Keep capture resilient across rotation/surface transitions
            } finally {
                image.close()
            }
        }, handler)
    }

    private fun transformFrame(
        src: Bitmap,
        dstW: Int,
        dstH: Int,
        fillMode: FillMode,
        rotationDeg: Int
    ): Bitmap {
        val rotated = if (rotationDeg != 0) {
            val m = Matrix().apply { postRotate(rotationDeg.toFloat()) }
            Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
        } else {
            src
        }

        if (rotated.width == dstW && rotated.height == dstH && fillMode == FillMode.STRETCH) {
            return rotated
        }

        val out = Bitmap.createBitmap(dstW, dstH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.BLACK)

        val sx = dstW.toFloat() / rotated.width.toFloat()
        val sy = dstH.toFloat() / rotated.height.toFloat()
        val matrix = Matrix()
        when (fillMode) {
            FillMode.STRETCH -> matrix.postScale(sx, sy)
            FillMode.CROP -> {
                val s = maxOf(sx, sy)
                matrix.postScale(s, s)
                matrix.postTranslate((dstW - rotated.width * s) / 2f, (dstH - rotated.height * s) / 2f)
            }
            FillMode.FIT -> {
                val s = minOf(sx, sy)
                matrix.postScale(s, s)
                matrix.postTranslate((dstW - rotated.width * s) / 2f, (dstH - rotated.height * s) / 2f)
            }
        }
        canvas.drawBitmap(rotated, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
        if (rotated !== src) rotated.recycle()
        return out
    }

    private fun stopCastInternal(reason: String?) {
        running.set(false)
        runCatching { virtualDisplay?.release() }
        virtualDisplay = null
        runCatching { imageReader?.close() }
        imageReader = null
        runCatching { mediaProjection?.stop() }
        mediaProjection = null
        transport.disconnectSync(sendStopSignal = true)
        workerThread?.quitSafely()
        workerThread = null
        workerHandler = null
        if (reason != null) {
            CastSessionHub.updateCastState(casting = false, detail = reason)
            CastSessionHub.appendLog(reason)
        }
    }

    override fun onDestroy() {
        stopCastInternal("投屏服务已退出")
        super.onDestroy()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "车机投屏常驻控制",
                NotificationManager.IMPORTANCE_LOW
            )
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, text: String): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, ScreenCastService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val blackoutIntent = PendingIntent.getActivity(
            this, 2,
            Intent(this, BlackoutActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tile_cast)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .addAction(0, "假熄屏", blackoutIntent)
            .addAction(0, "一键关闭投屏", stopIntent)
            .build()
    }
}
