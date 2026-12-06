package com.yadea.screenhelper.v2.service

import com.yadea.screenhelper.v2.model.CastMode
import com.yadea.screenhelper.v2.model.FillMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LiveCastStatus(
    val isCasting: Boolean = false,
    val activeMode: CastMode = CastMode.MIRROR,
    val fillMode: FillMode = FillMode.CROP,
    val rotationDeg: Int = 0,
    val fps: Int = 0,
    val framesSent: Long = 0L,
    val dashboardOnline: Boolean = false,
    val lastProbeMs: Long? = null,
    val statusDetail: String = "未连接车机热点",
    val wallpaperProgress: Int? = null,
    val wallpaperStatusLabel: String = "",
    val logs: List<String> = emptyList()
)

object CastSessionHub {
    private val _status = MutableStateFlow(LiveCastStatus())
    val status: StateFlow<LiveCastStatus> = _status.asStateFlow()

    private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.CHINA)

    fun appendLog(message: String) {
        val line = "[${timeFmt.format(Date())}] $message"
        _status.update { cur ->
            cur.copy(logs = (listOf(line) + cur.logs).take(40))
        }
    }

    fun clearLogs() {
        _status.update { it.copy(logs = listOf("[系统] 日志已清空")) }
    }

    fun updateConnection(online: Boolean, detail: String, latencyMs: Long? = null) {
        _status.update {
            it.copy(
                dashboardOnline = online,
                statusDetail = detail,
                lastProbeMs = latencyMs
            )
        }
    }

    fun updateCastState(
        casting: Boolean,
        mode: CastMode = _status.value.activeMode,
        detail: String? = null
    ) {
        _status.update {
            it.copy(
                isCasting = casting,
                activeMode = mode,
                fps = if (casting) it.fps else 0,
                statusDetail = detail ?: it.statusDetail
            )
        }
    }

    fun updateCastMetrics(fps: Int, framesSent: Long) {
        _status.update { it.copy(fps = fps, framesSent = framesSent) }
    }

    fun updateTransform(fillMode: FillMode, rotationDeg: Int) {
        _status.update { it.copy(fillMode = fillMode, rotationDeg = rotationDeg) }
    }

    fun updateWallpaperProgress(progress: Int?, label: String = "") {
        _status.update {
            it.copy(
                wallpaperProgress = progress,
                wallpaperStatusLabel = label
            )
        }
    }
}
