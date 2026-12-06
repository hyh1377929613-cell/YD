package com.yadea.screenhelper.v2.service

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/**
 * 系统下拉控制中心快捷磁贴：无需打开 App，下拉点一下即可「一键关闭投屏」。
 */
class QuickStopTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        if (CastSessionHub.status.value.isCasting) {
            ScreenCastService.stop(this)
        }
        refreshTile()
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        val casting = CastSessionHub.status.value.isCasting
        tile.state = if (casting) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (casting) "点此关闭投屏" else "未在投屏"
        tile.updateTile()
    }
}
