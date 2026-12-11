# ViralRank Android 项目（第一版）

这是一个 Android Studio 可打开的 Kotlin + Jetpack Compose 项目。目标交互为上下滑动的视频信息流，数据来自用户指定的 AnyData 榜单接口：

`https://getanydata.com/api/boards/douyin/videos-high-like`

## 当前版本功能
- 请求 AnyData 抖音高点赞率榜单
- 尝试从 JSON 中识别视频标题、作者、播放量、点赞量和原视频链接
- 按识别到的播放量降序排列
- 上下滑动浏览卡片
- 收藏标记（当前仅保存在内存中）
- 点击按钮跳转原视频链接

## 重要说明
1. 该数据源是“高点赞率”榜单，不是抖音全站播放量 TOP 榜。
2. 当前实现展示视频信息卡片，并跳转原视频；接口没有提供可播放媒体地址时，不能在 App 内直接播放视频。
3. AnyData 的 JSON 字段可能调整。若字段结构与当前通用解析规则不同，需要按实际响应调整 `fetchVideos()`。
4. 项目没有内置 API Key。请遵守 AnyData 的服务条款、频率限制及数据使用规则。
5. 这是可继续编译的项目源码包，不是已经签名的 APK。

## 如何生成 APK
1. 安装 Android Studio（建议最新版稳定版）和 Android SDK Platform 35。
2. 解压 ZIP，在 Android Studio 选择 **Open**，打开 `ViralRank` 文件夹。
3. 等待 Gradle Sync 完成；首次构建需要网络下载 Gradle 和依赖。
4. 选择 **Build > Build Bundle(s) / APK(s) > Build APK(s)**。
5. APK 通常生成在 `app/build/outputs/apk/debug/app-debug.apk`。

也可以在项目根目录执行：
`gradlew assembleDebug`（Windows 下使用 `gradlew.bat assembleDebug`；需要先由 Android Studio 初始化/提供 Gradle Wrapper，或使用已安装的 Gradle）。

## 版本
- applicationId: `com.viralrank.app`
- versionName: `0.1.0`
- minSdk: 26


## 不安装 Android Studio：在线编译 APK
项目已附带 GitHub Actions 工作流：`.github/workflows/android.yml`。

1. 登录 GitHub，创建一个新仓库（建议 Private）。
2. 将 ZIP 解压，把 `ViralRank` 文件夹里的所有文件和隐藏目录 `.github` 一起上传到仓库根目录。
   - 注意：`.github` 是隐藏目录，上传时不要漏掉。
3. 打开仓库的 **Actions** 页面。
4. 如果 GitHub 提示启用 Actions，点击启用。
5. 选择 **Build ViralRank APK**，点击 **Run workflow**。
6. 等待任务变成绿色成功状态。
7. 打开该次运行页面底部的 **Artifacts**，下载 `ViralRank-debug-apk`。
8. 解压后得到 `app-debug.apk`，传到 Android 手机上安装。

首次构建会在线下载 Android Gradle Plugin 和 Android SDK 所需组件，耗时可能数分钟。
此 APK 是 debug 测试包；正式公开分发前应配置 release 签名。
