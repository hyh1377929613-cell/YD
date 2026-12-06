# 两轮屏幕助手 v2.2（Kotlin + Jetpack Compose 原生重构版）

面向两轮电动车智能仪表的现代 Android 客户端，重点优化了**高频更换固定壁纸**与**全局一键关闭投屏**体验，内置 4 套工业级车机配色（含户外正午强光防反光浅色主题）。

## 核心功能
- **四重「一键关闭投屏」**：App 内跨 4 个 Tab 顶部常驻红色一键关闭条 + 首页双键驾驶栏 + 系统通知栏停止键 + Android 下拉控制中心快捷磁贴（`QuickStopTileService`）。
- **高频「固定壁纸」极速流**：首页快捷壁纸秒换栏 + 第 2 个 Tab 相册直选与 5/6/7 寸（`800×480` / `1280×640` / `1024×600`）实时裁切缩放 + 推送前自动关闭投屏防抢画面 + 历史壁纸置顶收藏一键重推。
- **4 套车控配色一键热切换**：极境钛银 · 竞速橙 / 晨雾陶瓷 · 户外浅色 / 曜黑翡翠 · 极光绿 / 冰川极星 · 星际蓝。
- **独立可插拔协议编解码层**：`app/src/main/java/com/yadea/screenhelper/v2/protocol/YadeaPacketCodec.kt` 单文件隔离二进制封包与 CRC16 校验，方便针对具体雅迪车型固件微调帧头而不改 UI。

## 零配置云端打包 APK（推荐 · 本机无需装 Android Studio）
1. 在 GitHub 新建一个私有或公开仓库（例如 `yadea-screen-helper-v2`）。
2. 将本目录 `yadea-screen-helper-v2` 内的所有文件上传/推送到仓库的 `main` 分支（确保包含 `.github/workflows/build-apk.yml`）。
3. 打开仓库顶部的 **Actions** → 点击 **Build Android APK**，等待约 2~3 分钟编译完成。
4. 在页面底部 **Artifacts** 直接下载 `yadea-screen-helper-v2-release-apk.zip`，解压后把 `.apk` 发到手机安装即可。

## 本地编译（若本机已装 Android Studio）
用 Android Studio 直接打开本目录，点击菜单栏 `Build → Build Bundle(s) / APK(s) → Build APK(s)` 即可在 `app/build/outputs/apk/debug/` 拿到安装包。
