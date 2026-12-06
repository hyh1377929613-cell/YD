package com.yadea.screenhelper.v2.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yadea.screenhelper.v2.model.AppThemeKey
import com.yadea.screenhelper.v2.model.CastMode
import com.yadea.screenhelper.v2.model.FillMode
import com.yadea.screenhelper.v2.model.HealthCheckItem
import com.yadea.screenhelper.v2.model.MainTab
import com.yadea.screenhelper.v2.model.SupportedModels
import com.yadea.screenhelper.v2.model.VehicleModel
import com.yadea.screenhelper.v2.model.WallpaperRecord
import com.yadea.screenhelper.v2.model.WallpaperTier
import com.yadea.screenhelper.v2.service.LiveCastStatus
import com.yadea.screenhelper.v2.ui.theme.LocalRiderColors
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    themeKey: AppThemeKey,
    activeTab: MainTab,
    selectedModel: VehicleModel,
    targetIp: String,
    castMode: CastMode,
    fillMode: FillMode,
    rotationDeg: Int,
    pocketMode: Boolean,
    liveStatus: LiveCastStatus,
    healthItems: List<HealthCheckItem>,
    wallpaperTier: WallpaperTier,
    pickedPhoto: Bitmap?,
    pickedPhotoName: String,
    wallpaperZoom: Float,
    wallpaperCoverFill: Boolean,
    wallpaperHistory: List<WallpaperRecord>,
    bannerMessage: String?,
    onSelectTab: (MainTab) -> Unit,
    onSelectTheme: (AppThemeKey) -> Unit,
    onSelectModel: (VehicleModel) -> Unit,
    onSaveIp: (String) -> Unit,
    onProbeDashboard: () -> Unit,
    onSelectCastMode: (CastMode) -> Unit,
    onSelectFillMode: (FillMode) -> Unit,
    onSelectRotation: (Int) -> Unit,
    onTogglePocketMode: (Boolean) -> Unit,
    onStartCast: () -> Unit,
    onStopCast: () -> Unit,
    onOpenBlackout: () -> Unit,
    onFixHealthItem: (String) -> Unit,
    onSelectWallpaperTier: (WallpaperTier) -> Unit,
    onPickPhotoClick: () -> Unit,
    onWallpaperZoomChange: (Float) -> Unit,
    onToggleWallpaperCoverFill: () -> Unit,
    onPushCurrentWallpaper: () -> Unit,
    onRepushHistory: (WallpaperRecord) -> Unit,
    onTogglePinHistory: (WallpaperRecord) -> Unit,
    onClearLogs: () -> Unit
) {
    val c = LocalRiderColors.current
    var showModelSheet by remember { mutableStateOf(false) }
    var showHealthSheet by remember { mutableStateOf(false) }
    val missingHealthCount = healthItems.count { !it.granted }

    Scaffold(
        containerColor = c.bg,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.bg)
            ) {
                if (activeTab == MainTab.RIDE) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        if (!liveStatus.isCasting) {
                            Button(
                                onClick = onStartCast,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = c.accent,
                                    contentColor = c.accentOn
                                )
                            ) {
                                Text(
                                    text = "开始${castMode.title}投屏 →",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenBlackout,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, c.border),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = c.elevated,
                                        contentColor = c.textPrimary
                                    )
                                ) {
                                    Icon(Icons.Rounded.NightlightRound, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("假熄屏省电", fontWeight = FontWeight.SemiBold)
                                }
                                Button(
                                    onClick = onStopCast,
                                    modifier = Modifier.height(54.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = c.danger,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 20.dp)
                                ) {
                                    Icon(Icons.Rounded.StopCircle, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("一键关闭投屏", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Bottom 4-Tab Navigation Bar (Wallpaper promoted to #2 slot!)
                Surface(
                    color = c.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        HorizontalDivider(color = c.border)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .height(62.dp)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = tab == activeTab
                                val icon = when (tab) {
                                    MainTab.RIDE -> Icons.Rounded.DirectionsBike
                                    MainTab.WALLPAPER -> Icons.Rounded.Wallpaper
                                    MainTab.STUDIO -> Icons.Rounded.DashboardCustomize
                                    MainTab.LAB -> Icons.Rounded.Science
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onSelectTab(tab) }
                                        .padding(vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = tab.title,
                                        tint = if (selected) c.accent else c.textMuted,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = tab.title,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) c.accent else c.textMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
        ) {
            // GLOBAL STICKY ONE-TAP STOP CAST BAR (Always visible across ALL 4 Tabs while casting!)
            if (liveStatus.isCasting) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.dangerSoft)
                        .border(1.dp, c.danger.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(c.danger)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${liveStatus.activeMode.title}中 · ${liveStatus.fps} FPS",
                            color = c.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(c.elevated)
                                .clickable { onOpenBlackout() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("假熄屏", color = c.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(c.danger)
                                .clickable { onStopCast() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("一键关闭", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Optional feedback banner
            if (!bannerMessage.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.elevated)
                        .border(1.dp, c.accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(text = bannerMessage, color = c.textPrimary, fontSize = 12.sp)
                }
            }

            when (activeTab) {
                MainTab.RIDE -> RideTabContent(
                    selectedModel = selectedModel,
                    targetIp = targetIp,
                    castMode = castMode,
                    fillMode = fillMode,
                    rotationDeg = rotationDeg,
                    pocketMode = pocketMode,
                    liveStatus = liveStatus,
                    missingHealthCount = missingHealthCount,
                    wallpaperHistory = wallpaperHistory,
                    onOpenModelSheet = { showModelSheet = true },
                    onOpenHealthSheet = { showHealthSheet = true },
                    onProbeDashboard = onProbeDashboard,
                    onTogglePocketMode = onTogglePocketMode,
                    onSelectCastMode = onSelectCastMode,
                    onSelectFillMode = onSelectFillMode,
                    onSelectRotation = onSelectRotation,
                    onGoWallpaperTab = { onSelectTab(MainTab.WALLPAPER) },
                    onRepushHistory = onRepushHistory
                )
                MainTab.WALLPAPER -> WallpaperTabContent(
                    wallpaperTier = wallpaperTier,
                    pickedPhoto = pickedPhoto,
                    pickedPhotoName = pickedPhotoName,
                    zoom = wallpaperZoom,
                    coverFill = wallpaperCoverFill,
                    liveStatus = liveStatus,
                    history = wallpaperHistory,
                    onSelectTier = onSelectWallpaperTier,
                    onPickPhotoClick = onPickPhotoClick,
                    onZoomChange = onWallpaperZoomChange,
                    onToggleCoverFill = onToggleWallpaperCoverFill,
                    onPushWallpaper = onPushCurrentWallpaper,
                    onRepushHistory = onRepushHistory,
                    onTogglePin = onTogglePinHistory
                )
                MainTab.STUDIO -> StudioTabContent(
                    selectedModel = selectedModel,
                    onPushDashboardCast = {
                        onSelectCastMode(CastMode.DASHBOARD)
                        onStartCast()
                    }
                )
                MainTab.LAB -> LabTabContent(
                    themeKey = themeKey,
                    selectedModel = selectedModel,
                    targetIp = targetIp,
                    liveStatus = liveStatus,
                    onSelectTheme = onSelectTheme,
                    onProbeDashboard = onProbeDashboard,
                    onClearLogs = onClearLogs
                )
            }
        }
    }

    if (showModelSheet) {
        ModelPickerBottomSheet(
            selectedModel = selectedModel,
            currentIp = targetIp,
            onDismiss = { showModelSheet = false },
            onSelectModel = onSelectModel,
            onSaveAndProbe = { newIp ->
                onSaveIp(newIp)
                onProbeDashboard()
                showModelSheet = false
            }
        )
    }

    if (showHealthSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHealthSheet = false },
            containerColor = c.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("骑行环境一键体检", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Text("排查锁屏断连、定位中断与通知权限", fontSize = 12.sp, color = c.textSecondary)
                Spacer(Modifier.height(4.dp))
                healthItems.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.elevated)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
                            Text(item.description, fontSize = 12.sp, color = c.textMuted)
                        }
                        Spacer(Modifier.width(10.dp))
                        if (item.granted) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = c.ok, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("就绪", color = c.ok, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            Button(
                                onClick = { onFixHealthItem(item.id) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.accentOn)
                            ) {
                                Text("去开启", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RideTabContent(
    selectedModel: VehicleModel,
    targetIp: String,
    castMode: CastMode,
    fillMode: FillMode,
    rotationDeg: Int,
    pocketMode: Boolean,
    liveStatus: LiveCastStatus,
    missingHealthCount: Int,
    wallpaperHistory: List<WallpaperRecord>,
    onOpenModelSheet: () -> Unit,
    onOpenHealthSheet: () -> Unit,
    onProbeDashboard: () -> Unit,
    onTogglePocketMode: (Boolean) -> Unit,
    onSelectCastMode: (CastMode) -> Unit,
    onSelectFillMode: (FillMode) -> Unit,
    onSelectRotation: (Int) -> Unit,
    onGoWallpaperTab: () -> Unit,
    onRepushHistory: (WallpaperRecord) -> Unit
) {
    val c = LocalRiderColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Vehicle Selector + Health Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenModelSheet() }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.elevated)
                        .border(1.dp, c.accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = selectedModel.name.take(1),
                        color = c.accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(selectedModel.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Icon(Icons.Rounded.KeyboardArrowDown, null, tint = c.textMuted, modifier = Modifier.size(18.dp))
                    }
                    Text("${selectedModel.protocolName} · 永久记住车型", fontSize = 12.sp, color = c.textSecondary)
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(if (missingHealthCount == 0) c.okSoft else c.warnSoft)
                    .clickable { onOpenHealthSheet() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (missingHealthCount == 0) "体检 就绪" else "体检 缺${missingHealthCount}项",
                    color = if (missingHealthCount == 0) c.ok else c.warn,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Automotive Hero Stage Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(c.accentSoft, c.surface),
                        center = Offset(720f, 80f),
                        radius = 650f
                    )
                )
                .border(1.dp, c.border, RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    val statusColor = when {
                        liveStatus.isCasting -> c.accent
                        liveStatus.dashboardOnline -> c.ok
                        else -> c.warn
                    }
                    val statusSoft = when {
                        liveStatus.isCasting -> c.accentSoft
                        liveStatus.dashboardOnline -> c.okSoft
                        else -> c.warnSoft
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(statusSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(statusColor))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                liveStatus.isCasting -> "${liveStatus.activeMode.title} · 投屏中"
                                liveStatus.dashboardOnline -> "仪表在线 · 待命"
                                else -> "等待车机热点"
                            },
                            color = statusColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "$targetIp:${selectedModel.defaultPort} · ${liveStatus.statusDetail}",
                        color = c.textSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.elevated)
                        .border(1.dp, c.border, RoundedCornerShape(12.dp))
                        .clickable { onProbeDashboard() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Refresh, null, tint = c.textPrimary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("探测", color = c.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = c.border)
            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                MetricCell("画布分辨率", "${selectedModel.width}×${selectedModel.castHeight}", Modifier.weight(1f))
                MetricCell(
                    label = "口袋保活",
                    value = if (pocketMode) "已开启" else "已关闭",
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTogglePocketMode(!pocketMode) },
                    accentValue = pocketMode
                )
                MetricCell(
                    label = "实时帧率",
                    value = if (liveStatus.isCasting) "${liveStatus.fps} FPS" else "待机壁纸",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // High-Frequency Quick Fixed Wallpaper Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(22.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("快捷换固定壁纸", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Text(
                    text = "相册选图裁切 ›",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = c.accent,
                    modifier = Modifier.clickable { onGoWallpaperTab() }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                wallpaperHistory.take(3).forEach { rec ->
                    val thumb = remember(rec.filePath) {
                        runCatching {
                            if (File(rec.filePath).exists()) BitmapFactory.decodeFile(rec.filePath) else null
                        }.getOrNull()
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.elevated)
                            .border(1.dp, c.border, RoundedCornerShape(14.dp))
                            .clickable { onRepushHistory(rec) }
                    ) {
                        if (thumb != null) {
                            Image(
                                bitmap = thumb.asImageBitmap(),
                                contentDescription = rec.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.35f))
                                .padding(6.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Text(
                                text = rec.title,
                                color = Color.White,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.elevated)
                        .border(1.dp, c.accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .clickable { onGoWallpaperTab() },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, tint = c.accent, modifier = Modifier.size(18.dp))
                        Text("选新图", color = c.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        // Cast Mode Segmented Control
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CastMode.entries.forEach { mode ->
                val active = mode == castMode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) c.elevated else Color.Transparent)
                        .clickable { onSelectCastMode(mode) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.title,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) c.textPrimary else c.textMuted
                    )
                }
            }
        }

        // Fill Mode + Rotation Panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(22.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("画面填充方式（投屏中即时生效）", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FillMode.entries.forEach { fm ->
                    val sel = fm == fillMode
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (sel) c.accentSoft else c.subtle)
                            .border(1.dp, if (sel) c.accent.copy(alpha = 0.5f) else c.border, RoundedCornerShape(14.dp))
                            .clickable { onSelectFillMode(fm) }
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(fm.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (sel) c.textPrimary else c.textSecondary)
                        Text(fm.desc, fontSize = 11.sp, color = c.textMuted)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("旋转角度", fontSize = 12.sp, color = c.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0, 90, 180, 270).forEach { deg ->
                        val sel = deg == rotationDeg
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (sel) c.accentSoft else c.subtle)
                                .border(1.dp, if (sel) c.accent.copy(alpha = 0.5f) else c.border, RoundedCornerShape(10.dp))
                                .clickable { onSelectRotation(deg) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${deg}°",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (sel) c.accent else c.textSecondary,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MetricCell(label: String, value: String, modifier: Modifier, accentValue: Boolean = false) {
    val c = LocalRiderColors.current
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = c.textMuted)
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            color = if (accentValue) c.accent else c.textPrimary
        )
    }
}

@Composable
private fun WallpaperTabContent(
    wallpaperTier: WallpaperTier,
    pickedPhoto: Bitmap?,
    pickedPhotoName: String,
    zoom: Float,
    coverFill: Boolean,
    liveStatus: LiveCastStatus,
    history: List<WallpaperRecord>,
    onSelectTier: (WallpaperTier) -> Unit,
    onPickPhotoClick: () -> Unit,
    onZoomChange: (Float) -> Unit,
    onToggleCoverFill: () -> Unit,
    onPushWallpaper: () -> Unit,
    onRepushHistory: (WallpaperRecord) -> Unit,
    onTogglePin: (WallpaperRecord) -> Unit
) {
    val c = LocalRiderColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("固定壁纸直推", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
            Text("按仪表尺寸精准裁切，推送时自动关闭投屏防抢画面", fontSize = 12.sp, color = c.textSecondary)
        }

        // Screen Size Tier Picker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            WallpaperTier.entries.forEach { tier ->
                val sel = tier == wallpaperTier
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (sel) c.elevated else Color.Transparent)
                        .clickable { onSelectTier(tier) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tier.label,
                        fontSize = 11.sp,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                        color = if (sel) c.textPrimary else c.textMuted,
                        maxLines = 1
                    )
                }
            }
        }

        // Real Photo Picker & Crop Preview Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(24.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (pickedPhoto != null) "已选：$pickedPhotoName" else "相册选图 · 实时裁切框",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = c.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.accentSoft)
                        .border(1.dp, c.accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable { onPickPhotoClick() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("从相册选图", color = c.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Aspect-accurate Preview Box
            val aspect = wallpaperTier.width.toFloat() / wallpaperTier.height.toFloat()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspect)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF07080B))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                    .clickable { onPickPhotoClick() },
                contentAlignment = Alignment.Center
            ) {
                if (pickedPhoto != null) {
                    val previewBmp = remember(pickedPhoto, wallpaperTier, zoom, coverFill) {
                        com.yadea.screenhelper.v2.wallpaper.WallpaperEngine.renderCroppedBitmap(
                            source = pickedPhoto,
                            targetWidth = wallpaperTier.width,
                            targetHeight = wallpaperTier.height,
                            coverFill = coverFill,
                            zoom = zoom
                        )
                    }
                    Image(
                        bitmap = previewBmp.asImageBitmap(),
                        contentDescription = "壁纸裁切预览",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, tint = c.accent, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("轻点从手机相册选择壁纸", color = Color(0xFFCBD5E1), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("自动按 ${wallpaperTier.label} 精准裁切", color = Color(0xFF64748B), fontSize = 11.sp)
                    }
                }
            }

            // Zoom + Cover/Fit Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("缩放", fontSize = 12.sp, color = c.textSecondary)
                Slider(
                    value = zoom,
                    onValueChange = onZoomChange,
                    valueRange = 1.0f..2.0f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(thumbColor = c.accent, activeTrackColor = c.accent)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.elevated)
                        .border(1.dp, c.border, RoundedCornerShape(10.dp))
                        .clickable { onToggleCoverFill() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(if (coverFill) "铺满裁切" else "等比居中", fontSize = 12.sp, color = c.textPrimary)
                }
            }

            Button(
                onClick = onPushWallpaper,
                enabled = pickedPhoto != null && liveStatus.wallpaperProgress == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.accentOn)
            ) {
                Text("一键推送为 ${wallpaperTier.label} 固定壁纸", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        // Upload Progress Indicator
        val wpProgress = liveStatus.wallpaperProgress
        if (wpProgress != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(c.surface)
                    .border(1.dp, c.accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(liveStatus.wallpaperStatusLabel, fontSize = 12.sp, color = c.textPrimary, fontWeight = FontWeight.SemiBold)
                    Text("$wpProgress%", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = c.accent, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { wpProgress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = c.accent,
                    trackColor = c.elevated
                )
            }
        }

        // Persistent History List
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(22.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("历史固定壁纸（一键秒换）", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Text("${history.size} 条", fontSize = 12.sp, color = c.textMuted)
            }
            if (history.isEmpty()) {
                Text(
                    text = "暂无历史记录，推送过的新壁纸会自动保存在这里方便一键重推",
                    fontSize = 12.sp,
                    color = c.textMuted,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
            } else {
                history.forEach { rec ->
                    HorizontalDivider(color = c.border)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = (if (rec.pinned) "★ " else "") + rec.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = c.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(rec.tierName, fontSize = 11.sp, color = c.textMuted)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "置顶",
                                tint = if (rec.pinned) c.accent else c.textMuted,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { onTogglePin(rec) }
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(c.accentSoft)
                                    .clickable { onRepushHistory(rec) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("重推", color = c.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StudioTabContent(
    selectedModel: VehicleModel,
    onPushDashboardCast: () -> Unit
) {
    val c = LocalRiderColors.current
    var previewSpeed by remember { mutableFloatStateOf(46f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("矢量仪表工坊", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
        Text("零 AI 水印 · 0–120 精准数学刻度弧，实时投屏到 ${selectedModel.name}", fontSize = 12.sp, color = c.textSecondary)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(800f / 480f)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF07080B))
                .border(1.dp, c.border, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(22.dp)) {
                val diameter = minOf(size.width, size.height) * 0.92f
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f + 12f)
                val arcSize = Size(diameter, diameter)
                drawArc(
                    color = Color(0xFF1E222B),
                    startAngle = 150f,
                    sweepAngle = 240f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 18f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = c.accent,
                    startAngle = 150f,
                    sweepAngle = 240f * (previewSpeed / 120f).coerceIn(0.02f, 1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 18f, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${previewSpeed.toInt()}",
                    color = Color.White,
                    fontSize = 52.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
                Text("km/h", color = Color(0xFF94A3B8), fontSize = 13.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("预览车速模拟", fontSize = 12.sp, color = c.textSecondary)
                Text("${previewSpeed.toInt()} km/h", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = c.textPrimary)
            }
            Slider(
                value = previewSpeed,
                onValueChange = { previewSpeed = it },
                valueRange = 0f..120f,
                colors = SliderDefaults.colors(thumbColor = c.accent, activeTrackColor = c.accent)
            )
            Button(
                onClick = onPushDashboardCast,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.accentOn)
            ) {
                Text("将此仪表投射到车机", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LabTabContent(
    themeKey: AppThemeKey,
    selectedModel: VehicleModel,
    targetIp: String,
    liveStatus: LiveCastStatus,
    onSelectTheme: (AppThemeKey) -> Unit,
    onProbeDashboard: () -> Unit,
    onClearLogs: () -> Unit
) {
    val c = LocalRiderColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("主题与极客实验室", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)

        // 4 Flagship Themes Switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(22.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("界面配色方案（即时切换 · 含户外浅色）", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
            AppThemeKey.entries.forEach { key ->
                val selected = key == themeKey
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) c.accentSoft else c.subtle)
                        .border(1.dp, if (selected) c.accent.copy(alpha = 0.55f) else c.border, RoundedCornerShape(14.dp))
                        .clickable { onSelectTheme(key) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(key.displayName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
                        Text(key.subtitle, fontSize = 11.sp, color = c.textMuted)
                    }
                    if (selected) {
                        Text("使用中", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.accent)
                    }
                }
            }
        }

        // Engineering Lab Diagnostics
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(22.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("连接诊断与精简日志", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Text("清空", fontSize = 12.sp, color = c.textMuted, modifier = Modifier.clickable { onClearLogs() })
            }
            OutlinedButton(
                onClick = onProbeDashboard,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, c.border)
            ) {
                Text("只读探测车机端口（$targetIp:${selectedModel.defaultPort}）", color = c.textPrimary, fontSize = 12.sp)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.elevated)
                    .verticalScroll(rememberScrollState())
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (liveStatus.logs.isEmpty()) {
                    Text("[系统] 暂无运行日志", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = c.textMuted)
                } else {
                    liveStatus.logs.forEach { line ->
                        Text(line, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = c.textSecondary)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModelPickerBottomSheet(
    selectedModel: VehicleModel,
    currentIp: String,
    onDismiss: () -> Unit,
    onSelectModel: (VehicleModel) -> Unit,
    onSaveAndProbe: (String) -> Unit
) {
    val c = LocalRiderColors.current
    var ipInput by remember(selectedModel.id, currentIp) { mutableStateOf(currentIp) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = c.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("选择仪表车型（跨版本持久化）", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "关闭",
                    tint = c.textMuted,
                    modifier = Modifier.clickable { onDismiss() }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SupportedModels.all) { m ->
                    val sel = m.id == selectedModel.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (sel) c.accentSoft else c.elevated)
                            .border(1.dp, if (sel) c.accent.copy(alpha = 0.5f) else c.border, RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectModel(m)
                                ipInput = m.defaultIp
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${m.name}  (${m.width}×${m.height})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
                            Text("${m.protocolName} · 默认 ${m.defaultIp}:${m.defaultPort}", fontSize = 11.sp, color = c.textSecondary)
                        }
                        if (sel) Text("当前", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.accent)
                    }
                }
            }

            OutlinedTextField(
                value = ipInput,
                onValueChange = { ipInput = it },
                label = { Text("仪表 IP 地址", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Button(
                onClick = { onSaveAndProbe(ipInput) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.accentOn)
            ) {
                Text("保存配置并探测车机", fontWeight = FontWeight.Bold)
            }
        }
    }
}
