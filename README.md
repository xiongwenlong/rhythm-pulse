# RhythmPulse - 创新音乐播放器

> 一款基于 Clean Architecture + MVVM 架构的现代 Android 音乐播放器，面向国内用户设计。

![License](https://img.shields.io/badge/license-MIT-blue.svg)
![Language](https://img.shields.io/badge/language-Kotlin-orange.svg)
![Platform](https://img.shields.io/badge/platform-Android-green.svg)
![Architecture](https://img.shields.io/badge/architecture-Clean%20Architecture%20%2B%20MVVM-purple.svg)
![Android CI](https://github.com/xiongwenlong/rhythm-pulse/actions/workflows/android-ci.yml/badge.svg)

---

## 项目特色

### 创新功能

- **双 API 数据源** - 自动切换 iTunes（30秒预览）与 Jamendo（完整播放）
- **本地音乐支持** - 扫描设备本地音乐文件，支持中文歌曲
- **音频波形可视化** - 实时波形动态展示，随音乐节奏变化
- **专辑封面取色** - 提取封面主色调，全局动态主题
- **可拖拽进度条** - 流畅的进度控制体验
- **播放速度调节** - 0.5x ~ 2.0x 自由调速

### 架构设计

- **Clean Architecture** - 四层架构分离，代码清晰可维护
- **MVVM 模式** - 数据驱动 UI，单向数据流
- **响应式编程** - Kotlin Coroutines + Flow 处理异步
- **依赖注入** - Koin 框架实现解耦

### 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Kotlin | 2.2.10 | 主语言 |
| Jetpack Compose | BOM 2026.02.01 | UI 构建 |
| Material3 | - | 设计系统 |
| Media3 ExoPlayer | 1.8.0 | 音频播放与 MediaSession |
| Retrofit | 2.11.0 | 网络请求 |
| Koin | 4.2.2 | 依赖注入 |
| Coil | 2.7.0 | 图片加载 |
| Palette | 1.0.0 | 颜色提取 |
| AGP / Gradle | 9.2.1 / 9.4.1 | 构建工具链 |
| compileSdk / minSdk | 36 / 24 | Android 版本覆盖 |

---

## 应用架构

```
app/
├── domain/                    # 领域层 - 业务模型和用例
│   ├── model/                 # 数据实体
│   │   ├── Track.kt          # 歌曲实体
│   │   └── PlayerState.kt    # 播放器状态
│   └── usecase/              # 业务用例
│       ├── PlayTrackUseCase.kt
│       ├── ControlPlaybackUseCase.kt
│       └── ObservePlayerStateUseCase.kt
│
├── data/                      # 数据层 - 数据获取
│   ├── remote/               # 远程数据源
│   │   ├── MusicApi.kt       # 网络 API 接口
│   │   ├── MusicRemoteDataSource.kt
│   │   └── ApiConfig.kt      # API 配置
│   ├── local/                # 本地数据源
│   │   └── LocalMusicDataSource.kt
│   └── repository/           # 仓库实现
│       └── MusicRepositoryImpl.kt
│
├── presentation/              # 表现层 - UI 界面
│   ├── home/                 # 首页发现页
│   ├── player/               # 全屏播放器
│   ├── playlist/             # 歌单详情页
│   ├── search/               # 搜索页
│   ├── local/                # 本地音乐页
│   ├── settings/             # 设置页
│   ├── queue/                # 播放队列页
│   └── ui/                   # 主界面和导航
│
└── framework/                # 框架层 - 基础设施
    ├── player/               # ExoPlayer 封装
    ├── di/                   # Koin 依赖注入
    └── network/              # Retrofit 网络配置
```

---

## 快速开始

### 环境要求

- Android Studio 最新稳定版（需支持 AGP 9.2）
- JDK 17
- Android SDK 36（compileSdk 36，minSdk 24）
- Gradle 9.4.1（仓库已内置 wrapper，无需手动安装）

### 安装步骤

1. **克隆仓库**
```bash
git clone https://gitee.com/xwl0909/rhythm-pulse.git
cd rhythm-pulse
```

2. **打开项目**
- 使用 Android Studio 打开项目目录
- 等待 Gradle 同步完成

3. **运行应用**
- 连接 Android 设备或启动模拟器
- 点击 Run 按钮或使用快捷键 `Shift+F10`

### 配置 API 密钥（可选）

应用默认使用 iTunes API（30秒预览）。如需完整播放：

1. 访问 [Jamendo.com](https://jamendo.com) 注册账号
2. 创建应用获取 Client ID
3. 在 App 设置页面输入 Client ID

---

## 界面预览

以下截图均在 Pixel 8a（Android 16）实机运行截取。

| 首页发现 | 全屏播放 | 歌单详情 |
|:---:|:---:|:---:|
| <img src="screenshots/01_home.png" width="230" /> | <img src="screenshots/02_player.png" width="230" /> | <img src="screenshots/03_playlist.png" width="230" /> |
| 个性化推荐轮播、为你推荐、热门单曲 | 实时波形、封面取色动态主题、可拖拽进度条 | 渐变色头部、播放全部 / 随机播放 |

| 播放队列 | 搜索 | 设置 |
|:---:|:---:|:---:|
| <img src="screenshots/04_queue.png" width="230" /> | <img src="screenshots/05_search.png" width="230" /> | <img src="screenshots/06_settings.png" width="230" /> |
| 队列展示、拖拽排序、清空队列 | 实时搜索（300ms 防抖）、热门搜索排行 | 双 API 配置、本地音乐扫描 |

---

## 功能清单

### 已实现

- [x] 首页发现页
- [x] 歌单详情页
- [x] 全屏播放器
- [x] 底部迷你播放条
- [x] 播放队列页
- [x] 可拖拽进度条
- [x] 音频波形可视化
- [x] 专辑封面取色动态主题
- [x] iTunes API 在线播放
- [x] Jamendo API 完整播放
- [x] 本地音乐扫描和播放
- [x] 播放速度调节
- [x] 随机/循环播放
- [x] 收藏功能
- [x] 后台播放支持
- [x] 手势交互（滑动切换歌曲）

### 规划中

- [ ] 歌词显示
- [ ] 搜索历史
- [ ] 云同步收藏
- [ ] 深色模式
- [ ] 桌面小部件

---

## 核心设计

### 单向数据流

```
用户操作 → ViewModel → UseCase → Repository → DataSource
                                                        ↓
状态更新 ← ViewModel ← UI State ← Flow 收集 ← 数据变更
```

### 状态管理

```kotlin
sealed class PlayerState {
    object Idle : PlayerState()
    data class Playing(val position: Long, val duration: Long) : PlayerState()
    data class Paused(val position: Long, val duration: Long) : PlayerState()
    data class Loading(val track: Track) : PlayerState()
    data class Error(val message: String) : PlayerState()
}
```

### 依赖注入

```kotlin
// Koin 模块配置
val appModule = module {
    // 网络层
    single { provideOkHttpClient() }
    single { provideRetrofit(get()) }
    
    // 数据源
    single { MusicRemoteDataSource(get(), get(), get()) }
    single { LocalMusicDataSource(get()) }
    
    // 仓库
    single { MusicRepositoryImpl(get(), get()) }
    
    // 用例
    factory { PlayTrackUseCase(get()) }
    factory { ControlPlaybackUseCase(get()) }
    
    // ViewModel
    viewModel { PlayerViewModel(get(), get(), get()) }
}
```

### 波形可视化实现

`WaveformVisualizer`（[FullPlayerScreen.kt](app/src/main/java/com/rhythmpulse/music/presentation/player/FullPlayerScreen.kt)）刻意没有走「音频采样 + FFT」的重方案，原因和做法如下：

- **数据源**：不使用 `Visualizer` API 抓取 PCM 数据，也不做 FFT。理由是该 API 在 Android 9+ 限制前台应用、部分机型需要 `RECORD_AUDIO` 权限，且需要在音频线程持续回调，收益与复杂度不匹配。
- **采样**：波形由 64 个柱子组成，高度由两路正弦叠加合成——基波 `sin(phase + t·2π)` 加三次谐波 `0.3·sin(2.7·phase + t·3π)`，`phase` 沿 X 轴递增，`t` 由 `rememberInfiniteTransition` 每 1 秒推进一轮，暂停时整体幅度缩放到 30%。
- **渲染**：单个 Compose `Canvas` 一次性 drawRoundRect 64 次，进度条左侧用主色、右侧用背景色区分已播放/未播放，没有为每个柱子创建 Composable，避免重组开销；绘制复杂度 O(barCount)，与音频时长无关。
- **取舍**：这是「好看且零成本」的动效，不是音频频谱的忠实还原 —— 若需要真实频谱，规划中的做法是通过 `Visualizer` 输出字节数组后做精简 FFT，再下采样到柱状图。

### 后台播放

- 播放器实例由 Koin 以 `single { ExoPlayerManager(androidContext()) }` 持有，`MusicPlaybackService`（继承 `MediaSessionService`）复用同一 `ExoPlayer` 构建 `MediaSession`，因此 UI 与通知栏操作的是同一个播放器，不存在两份播放状态。
- 清单中已声明 `android:foregroundServiceType="mediaPlayback"`，并申请 `FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_MEDIA_PLAYBACK`、`WAKE_LOCK`、`POST_NOTIFICATIONS` 权限。
- 播放真正开始后（`playTrack` / `playPlaylist` 中 `playWhenReady = true` 之后）才调用 `MusicPlaybackService.start()`，保证服务转前台时 MediaSession 已有内容可展示，避免 `startForegroundService` 无通知导致的崩溃。
- 通知权限在 `MainActivity` 启动时按 Android 13+ 规则动态申请；音频焦点丢失（来电、其他应用播放）时自动暂停，恢复后不会抢回焦点。
- 已知边界：应用被系统回收或用户手动划掉任务后，服务随之销毁，播放终止；未做「播放中常驻通知不可划掉」的特殊处理。

### 错误处理链路

网络异常不会静默失败，链路是：

```
Retrofit/OkHttp 抛异常（超时、断网、HTTP 非 2xx）
  → MusicRemoteDataSource / Repository 内 try-catch，失败降级到本地 mock 数据或向上抛出
  → UseCase 包装为 Result.failure（emit 放在 try/catch 之外，避免下游取消时二次 emit）
  → ViewModel 映射为 UiState.Error
  → 页面渲染错误文案 + 「重试」按钮，可重新触发用例
```

---

## 测试与 CI

- **单元测试**：`app/src/test/` 下共 16 个用例，覆盖 `PlayerState` 的默认值与相等性、单曲/歌单播放入参透传、播放控制透传、状态订阅，以及三个查询用例的成功与失败分支（失败断言 `Result.failure` 而不抛异常）。测试使用手写 Fake 替身，不依赖 Android 运行时与 ExoPlayer。
- **运行方式**：`./gradlew :app:testDebugUnitTest`
- **CI**：[.github/workflows/android-ci.yml](.github/workflows/android-ci.yml) 在 push / PR 时依次执行单元测试与 `assembleDebug`，并归档测试报告与 APK 产物。

---

## 开发规范

### 代码风格

- 遵循 [Kotlin 官方编码规范](https://kotlinlang.org/docs/coding-style.html)
- 使用 `ktlint` 进行代码格式化
- 包名全英文，函数名驼峰命名

### Git 提交规范

```
feat: 新功能
fix: 修复 bug
docs: 文档更新
style: 代码格式
refactor: 重构
test: 测试
chore: 构建/工具
```

### 示例

```
feat: 添加可拖拽进度条功能
fix: 修复播放器暂停后无法恢复的问题
docs: 更新 README 项目说明
```

---

## 贡献指南

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'feat: 添加某个功能'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 创建 Pull Request

分支策略：

- `main` 始终保证可构建、单测通过，只接受 PR 合入，不直接提交
- 新功能走 `feature/<简述>`，缺陷修复走 `fix/<简述>`，文档改动走 `docs/<简述>`
- PR 需通过 CI（单元测试 + `assembleDebug`）才可合入

---

## 已知限制

- **无离线缓存**：在线歌曲不做音频与元数据落盘缓存，断网时只能播放本地音乐；播放列表每次进入页面重新请求。
- **无账号与云同步**：收藏、播放列表只存在本机，没有登录体系，换设备不会同步。
- **强依赖第三方 API**：在线数据来自 iTunes Search API（30 秒预览）与 Jamendo（完整曲目），对方限流、改协议或下架曲目时会直接影响可用性；Jamendo 需要用户自备 Client ID。
- **波形是动效而非真实频谱**：详见上文「波形可视化实现」。
- **仅 16 个领域层单测**：没有 ViewModel 与 Compose UI 测试，也没有截图测试；UI 层改动依赖手动回归。
- **未适配平板与大屏**：布局按手机竖屏设计，横屏与大屏仅保证不崩，未做多栏适配。

---

## 许可证

本项目采用 [MIT License](LICENSE) 授权 - 查看 [LICENSE](LICENSE) 文件了解详情。

---

## 致谢

- [Jetpack Compose](https://developer.android.com/jetpack/compose) - UI 框架
- [Media3](https://developer.android.com/media/platform/media3) - 媒体播放
- [Koin](https://insert-koin.io/) - 依赖注入
- [Retrofit](https://square.github.io/retrofit/) - 网络请求
- [Coil](https://coil-kt.github.io/coil/) - 图片加载
- [Jamendo](https://jamendo.com) - 音乐 API
- [iTunes Search API](https://developer.apple.com/library/archive/documentation/AudioVideo/Conceptual/iTuneSearchAPI/Introduction.html) - 音乐搜索

---

## 联系方式

如有任何问题或建议，欢迎：
- 提交 Issue
- 发送邮件

---

<p align="center">
  <b>Made by 熊文龙</b>
</p>
