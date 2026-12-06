package com.yadea.screenhelper.v2.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import com.yadea.screenhelper.v2.model.WallpaperRecord
import com.yadea.screenhelper.v2.model.WallpaperTier
import com.yadea.screenhelper.v2.protocol.YadeaTransportClient
import com.yadea.screenhelper.v2.service.CastSessionHub
import com.yadea.screenhelper.v2.service.ScreenCastService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object WallpaperEngine {

    suspend fun decodeUriBitmap(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull()
    }

    fun renderCroppedBitmap(
        source: Bitmap,
        targetWidth: Int,
        targetHeight: Int,
        coverFill: Boolean,
        zoom: Float
    ): Bitmap {
        val output = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        canvas.drawColor(Color.BLACK)

        val scaleX = targetWidth.toFloat() / source.width.toFloat()
        val scaleY = targetHeight.toFloat() / source.height.toFloat()
        val baseScale = if (coverFill) maxOf(scaleX, scaleY) else minOf(scaleX, scaleY)
        val finalScale = baseScale * zoom.coerceIn(1f, 2.5f)

        val dx = (targetWidth - source.width * finalScale) * 0.5f
        val dy = (targetHeight - source.height * finalScale) * 0.5f

        val matrix = Matrix().apply {
            postScale(finalScale, finalScale)
            postTranslate(dx, dy)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, matrix, paint)
        return output
    }

    suspend fun saveAndPushWallpaper(
        context: Context,
        croppedBitmap: Bitmap,
        title: String,
        tier: WallpaperTier,
        ip: String,
        port: Int,
        transport: YadeaTransportClient
    ): Result<WallpaperRecord> = withContext(Dispatchers.IO) {
        // Auto-stop active screen casting so wallpaper push never fights live mirror frames
        if (CastSessionHub.status.value.isCasting) {
            CastSessionHub.appendLog("推壁纸前自动关闭正在运行的投屏，防止画面互抢")
            ScreenCastService.stop(context)
        }

        val jpegOut = ByteArrayOutputStream()
        croppedBitmap.compress(Bitmap.CompressFormat.JPEG, 88, jpegOut)
        val jpegBytes = jpegOut.toByteArray()

        val dir = File(context.filesDir, "wallpapers").apply { mkdirs() }
        val id = UUID.randomUUID().toString().take(8)
        val savedFile = File(dir, "wp_${id}.jpg")
        FileOutputStream(savedFile).use { it.write(jpegBytes) }

        val record = WallpaperRecord(
            id = id,
            title = title.ifBlank { "固定壁纸 $id" },
            filePath = savedFile.absolutePath,
            tierName = tier.label,
            timestamp = System.currentTimeMillis(),
            pinned = false
        )

        CastSessionHub.updateWallpaperProgress(2, "正在连接 $ip:$port 推送「${record.title}」…")
        val pushResult = transport.uploadFixedWallpaper(
            ip = ip,
            port = port,
            jpegBytes = jpegBytes,
            width = tier.width,
            height = tier.height
        ) { pct ->
            CastSessionHub.updateWallpaperProgress(pct, "仪表壁纸上传中：$pct%")
        }

        CastSessionHub.updateWallpaperProgress(null, "")

        if (pushResult.isSuccess) {
            CastSessionHub.appendLog("固定壁纸推送成功：「${record.title}」(${tier.width}×${tier.height}, ${jpegBytes.size / 1024}KB)")
            Result.success(record)
        } else {
            val err = pushResult.exceptionOrNull()?.message ?: "连接超时"
            CastSessionHub.appendLog("固定壁纸已保存到本地历史，但车机上传失败：$err")
            Result.failure(IllegalStateException("已保存到历史，但未连上车机 $ip:$port（$err）"))
        }
    }

    suspend fun repushHistoryRecord(
        context: Context,
        record: WallpaperRecord,
        ip: String,
        port: Int,
        transport: YadeaTransportClient
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val file = File(record.filePath)
        if (!file.exists()) {
            return@withContext Result.failure(IllegalStateException("历史壁纸文件不存在，请重新选图"))
        }
        if (CastSessionHub.status.value.isCasting) {
            ScreenCastService.stop(context)
        }
        val bytes = file.readBytes()
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        val w = opts.outWidth.takeIf { it > 0 } ?: 800
        val h = opts.outHeight.takeIf { it > 0 } ?: 480

        CastSessionHub.updateWallpaperProgress(5, "正在重推「${record.title}」…")
        val res = transport.uploadFixedWallpaper(ip, port, bytes, w, h) { pct ->
            CastSessionHub.updateWallpaperProgress(pct, "重推「${record.title}」：$pct%")
        }
        CastSessionHub.updateWallpaperProgress(null, "")
        if (res.isSuccess) {
            CastSessionHub.appendLog("历史壁纸重推成功：「${record.title}」")
        } else {
            CastSessionHub.appendLog("历史壁纸重推失败：${res.exceptionOrNull()?.message}")
        }
        res
    }
}
