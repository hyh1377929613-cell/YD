package com.yadea.screenhelper.v2

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.yadea.screenhelper.v2.data.PrefsRepository
import com.yadea.screenhelper.v2.model.AppThemeKey
import com.yadea.screenhelper.v2.model.CastMode
import com.yadea.screenhelper.v2.model.FillMode
import com.yadea.screenhelper.v2.model.HealthCheckItem
import com.yadea.screenhelper.v2.model.MainTab
import com.yadea.screenhelper.v2.model.VehicleModel
import com.yadea.screenhelper.v2.model.WallpaperRecord
import com.yadea.screenhelper.v2.model.WallpaperTier
import com.yadea.screenhelper.v2.protocol.YadeaTransportClient
import com.yadea.screenhelper.v2.service.CastSessionHub
import com.yadea.screenhelper.v2.service.ScreenCastService
import com.yadea.screenhelper.v2.ui.screens.MainAppScreen
import com.yadea.screenhelper.v2.ui.theme.RiderTheme
import com.yadea.screenhelper.v2.wallpaper.WallpaperEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var prefs: PrefsRepository
    private val transport = YadeaTransportClient()

    private var themeKey by mutableStateOf(AppThemeKey.TITANIUM)
    private var activeTab by mutableStateOf(MainTab.RIDE)
    private var selectedModel by mutableStateOf(com.yadea.screenhelper.v2.model.SupportedModels.all.first())
    private var targetIp by mutableStateOf("192.168.7.1")
    private var castMode by mutableStateOf(CastMode.MIRROR)
    private var fillMode by mutableStateOf(FillMode.CROP)
    private var rotationDeg by mutableStateOf(0)
    private var pocketMode by mutableStateOf(true)

    private var wallpaperTier by mutableStateOf(WallpaperTier.INCH_5)
    private var pickedPhoto by mutableStateOf<Bitmap?>(null)
    private var pickedPhotoName by mutableStateOf("固定壁纸")
    private var wallpaperZoom by mutableFloatStateOf(1.0f)
    private var wallpaperCoverFill by mutableStateOf(true)
    private var wallpaperHistory by mutableStateOf<List<WallpaperRecord>>(emptyList())
    private var healthItems by mutableStateOf<List<HealthCheckItem>>(emptyList())
    private var bannerMessage by mutableStateOf<String?>(null)

    private val screenCaptureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == RESULT_OK && data != null) {
            ScreenCastService.start(
                context = this,
                resultCode = result.resultCode,
                data = data,
                ip = targetIp,
                port = selectedModel.defaultPort,
                width = selectedModel.width,
                height = selectedModel.castHeight,
                mode = castMode
            )
            showBanner("投屏已启动，任意页面顶部可一键关闭")
        } else {
            showBanner("已取消系统录屏授权")
        }
    }

    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            val bmp = WallpaperEngine.decodeUriBitmap(this@MainActivity, uri)
            if (bmp != null) {
                pickedPhoto = bmp
                pickedPhotoName = resolveDisplayName(uri)
                wallpaperZoom = 1.0f
                showBanner("已载入「$pickedPhotoName」，调好裁切后点推送")
            } else {
                showBanner("图片解码失败，请换一张 JPG/PNG 图片")
            }
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshHealthItems()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = PrefsRepository(this)

        themeKey = prefs.loadTheme()
        selectedModel = prefs.loadModel()
        targetIp = prefs.loadCustomIp(selectedModel)
        wallpaperTier = WallpaperTier.fromModel(selectedModel)
        fillMode = prefs.loadFillMode()
        rotationDeg = prefs.loadRotation()
        pocketMode = prefs.loadPocketMode()
        wallpaperHistory = prefs.loadWallpaperHistory()
        CastSessionHub.updateTransform(fillMode, rotationDeg)
        refreshHealthItems()
        CastSessionHub.appendLog("启动就绪：已恢复车型「${selectedModel.name}」($targetIp)")
        probeDashboard()

        setContent {
            val liveStatus by CastSessionHub.status.collectAsState()
            RiderTheme(themeKey = themeKey) {
                MainAppScreen(
                    themeKey = themeKey,
                    activeTab = activeTab,
                    selectedModel = selectedModel,
                    targetIp = targetIp,
                    castMode = castMode,
                    fillMode = fillMode,
                    rotationDeg = rotationDeg,
                    pocketMode = pocketMode,
                    liveStatus = liveStatus,
                    healthItems = healthItems,
                    wallpaperTier = wallpaperTier,
                    pickedPhoto = pickedPhoto,
                    pickedPhotoName = pickedPhotoName,
                    wallpaperZoom = wallpaperZoom,
                    wallpaperCoverFill = wallpaperCoverFill,
                    wallpaperHistory = wallpaperHistory,
                    bannerMessage = bannerMessage,
                    onSelectTab = { activeTab = it },
                    onSelectTheme = { key ->
                        themeKey = key
                        prefs.saveTheme(key)
                        showBanner("已切换主题：${key.displayName}")
                    },
                    onSelectModel = { model ->
                        selectedModel = model
                        prefs.saveModelId(model.id)
                        targetIp = prefs.loadCustomIp(model)
                        wallpaperTier = WallpaperTier.fromModel(model)
                        CastSessionHub.appendLog("切换车型 → ${model.name} (${model.width}×${model.height})")
                    },
                    onSaveIp = { newIp ->
                        targetIp = newIp.ifBlank { selectedModel.defaultIp }
                        prefs.saveCustomIp(selectedModel.id, targetIp)
                    },
                    onProbeDashboard = { probeDashboard() },
                    onSelectCastMode = { castMode = it },
                    onSelectFillMode = { mode ->
                        fillMode = mode
                        prefs.saveFillMode(mode)
                        CastSessionHub.updateTransform(fillMode, rotationDeg)
                    },
                    onSelectRotation = { deg ->
                        rotationDeg = deg
                        prefs.saveRotation(deg)
                        CastSessionHub.updateTransform(fillMode, rotationDeg)
                    },
                    onTogglePocketMode = { enabled ->
                        pocketMode = enabled
                        prefs.savePocketMode(enabled)
                        showBanner(if (enabled) "口袋保活模式已开启" else "口袋保活模式已关闭")
                    },
                    onStartCast = { requestScreenCast() },
                    onStopCast = {
                        ScreenCastService.stop(this)
                        showBanner("已一键关闭投屏")
                    },
                    onOpenBlackout = {
                        startActivity(Intent(this, BlackoutActivity::class.java))
                    },
                    onFixHealthItem = { id -> handleFixHealth(id) },
                    onSelectWallpaperTier = { wallpaperTier = it },
                    onPickPhotoClick = { photoPickerLauncher.launch("image/*") },
                    onWallpaperZoomChange = { wallpaperZoom = it },
                    onToggleWallpaperCoverFill = { wallpaperCoverFill = !wallpaperCoverFill },
                    onPushCurrentWallpaper = { pushPickedWallpaper() },
                    onRepushHistory = { rec -> repushWallpaper(rec) },
                    onTogglePinHistory = { rec ->
                        wallpaperHistory = wallpaperHistory.map {
                            if (it.id == rec.id) it.copy(pinned = !it.pinned) else it
                        }.sortedWith(compareByDescending<WallpaperRecord> { it.pinned }.thenByDescending { it.timestamp })
                        prefs.saveWallpaperHistory(wallpaperHistory)
                    },
                    onClearLogs = { CastSessionHub.clearLogs() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshHealthItems()
    }

    private fun requestScreenCast() {
        val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        screenCaptureLauncher.launch(mgr.createScreenCaptureIntent())
    }

    private fun probeDashboard() {
        lifecycleScope.launch {
            val ip = targetIp
            val port = selectedModel.defaultPort
            CastSessionHub.appendLog("只读探测车机 $ip:$port …")
            val res = transport.probeDashboard(ip, port)
            if (res.isSuccess) {
                val ms = res.getOrDefault(0L)
                CastSessionHub.updateConnection(true, "在线 · 延迟 ${ms}ms", ms)
                CastSessionHub.appendLog("探测命中：$ip:$port 在线（${ms}ms）")
            } else {
                CastSessionHub.updateConnection(false, "未连上车机热点")
                CastSessionHub.appendLog("探测未命中：$ip:$port（请确认手机已连车机 Wi-Fi）")
            }
        }
    }

    private fun pushPickedWallpaper() {
        val src = pickedPhoto ?: return
        lifecycleScope.launch {
            val cropped = WallpaperEngine.renderCroppedBitmap(
                source = src,
                targetWidth = wallpaperTier.width,
                targetHeight = wallpaperTier.height,
                coverFill = wallpaperCoverFill,
                zoom = wallpaperZoom
            )
            val result = WallpaperEngine.saveAndPushWallpaper(
                context = this@MainActivity,
                croppedBitmap = cropped,
                title = pickedPhotoName,
                tier = wallpaperTier,
                ip = targetIp,
                port = selectedModel.defaultPort,
                transport = transport
            )
            val newRec = result.getOrNull()
            if (newRec != null) {
                wallpaperHistory = listOf(newRec) + wallpaperHistory
                prefs.saveWallpaperHistory(wallpaperHistory)
                showBanner("固定壁纸「${newRec.title}」推送成功！")
            } else {
                // Reload persisted record if saved locally even when offline
                val savedDir = java.io.File(filesDir, "wallpapers")
                val latest = savedDir.listFiles()?.maxByOrNull { it.lastModified() }
                if (latest != null) {
                    val offlineRec = WallpaperRecord(
                        id = latest.nameWithoutExtension.removePrefix("wp_"),
                        title = pickedPhotoName,
                        filePath = latest.absolutePath,
                        tierName = wallpaperTier.label,
                        timestamp = System.currentTimeMillis()
                    )
                    wallpaperHistory = listOf(offlineRec) + wallpaperHistory
                    prefs.saveWallpaperHistory(wallpaperHistory)
                }
                showBanner(result.exceptionOrNull()?.message ?: "推送失败，请检查车机 Wi-Fi")
            }
        }
    }

    private fun repushWallpaper(rec: WallpaperRecord) {
        lifecycleScope.launch {
            val res = WallpaperEngine.repushHistoryRecord(
                context = this@MainActivity,
                record = rec,
                ip = targetIp,
                port = selectedModel.defaultPort,
                transport = transport
            )
            if (res.isSuccess) {
                showBanner("已一键重推固定壁纸「${rec.title}」")
            } else {
                showBanner("重推失败：${res.exceptionOrNull()?.message ?: "未连车机 Wi-Fi"}")
            }
        }
    }

    private fun refreshHealthItems() {
        val notifOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true

        val locOk = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val pm = getSystemService(PowerManager::class.java)
        val batteryOk = pm?.isIgnoringBatteryOptimizations(packageName) == true

        healthItems = listOf(
            HealthCheckItem("notif", "通知栏常驻权限", "用于在通知栏直接点击「一键关闭投屏」与查看壁纸上传进度", notifOk),
            HealthCheckItem("loc", "定位权限（GPS 车速）", "自定义仪表读取车速与连接车机热点状态需要", locOk),
            HealthCheckItem("battery", "忽略电池优化（后台保活）", "防止锁屏几分钟后投屏服务被系统清理", batteryOk)
        )
    }

    private fun handleFixHealth(id: String) {
        when (id) {
            "notif" -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
                }
            }
            "loc" -> permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
            "battery" -> {
                runCatching {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:$packageName")
                    }
                    startActivity(intent)
                }.onFailure {
                    startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                }
            }
        }
    }

    private fun resolveDisplayName(uri: Uri): String {
        return runCatching {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(0)?.substringBeforeLast(".")?.take(14)
                } else null
            }
        }.getOrNull() ?: "相册壁纸"
    }

    private fun showBanner(msg: String) {
        bannerMessage = msg
        lifecycleScope.launch {
            delay(3200)
            if (bannerMessage == msg) bannerMessage = null
        }
    }
}
