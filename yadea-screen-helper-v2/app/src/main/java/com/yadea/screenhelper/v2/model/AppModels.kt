package com.yadea.screenhelper.v2.model

enum class AppThemeKey(val displayName: String, val subtitle: String, val isLight: Boolean) {
    TITANIUM("极境钛银 · 竞速橙", "哑光碳黑 + 工业红橙", false),
    CERAMIC("晨雾陶瓷 · 户外浅色", "强光防反光 · 清爽高对比", true),
    EMERALD("曜黑翡翠 · 极光绿", "静谧夜骑 · 护眼松墨绿", false),
    GLACIER("冰川极星 · 星际蓝", "北欧冷感 · 极简克制", false)
}

enum class MainTab(val title: String) {
    RIDE("骑行"),
    WALLPAPER("壁纸"),
    STUDIO("工坊"),
    LAB("实验室")
}

enum class CastMode(val title: String) {
    MIRROR("屏幕镜像"),
    DASHBOARD("自制仪表"),
    CARLIFE("手机车联")
}

enum class FillMode(val title: String, val desc: String) {
    CROP("裁剪铺满", "无黑边"),
    FIT("等比留黑", "不变形"),
    STRETCH("拉伸铺满", "全屏填充")
}

enum class WallpaperTier(val label: String, val width: Int, val height: Int) {
    INCH_5("5寸 800×480", 800, 480),
    INCH_6("6寸 1280×640", 1280, 640),
    INCH_7("7寸 1024×600", 1024, 600);

    companion object {
        fun fromModel(model: VehicleModel): WallpaperTier = when {
            model.width >= 1200 -> INCH_6
            model.width == 1024 && model.height == 600 -> INCH_7
            else -> INCH_5
        }
    }
}

data class VehicleModel(
    val id: String,
    val name: String,
    val brand: String,
    val width: Int,
    val height: Int,
    val castHeight: Int,
    val defaultIp: String,
    val defaultPort: Int,
    val protocolName: String,
    val isYadea: Boolean,
    val tip: String
)

object SupportedModels {
    val all: List<VehicleModel> = listOf(
        VehicleModel("yd5", "雅迪 5 寸", "YADEA", 800, 480, 400, "192.168.7.1", 8888, "雅迪原生通道", true, "连上车机热点 AP YD…… 后即可直接推壁纸或投屏"),
        VehicleModel("yd6", "雅迪 6 寸", "YADEA", 1280, 640, 640, "192.168.7.1", 8888, "雅迪原生通道", true, "支持 1280×640 宽屏自动协商"),
        VehicleModel("yd7", "雅迪 7 寸", "YADEA", 1024, 600, 600, "192.168.7.1", 8888, "雅迪原生通道", true, "支持 1024×600 大屏原生比例"),
        VehicleModel("nb43", "九号 4.3 寸", "NINEBOT", 480, 272, 272, "192.168.169.1", 5012, "JPEG/RTP", false, "固定画布 480×272，请先在系统连接仪表热点"),
        VehicleModel("nb5", "九号 5 寸", "NINEBOT", 848, 480, 480, "192.168.1.1", 5012, "H.264/RTP", false, "需保持九号出行后台运行"),
        VehicleModel("nb7", "九号 7 寸", "NINEBOT", 1024, 600, 600, "192.168.1.1", 5012, "H.264+KCP", false, "需保持九号出行后台维持 KCP 心跳"),
        VehicleModel("zh62", "极核 6.2 寸", "ZEEHO", 1024, 480, 480, "192.168.0.1", 10930, "PXC 通道", false, "加入极核热点并在仪表进入投屏页"),
        VehicleModel("tl43", "台铃 4.3 寸", "TAILG", 480, 272, 272, "192.168.1.1", 10930, "PXC (TL-DASH-V2)", false, "仅适用于 TL-DASH-V2 仪表"),
        VehicleModel("cf62", "春风 6.2 寸", "CFMOTO", 1024, 512, 512, "192.168.0.1", 10930, "PXC 通道", false, "打开春风仪表投屏后启动")
    )

    fun byId(id: String): VehicleModel = all.firstOrNull { it.id == id } ?: all.first()
}

data class WallpaperRecord(
    val id: String,
    val title: String,
    val filePath: String,
    val tierName: String,
    val timestamp: Long,
    val pinned: Boolean = false
)

data class HealthCheckItem(
    val id: String,
    val title: String,
    val description: String,
    val granted: Boolean
)
