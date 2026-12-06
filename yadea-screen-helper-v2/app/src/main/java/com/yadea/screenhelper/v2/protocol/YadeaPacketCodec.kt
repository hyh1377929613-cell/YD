package com.yadea.screenhelper.v2.protocol

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * 独立隔离的雅迪车机封包编解码层。
 *
 * 设计说明：
 * 雅迪不同年份/寸数（5/6/7寸）仪表固件的二进制帧头可能存在细微差异。
 * 本文件将封包格式集中隔离在一个文件中：默认实现标准「Magic + Cmd + Length + Payload + CRC16-CCITT」结构；
 * 若后续实车测试需要针对特定固件微调命令字（如画布协商 0x20、壁纸分片上传、JPEG 实时帧），
 * 仅需修改此文件即可，无需改动任何 UI、录屏服务或裁切引擎代码。
 */
object YadeaPacketCodec {
    private const val MAGIC_0: Byte = 0x59 // 'Y'
    private const val MAGIC_1: Byte = 0x44 // 'D'

    const val CMD_NEGOTIATE_CANVAS: Byte = 0x20
    const val CMD_CAST_JPEG_FRAME: Byte = 0x31
    const val CMD_WALLPAPER_START: Byte = 0x40
    const val CMD_WALLPAPER_CHUNK: Byte = 0x41
    const val CMD_WALLPAPER_COMMIT: Byte = 0x42
    const val CMD_STOP_CAST: Byte = 0x3F

    fun buildCanvasNegotiationPacket(width: Int, height: Int): ByteArray {
        val payload = ByteBuffer.allocate(4).order(ByteOrder.BIG_ENDIAN)
            .putShort(width.toShort())
            .putShort(height.toShort())
            .array()
        return wrapFrame(CMD_NEGOTIATE_CANVAS, payload)
    }

    fun buildCastFramePacket(jpegBytes: ByteArray): ByteArray {
        return wrapFrame(CMD_CAST_JPEG_FRAME, jpegBytes)
    }

    fun buildStopCastPacket(): ByteArray {
        return wrapFrame(CMD_STOP_CAST, ByteArray(0))
    }

    fun buildWallpaperStartPacket(totalBytes: Int, width: Int, height: Int): ByteArray {
        val payload = ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN)
            .putInt(totalBytes)
            .putShort(width.toShort())
            .putShort(height.toShort())
            .array()
        return wrapFrame(CMD_WALLPAPER_START, payload)
    }

    fun buildWallpaperChunkPacket(chunkIndex: Int, chunkData: ByteArray): ByteArray {
        val payload = ByteBuffer.allocate(4 + chunkData.size).order(ByteOrder.BIG_ENDIAN)
            .putInt(chunkIndex)
            .put(chunkData)
            .array()
        return wrapFrame(CMD_WALLPAPER_CHUNK, payload)
    }

    fun buildWallpaperCommitPacket(totalCrc: Int): ByteArray {
        val payload = ByteBuffer.allocate(2).order(ByteOrder.BIG_ENDIAN)
            .putShort(totalCrc.toShort())
            .array()
        return wrapFrame(CMD_WALLPAPER_COMMIT, payload)
    }

    fun wrapFrame(cmd: Byte, payload: ByteArray): ByteArray {
        val buffer = ByteBuffer.allocate(2 + 1 + 4 + payload.size + 2).order(ByteOrder.BIG_ENDIAN)
        buffer.put(MAGIC_0)
        buffer.put(MAGIC_1)
        buffer.put(cmd)
        buffer.putInt(payload.size)
        buffer.put(payload)
        val crc = crc16Ccitt(payload)
        buffer.putShort(crc.toShort())
        return buffer.array()
    }

    fun crc16Ccitt(data: ByteArray, length: Int = data.size): Int {
        var crc = 0xFFFF
        for (i in 0 until length) {
            crc = crc xor ((data[i].toInt() and 0xFF) shl 8)
            repeat(8) {
                crc = if ((crc and 0x8000) != 0) {
                    ((crc shl 1) xor 0x1021) and 0xFFFF
                } else {
                    (crc shl 1) and 0xFFFF
                }
            }
        }
        return crc and 0xFFFF
    }
}
