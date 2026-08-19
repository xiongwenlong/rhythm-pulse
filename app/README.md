# 🎵 RhythmPulse（节奏脉冲）

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-blue.svg)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.01-brightgreen.svg)](https://developer.android.com/jetpack/compose)
[![Media3](https://img.shields.io/badge/Media3-1.2.1-orange.svg)](https://developer.android.com/media/platform)
[![Koin](https://img.shields.io/badge/Koin-3.5.6-purple.svg)](https://insert-koin.io/)
[![minSdk](https://img.shields.io/badge/minSdk-24-green.svg)](https://developer.android.com/about/versions)

> 面向国内用户的创新在线音乐播放器，采用 Clean Architecture + MVVM 架构

---

## ✨ 创新亮点

| 特性 | 描述 |
|------|------|
| 🌊 **实时音频波形可视化** | 基于 Canvas 的 64 根动态波形柱条，实时响应播放状态 |
| 🎨 **专辑封面取色动态主题** | 使用 Palette API 从封面提取主色调，全局动态切换主题色 |
| 👆 **增强手势交互** | 滑动切歌、长按菜单、拖拽排序、垂直滑动关闭播放器 |
| 🎵 **后台音频播放** | MediaSessionService 实现前台服务，支持锁屏控制 |
| 📱 **Material3 设计** | 全新 Material You 设计语言，支持动态取色 |

---

## 🏗️ 架构设计

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                        │
│  (MVVM + Jetpack Compose + Material3)                        │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌────────────────┐  │
│  │  Home    │ │ Playlist │ │  Player  │ │ Queue / Search │  │
│  │  Screen  │ │  Screen │ │  Screen  │ │    Screen      │  │
│  └──────────┘ └──────────┘ └──────────┘ └────────────────┘  │
│         ↑ ViewModel          ↑ StateFlow                      │
├─────────────────────────────────────────────────────────────┤
│                     Domain Layer                              │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  UseCases: GetHomeData / PlayTrack / SearchTracks   │    │
│  └─────────────────────────────────────────────────────┘    │
│         ↑ Repository Interface                                │
├─────────────────────────────────────────────────────────────┤
│                      Data Layer                               │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐    │
│  │  Remote   │  │  Local   │  │ Repository│  │   DTOs   │    │
│  │  DataSrc  │  │  DataSrc │  │   Impl   │  │          │    │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘    │
│         ↑ Retrofit / OkHttp    ↑ ExoPlayer                    │
├─────────────────────────────────────────────────────────────┤
│                    Framework Layer                            │
│  ┌──────────────────┐  ┌──────────┐  ┌──────────────────┐   │
│  │ MediaSessionSvc  │  │  Koin DI  │  │  ExoPlayerManager│   │
│  └──────────────────┘  └──────────┘  └──────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

---

## 📁 项目结构

```
app/
├── src/main/
│   ├── java/com/rhythmpulse/music/
│   │   ├── domain/                          # 领域层
│   │   │   ├── model/                       # 实体模型
│   │   │   │   ├── Track.kt
│   │   │   │   ├── Playlist.kt
│   │   │   │   ├── Artist.kt
│   │   │   │   ├── Album.kt
│   │   │   │   ├── PlayerState.kt
│   │   │   │   └── HomeData.kt
│   │   │   ├── repository/                  # 仓库接口
│   │   │   │   ├── MusicRepository.kt
│   │   │   │   └── PlayerRepository.kt
│   │   │   └── usecase/                     # 用例
│   │   │       ├── GetHomeDataUseCase.kt
│   │   │       ├── PlayTrackUseCase.kt
│   │   │       ├── ControlPlaybackUseCase.kt
│   │   │       └── ...
│   │   ├── data/                            # 数据层
│   │   │   ├── remote/                      # 远程数据源
│   │   │   │   ├── api/MusicApi.kt
│   │   │   │   └── dto/                     # 数据传输对象
│   │   │   ├── local/                       # 本地数据源
│   │   │   └── repository/                  # 仓库实现
│   │   ├── framework/                       # 框架层
│   │   │   ├── service/MusicPlaybackService.kt
│   │   │   ├── player/ExoPlayerManager.kt
│   │   │   └── di/KoinModules.kt
│   │   └── presentation/                    # 表现层
│   │       ├── theme/                       # 主题配置
│   │       ├── home/                        # 首页
│   │       ├── playlist/                    # 歌单页
│   │       ├── player/                       # 播放页
│   │       ├── queue/                        # 队列页
│   │       ├── search/                       # 搜索页
│   │       └── components/                  # 通用组件
│   ├── res/                                 # 资源文件
│   │   ├── values/strings.xml              # 中文字符串
│   │   ├── values/themes.xml              # 主题定义
│   │   └── values/colors.xml              # 颜色资源
│   └── AndroidManifest.xml
├── docs/
│   ├── ARCHITECTURE.md                     # 架构说明文档
│   └── SCAFFOLD_GUIDE.md                   # 脚手架指南
└── build.gradle.kts
```

---

## 🛠️ 技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| 语言 | Kotlin | 1.9+ |
| UI框架 | Jetpack Compose | 2024.01 |
| 设计系统 | Material Design 3 | - |
| 音频播放 | Media3 ExoPlayer | 1.2.1 |
| 网络请求 | Retrofit + OkHttp | 2.9.0 / 4.12.0 |
| 依赖注入 | Koin | 3.5.6 |
| 图片加载 | Coil | 2.5.0 |
| 异步 | Kotlin Coroutines + Flow | 1.7.3 |
| 动态主题 | Palette API | 1.0.0 |
| 最低SDK | Android | API 24 |

---

## 📱 功能页面

### 1. 首页发现页
- 🎯 个性化推荐 Banner 轮播
- 📊 热门单曲、最新发行、热门艺人
- ⬇️ 下拉刷新 + Shimmer 加载效果

### 2. 歌单详情页
- 🎨 渐变色头部背景
- 🎵 播放全部 / 随机播放
- ▶️ 当前播放指示动画

### 3. 全屏播放页
- 🌊 **实时波形可视化**（创新）
- 🎨 **动态主题取色**（创新）
- 👆 **增强手势控制**（创新）
- 🔄 专辑封面旋转动画
- 🎚️ 播放速度调节

### 4. 底部迷你播放条
- ▶️ 播放/暂停控制
- 📊 进度条显示
- 🎵 迷你波形指示器
- 👆 手势展开/切歌

### 5. 播放队列页
- ⏱️ 当前播放突出显示
- 📋 队列列表管理
- 🗑️ 移除/清空操作
- ➕ 添加到队列

### 6. 搜索页面
- 🔍 实时搜索（300ms 防抖）
- 📝 最近搜索历史
- 🔥 热门搜索排行
- 📊 搜索结果展示

---

## 🚀 快速开始

### 环境要求
- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17
- Android SDK 34
- minSdk 24

### 构建步骤

```bash
# 1. 克隆项目
git clone <repository-url>
cd RhythmPulse

# 2. 在 Android Studio 中打开项目
# File → Open → 选择项目目录

# 3. 等待 Gradle 同步完成
# (首次同步可能需要几分钟)

# 4. 连接设备或启动模拟器
# (推荐 API 34+ 设备以获得最佳体验)

# 5. 运行项目
# Run → Run 'app'
```

### 配置 API 接口

在 `KoinModules.kt` 中修改 BASE_URL：

```kotlin
private const val BASE_URL = "https://api.your-music-service.com/"
```

---

## 📖 详细文档

- [架构说明文档](docs/ARCHITECTURE.md)
- [脚手架使用指南](docs/SCAFFOLD_GUIDE.md)

---

## 🎨 设计说明

### 创新功能实现

#### 1. 实时音频波形可视化
```kotlin
// FullPlayerScreen.kt 中的 WaveformVisualizer
@Composable
fun WaveformVisualizer(
    progress: Float,      // 播放进度 0f-1f
    isPlaying: Boolean,   // 是否正在播放
    color: Color          // 动态主题色
) {
    Canvas {
        // 绘制 64 根波形柱
        // 已播放部分使用主题色
        // 未播放部分使用半透明白色
        // 动画高度使用正弦波 + 谐波
    }
}
```

#### 2. 专辑封面动态取色
```kotlin
// DynamicBackground.kt
val bitmap = Coil.load(context, coverUrl).execute().bitmap
val palette = Palette.from(bitmap).generate()
val dominantColor = palette.dominantSwatch?.rgb

// 动态生成 Material3 ColorScheme
val dynamicColorScheme = dynamicLightColorScheme(Color(dominantColor))
```

#### 3. 增强手势交互
```kotlin
// FullPlayerScreen.kt 手势处理
Modifier.pointerInput {
    detectDragGestures { change, dragAmount ->
        when {
            // 左右滑动切歌
            abs(dragAmount.x) > 100 → onSwipeHorizontal()
            // 垂直下滑关闭
            dragAmount.y > 150 → onDismiss()
        }
    }
}
```

---

## 📄 许可证

本项目仅供学习和作品集展示使用。

---

## 👨‍💻 开发者

RhythmPulse - 创新音乐播放器

---

## 🔗 相关链接

- [Jetpack Compose 文档](https://developer.android.com/jetpack/compose)
- [Media3 文档](https://developer.android.com/media/platform)
- [Material3 规范](https://m3.material.io/)
- [Koin 文档](https://insert-koin.io/docs/)
