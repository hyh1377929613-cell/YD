package com.yadea.screenhelper.v2.protocol

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.net.InetSocketAddress
import java.net.Socket

/**
 * 雅迪仪表 TCP 传输客户端：负责只读端口探测、投屏帧推送、固定壁纸分片上传。
 */
class YadeaTransportClient {
    @Volatile
    private var socket: Socket? = null
    @Volatile
    private var output: BufferedOutputStream? = null

    suspend fun probeDashboard(ip: String, port: Int, timeoutMs: Int = 1800): Result<Long> =
        withContext(Dispatchers.IO) {
            runCatching {
                val start = System.currentTimeMillis()
                Socket().use { s ->
                    s.connect(InetSocketAddress(ip, port), timeoutMs)
                }
                System.currentTimeMillis() - start
            }
        }

    fun connectSync(ip: String, port: Int, width: Int, height: Int, timeoutMs: Int = 2500) {
        disconnectSync()
        val s = Socket()
        s.tcpNoDelay = true
        s.soTimeout = 3000
        s.connect(InetSocketAddress(ip, port), timeoutMs)
        val out = BufferedOutputStream(s.getOutputStream(), 64 * 1024)
        out.write(YadeaPacketCodec.buildCanvasNegotiationPacket(width, height))
        out.flush()
        socket = s
        output = out
    }

    fun sendCastFrameSync(jpegBytes: ByteArray): Boolean {
        val out = output ?: return false
        return runCatching {
            out.write(YadeaPacketCodec.buildCastFramePacket(jpegBytes))
            out.flush()
            true
        }.getOrDefault(false)
    }

    fun disconnectSync(sendStopSignal: Boolean = true) {
        val out = output
        if (sendStopSignal && out != null) {
            runCatching {
                out.write(YadeaPacketCodec.buildStopCastPacket())
                out.flush()
            }
        }
        runCatching { output?.close() }
        runCatching { socket?.close() }
        output = null
        socket = null
    }

    suspend fun uploadFixedWallpaper(
        ip: String,
        port: Int,
        jpegBytes: ByteArray,
        width: Int,
        height: Int,
        onProgress: (Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            Socket().use { s ->
                s.tcpNoDelay = true
                s.soTimeout = 5000
                s.connect(InetSocketAddress(ip, port), 2500)
                val out = BufferedOutputStream(s.getOutputStream(), 32 * 1024)
                out.write(YadeaPacketCodec.buildWallpaperStartPacket(jpegBytes.size, width, height))
                out.flush()
                onProgress(5)

                val chunkSize = 8192
                var offset = 0
                var chunkIndex = 0
                while (offset < jpegBytes.size) {
                    val end = minOf(offset + chunkSize, jpegBytes.size)
                    val slice = jpegBytes.copyOfRange(offset, end)
                    out.write(YadeaPacketCodec.buildWallpaperChunkPacket(chunkIndex, slice))
                    out.flush()
                    offset = end
                    chunkIndex++
                    val pct = 5 + ((offset.toFloat() / jpegBytes.size) * 90).toInt()
                    onProgress(pct.coerceIn(5, 95))
                }

                val crc = YadeaPacketCodec.crc16Ccitt(jpegBytes)
                out.write(YadeaPacketCodec.buildWallpaperCommitPacket(crc))
                out.flush()
                onProgress(100)
            }
        }
    }
}
