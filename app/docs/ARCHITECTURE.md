# RhythmPulse 架构文档

## 1. 项目概述

### 1.1 RhythmPulse (节奏脉冲) 简介

RhythmPulse 是一款基于 Kotlin 和 Jetpack Compose 构建的现代化安卓在线音乐播放器。应用采用 **Material Design 3** 设计语言，以流动的韵律视觉效果和沉浸式的交互体验为核心特色。

### 1.2 设计理念

- **沉浸式体验**：通过动态取色主题、波形可视化和流畅手势操作，打造身临其境地音乐播放体验
- **简洁高效**：以最少的操作步骤完成播放、搜索、队列管理等核心功能
- **响应式架构**：基于 Kotlin Flow 的单向数据流，确保 UI 始终反映最新状态
- **可持续扩展**：遵循 Clean Architecture 分层设计，各层职责清晰、依赖方向明确

### 1.3 目标用户

- 喜欢在线收听音乐的Android用户
- 追求现代化 UI 设计和流畅交互体验的音乐爱好者
- 希望获得播放器可视化效果和动态主题的审美驱动型用户

---

## 2. 技术栈

| 分类 | 技术 | 版本 | 用途 |
|------|------|------|------|
| 语言 | Kotlin | 1.9+ | 主要开发语言 |
| UI 框架 | Jetpack Compose | BOM 2024.01.00 | 声明式 UI 构建 |
| 设计系统 | Material 3 | - | Material Design 3 组件库 |
| 音频播放 | Media3 ExoPlayer | 1.2.1 | 在线音频解码与播放 |
| 媒体会话 | Media3 Session | 1.2.1 | 后台播放、通知控制、蓝牙设备 |
| 网络请求 | Retrofit + OkHttp | 2.9.0 / 4.12.0 | REST API 调用 |
| JSON 解析 | Gson | 2.9.0 | DTO 序列化/反序列化 |
| 依赖注入 | Koin | 3.5.6 | 轻量级 DI 框架 |
| 图片加载 | Coil | 2.5.0 | 异步图片加载与缓存 |
| 动态取色 | Palette | 1.0.0 | 从专辑封面提取主色调 |
| 异步 | Coroutines + Flow | 1.7.3 | 协程与响应式数据流 |
| 数据存储 | DataStore Preferences | 1.0.0 | 轻量级键值存储缓存 |
| 导航 | Navigation Compose | 2.7.6 | 声明式页面路由导航 |
| 构建工具 | Gradle (Kotlin DSL) | - | 项目构建 |

---

## 3. 整洁架构分层 (Clean Architecture)

RhythmPulse 严格遵循整洁架构原则，将代码划分为四个同心层，依赖方向由外向内：

```mermaid
graph TB
    subgraph Presentation Layer [表现层]
        UI[Compose Screens]
        VM[ViewModels]
    end
    subgraph Domain Layer [领域层]
        UC[UseCases]
        REPO[Repository Interfaces]
        MODEL[Domain Models]
    end
    subgraph Data Layer [数据层]
        REPO_IMPL[Repository Impl]
        DS[DataSources]
        API[Retrofit API]
        DTO[DTOs]
    end
    subgraph Framework Layer [框架层]
        SERVICE[MediaSessionService]
        PLAYER[ExoPlayerManager]
        DI[Koin Modules]
    end

    UI --> VM
    VM --> UC
    UC --> REPO
    REPO --> MODEL
    REPO_IMPL --> REPO
    REPO_IMPL --> DS
    DS --> API
    API --> DTO
    REPO_IMPL --> PLAYER
    SERVICE --> PLAYER
    DI --> REPO_IMPL
    DI --> VM

    style Presentation Layer fill:#E3F2FD,stroke:#1565C0
    style Domain Layer fill:#E8F5E9,stroke:#2E7D32
    style Data Layer fill:#FFF3E0,stroke:#EF6C00
    style Framework Layer fill:#F3E5F5,stroke:#7B1FA2
```

### 3.1 Domain Layer（领域层）

领域层是业务逻辑的核心，完全独立于框架和平台。

#### 3.1.1 实体模型 (`domain/model/`)

| 类名 | 说明 | 关键字段 |
|------|------|----------|
| `Track` | 单曲曲目 | id, title, artist, album, duration, audioUrl, coverUrl, lyrics |
| `Playlist` | 播放列表 | id, name, description, tracks, owner |
| `Artist` | 艺术家 | id, name, imageUrl, followers, genres |
| `Album` | 专辑 | id, title, artist, coverUrl, releaseDate, tracks |
| `PlayerState` | 播放器状态 (sealed class) | Idle / Loading / Playing / Paused |
| `HomeData` | 首页聚合数据 | banners, featuredPlaylists, trendingTracks, newReleases, artists |

`PlayerState` 使用 `sealed class` 实现安全的状态穷尽检查：

```kotlin
sealed class PlayerState {
    data object Idle : PlayerState()
    data object Loading : PlayerState()
    data class Playing(val currentTrack: Track, val position: Long, val duration: Long, ...) : PlayerState()
    data class Paused(val currentTrack: Track, val position: Long, val duration: Long, ...) : PlayerState()
}
```

#### 3.1.2 仓库接口 (`domain/repository/`)

- **`MusicRepository`**：音乐数据操作接口
  - `getHomeData()` → `HomeData`
  - `getPlaylist(id)` → `Playlist`
  - `getTrack(id)` → `Track`
  - `searchTracks(query)` → `List<Track>`
  - `getTrendingTracks()` → `List<Track>`
  - `getNewReleases()` → `List<Track>`

- **`PlayerRepository`**：播放器操作接口
  - `playTrack(track)` / `playPlaylist(playlist, startIndex)`
  - `pause()` / `resume()` / `next()` / `previous()`
  - `seekTo(positionMs)` / `setSpeed(speed)`
  - `observePlayerState()` → `Flow<PlayerState>`
  - `observeQueue()` → `Flow<List<Track>>`
  - `addToQueue(track)` / `clearQueue()`

#### 3.1.3 用例 (`domain/usecase/`)

每个 UseCase 封装一个独立的业务操作：

| UseCase | 功能 | 返回类型 |
|---------|------|----------|
| `GetHomeDataUseCase` | 获取首页聚合数据 | `Flow<Result<HomeData>>` |
| `GetPlaylistDetailUseCase` | 获取播放列表详情 | `Flow<Result<Playlist>>` |
| `PlayTrackUseCase` | 播放单曲 | `suspend fun` |
| `PlayPlaylistUseCase` | 播放列表 | `suspend fun` |
| `ControlPlaybackUseCase` | 播放控制（暂停/恢复/上下首/进度/速度） | `suspend fun` |
| `ObservePlayerStateUseCase` | 订阅播放器状态变化 | `Flow<PlayerState>` |
| `SearchTracksUseCase` | 搜索曲目 | `Flow<Result<List<Track>>>` |

### 3.2 Data Layer（数据层）

数据层实现领域层定义的仓库接口，负责数据获取和缓存。

#### 3.2.1 DTO 映射 (`data/remote/dto/`)

网络传输对象 (DTO) 与领域模型分离，通过 `DtoMapper` 进行转换：

| DTO 类 | 对应领域模型 |
|--------|-------------|
| `TrackDto` | `Track` |
| `PlaylistDto` | `Playlist` |
| `ArtistDto` | `Artist` |
| `AlbumDto` | `Album` |
| `HomeResponseDto` | `HomeDomain`（中间结构） |
| `SearchResponseDto` | `List<Track>` |
| `ImageDto`, `OwnerDto`, `FollowersDto`, `TracksContainerDto` | 嵌套 DTO |

#### 3.2.2 Retrofit API 接口 (`data/remote/api/`)

`MusicApi` 定义所有网络端点：

```kotlin
interface MusicApi {
    @GET("v1/home")
    suspend fun getHome(): HomeResponseDto

    @GET("v1/playlists/{id}")
    suspend fun getPlaylist(@Path("id") id: String): PlaylistDto

    @GET("v1/tracks/{id}")
    suspend fun getTrack(@Path("id") id: String): TrackDto

    @GET("v1/search/tracks")
    suspend fun searchTracks(@Query("q") query: String): SearchResponseDto

    @GET("v1/tracks/trending")
    suspend fun getTrendingTracks(): List<TrackDto>

    @GET("v1/albums/new-releases")
    suspend fun getNewReleases(): List<AlbumDto>
}
```

#### 3.2.3 数据源 (`data/`)

- **`MusicRemoteDataSource`**：远程数据源，通过 Retrofit 从 API 获取数据
- **`MusicLocalDataSource`**：本地数据源，基于 DataStore 实现缓存持久化

#### 3.2.4 仓库实现 (`data/repository/`)

- **`MusicRepositoryImpl`**：协调远程和本地数据源
- **`PlayerRepositoryImpl`**：协调 `ExoPlayerManager`，将多个播放器状态通过 `combine` 合并为 `PlayerState`

### 3.3 Framework Layer（框架层）

框架层提供平台相关的具体实现。

#### 3.3.1 播放器管理 (`framework/player/`)

**`ExoPlayerManager`** 封装 Media3 ExoPlayer：
- 管理 ExoPlayer 实例的创建、配置和释放
- 通过 `StateFlow` 暴露播放器状态（`isPlaying`, `currentTrack`, `playbackPosition`, `duration`）
- 实现播放队列管理（`_queue` + `_currentIndex`）
- 自动更新播放位置（500ms 间隔轮询）
- 实现 `Player.Listener` 回调处理播放状态变化

#### 3.3.2 后台服务 (`framework/service/`)

**`MusicPlaybackService`** 继承 `MediaSessionService`：
- 创建 `MediaSession` 处理媒体按钮事件
- 管理 `PlayerNotificationManager` 发送前台通知
- 实现音频焦点管理（`AudioFocusRequest`）
- 处理 `AudioManager.OnAudioFocusChangeListener`（临时丢失自动暂停，恢复自动播放）

#### 3.3.3 依赖注入 (`framework/di/`)

`KoinModules.kt` 定义四大模块：

```mermaid
graph LR
    subgraph Koin Modules
        direction LR
        N[networkModule] --> D[dataModule]
        D --> DO[domainModule]
        DO --> VM[viewModelModule]
    end

    style N fill:#FFCDD2,stroke:#C62828
    style D fill:#FFE0B2,stroke:#EF6C00
    style DO fill:#C8E6C9,stroke:#2E7D32
    style VM fill:#BBDEFB,stroke:#1565C0
```

| 模块 | 生命周期 | 提供 |
|------|----------|------|
| `networkModule` | `single` | OkHttpClient, Retrofit, MusicApi |
| `dataModule` | `single` | DataSources, ExoPlayerManager, Repository 实现 |
| `domainModule` | `factory` | 所有 UseCase |
| `viewModelModule` | `viewModel` | 所有 ViewModel |

### 3.4 Presentation Layer（表现层）

表现层基于 MVVM + Jetpack Compose 实现。

#### 3.4.1 主题系统 (`presentation/theme/`)

- **`Color.kt`**：完整的 Material 3 色彩方案（深色/浅色双主题）
  - 深紫色系主色 (`DarkPrimary = 0xFF9C27B0`)
  - 蓝色辅助色 (`DarkSecondary = 0xFF2979FF`)
  - 品红色强调色 (`DarkTertiary = 0xFFE040FB`)
  - 动态取色占位符 (`DynamicColorPlaceholder`)
  - 渐变背景色 (`DarkGradientStart/End`)

- **`Type.kt`**：完整的 Material 3 字体排版配置
  - 涵盖 display → label 全量文字样式

- **`Theme.kt`**：主题组合
  - `RhythmPulseTheme`：标准主题，支持动态取色 (Android 12+)
  - `RhythmPulseDynamicTheme`：根据专辑封面主色动态调整
  - `GradientBackground`：渐变背景组件

#### 3.4.2 页面与 ViewModel

| 页面 | ViewModel | 核心功能 |
|------|-----------|----------|
| `HomeScreen` | `HomeViewModel` | 首页聚合数据、下拉刷新、Shimmer 加载 |
| `PlaylistScreen` | `PlaylistViewModel` | 歌单详情、批量播放、单曲播放 |
| `FullPlayerScreen` | `PlayerViewModel` | 全屏播放器、波形可视化、动态主题、手势交互 |
| `QueueScreen` | `QueueViewModel` | 播放队列管理、拖拽排序 |
| `SearchScreen` | `SearchViewModel` | 实时搜索、防抖 (300ms)、结果展示 |

#### 3.4.3 可复用组件

| 组件 | 文件 | 说明 |
|------|------|------|
| `MiniPlayerBar` | `presentation/components/MiniPlayerBar.kt` | 迷你播放器栏，支持滑动手势切换曲目 |
| `WaveformVisualizer` | `presentation/player/FullPlayerScreen.kt` | 实时音频波形可视化组件 |
| `DynamicBackground` | `presentation/player/FullPlayerScreen.kt` | 基于取色的动态渐变背景 |
| `AlbumCoverWithRotation` | `presentation/player/FullPlayerScreen.kt` | 旋转唱片封面动画 |
| `BannerCarousel` | `presentation/home/HomeScreen.kt` | 自动轮播 Banner |
| `ShimmerPlaceholder` | `presentation/home/HomeScreen.kt` | Shimmer 加载骨架屏 |
| `TrackItem` | `presentation/home/HomeScreen.kt` | 通用曲目列表项 |
| `PlaylistCard` | `presentation/home/HomeScreen.kt` | 歌单卡片 |
| `AlbumCard` | `presentation/home/HomeScreen.kt` | 专辑卡片 |
| `ArtistItem` | `presentation/home/HomeScreen.kt` | 艺人圆形头像项 |

---

## 4. 核心创新功能

### 4.1 实时音频波形可视化 (WaveformVisualizer)

`WaveformVisualizer` 组件使用 Compose `Canvas` 绘制 64 根波形条：

- **正弦波模拟**：使用 `sin()` + 谐波叠加生成自然波形
- **动态动画**：`infiniteRepeatable` 循环动画驱动波形持续流动
- **进度着色**：已播放部分使用强调色，未播放部分使用半透明白色
- **播放状态感知**：暂停时波形缩小至 30%，恢复播放时平滑过渡

```mermaid
graph LR
    subgraph WaveformVisualizer
        A[正弦波计算] --> B[谐波叠加]
        B --> C[Canvas 绘制]
        C --> D{isPlaying?}
        D -->|Yes| E[正常振幅]
        D -->|No| F[30% 振幅]
    end
```

### 4.2 专辑封面动态取色主题

在 `FullPlayerScreen` 中实现动态取色：

1. **Coil 加载专辑封面** → 获取 Bitmap
2. **Palette 提取主色** → `getDominantColor()` + `getVibrantColor()`
3. **动画过渡** → `animateColorAsState` 实现 600ms 平滑过渡
4. **背景渐变** → `DynamicBackground` 使用提取的颜色构建径向渐变
5. **文字对比** → 根据背景亮度自动调整文字透明度

### 4.3 增强手势交互

- **滑动切换**：`FullPlayerScreen` 支持左右滑动切换曲目（阈值 200px）
- **下拉关闭**：向下滑动 300px 关闭全屏播放器
- **迷你播放器手势**：`MiniPlayerBar` 支持上滑打开播放器、左右滑切换曲目
- **长按菜单**：长按专辑封面显示/隐藏歌词
- **拖拽排序**：队列页支持拖拽排序播放列表
- **下拉刷新**：首页支持下拉刷新，带刷新指示器动画

---

## 5. 数据流架构

### 5.1 单向数据流

```mermaid
graph LR
    UI[Compose UI] -->|用户事件| VM[ViewModel]
    VM -->|调用| UC[UseCase]
    UC -->|调用| REPO[Repository]
    REPO -->|获取数据| DS[DataSource]
    DS -->|网络请求| API[Retrofit API]
    
    API -->|返回数据| DS
    DS -->|DTO → Domain| REPO
    REPO -->|Domain Model| UC
    UC -->|Flow| VM
    VM -->|StateFlow| UI
```

### 5.2 状态管理：StateFlow + MVI 模式

每个 ViewModel 使用 `MutableStateFlow` 暴露不可变 `StateFlow`：

```kotlin
private val _uiState = MutableStateFlow(HomeUiState.Loading)
val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
```

**UI 状态密封接口模式**：

```kotlin
sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val data: HomeData) : HomeUiState
    data class Error(val message: String) : HomeUiState
}
```

UI 通过 `collectAsStateWithLifecycle()` 订阅，利用生命周期感知的 StateFlow 收集自动处理配置变化。

### 5.3 响应式设计

Kotlin Flow 贯穿全栈：

- **数据源层**：Retrofit `suspend` 函数返回数据
- **仓库层**：`PlayerRepositoryImpl` 使用 `combine` 操作符合并多个状态流
- **用例层**：以 `Flow` 形式暴露结果，支持背压和取消
- **ViewModel 层**：以 `StateFlow` 持有 UI 状态
- **UI 层**：以 Compose `State` 消费，自动重组

**播放器状态组合示例**：

```kotlin
private val _playerState = combine(
    exoPlayerManager.isPlaying,
    exoPlayerManager.currentTrack,
    exoPlayerManager.playbackPosition,
    exoPlayerManager.duration
) { isPlaying, currentTrack, position, duration ->
    when {
        currentTrack == null -> PlayerState.Idle
        isPlaying -> PlayerState.Playing(currentTrack, position, duration)
        else -> PlayerState.Paused(currentTrack, position, duration)
    }
}
```

---

## 6. 后台播放

### 6.1 MediaSessionService 架构

```mermaid
graph TB
    subgraph MusicPlaybackService
        direction TB
        MS[MediaSession] -->|连接| EXO[ExoPlayer]
        PN[PlayerNotificationManager] -->|控制| MS
        AF[AudioFocusManager] -->|焦点请求| AM[AudioManager]
        EXO -->|状态变化| PN
        AF -->|焦点变化| EXO
    end

    subgraph Android System
        MEDIA_SESSION[MediaSession System]
        NOTIFICATION[Notification Drawer]
        AUDIO_FOCUS[Audio Focus System]
    end

    MS --> MEDIA_SESSION
    PN --> NOTIFICATION
    AF --> AUDIO_FOCUS
```

**核心组件**：

| 组件 | 职责 |
|------|------|
| `MediaSession` | 处理媒体按钮（耳机、蓝牙、车载系统） |
| `PlayerNotificationManager` | 构建/更新前台播放通知 |
| `AudioFocusRequest` | 请求/放弃音频焦点 |
| `MediaSession.Callback` | 处理外部连接请求 |
| `Player.Listener` | 监听播放状态变化驱动通知更新 |

### 6.2 音频焦点管理

```kotlin
private val audioFocusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
    when (focusChange) {
        AudioManager.AUDIOFOCUS_LOSS -> exoPlayerManager.pause()
        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> exoPlayerManager.pause()
        AudioManager.AUDIOFOCUS_GAIN -> exoPlayerManager.resume()
    }
}
```

### 6.3 前台通知控制

- 通知渠道：`CHANNEL_ID = "rhythmpulse_playback_channel"`
- 前台服务类型：`mediaPlayback`
- 锁屏可见性：`VISIBILITY_PUBLIC`
- 支持媒体控件：播放/暂停/上一首/下一首

### 6.4 服务启动流程

```mermaid
sequenceDiagram
    participant UI as Activity
    participant Svc as MusicPlaybackService
    participant Exo as ExoPlayerManager
    participant Ntf as PlayerNotificationManager

    UI->>Svc: start(context)
    Svc->>Svc: onCreate()
    Svc->>Svc: createNotificationChannel()
    Svc->>Exo: get() from Koin
    Svc->>Svc: createMediaSession()
    Svc->>Ntf: build() with MediaSession + ExoPlayer
    Ntf->>Svc: onNotificationPosted
    Svc->>Svc: startForeground()
```

---

## 7. 依赖注入

### 7.1 Koin 模块划分

```mermaid
graph TD
    subgraph application [RhythmPulseApplication]
        direction LR
        KOIN[startKoin]
    end

    subgraph modules [appModules]
        NM[networkModule]
        DM[dataModule]
        DOM[domainModule]
        VM[viewModelModule]
    end

    KOIN --> NM
    KOIN --> DM
    KOIN --> DOM
    KOIN --> VM

    NM -->|provides| Retrofit
    NM -->|provides| OkHttpClient
    DM -->|provides| DataSources
    DM -->|provides| ExoPlayerManager
    DM -->|provides| Repositories
    DOM -->|provides| UseCases
    VM -->|provides| ViewModels
```

### 7.2 生命周期管理

| 模块 | 声明方式 | 生命周期 | 说明 |
|------|----------|----------|------|
| Network | `single { ... }` | 应用级单例 | Retrofit/OkHttp 全局唯一 |
| Data | `single { ... }` | 应用级单例 | ExoPlayerManager、Repository 实现 |
| Domain | `factory { ... }` | 每次创建 | UseCase 轻量无状态 |
| ViewModel | `viewModel { ... }` | ViewModel 作用域 | 生命周期绑定 ViewModelStore |

### 7.3 依赖注入链

```
Koin AndroidContext
  → MusicLocalDataSource
  → ExoPlayerManager
    → MusicRemoteDataSource → MusicApi → Retrofit → OkHttpClient
    → MusicRepositoryImpl
    → PlayerRepositoryImpl
      → GetHomeDataUseCase
      → PlayTrackUseCase / PlayPlaylistUseCase
      → ControlPlaybackUseCase
      → ObservePlayerStateUseCase
      → SearchTracksUseCase
        → HomeViewModel / PlaylistViewModel / PlayerViewModel / QueueViewModel / SearchViewModel
          → Compose UI (koinViewModel())
```

---

## 8. 目录结构树

```
app/
├── build.gradle.kts                          # 项目构建配置 (Kotlin DSL)
├── src/
│   ├── main/
│   │   ├── AndroidManifest.xml               # 清单文件（权限、Activity、Service）
│   │   ├── java/com/rhythmpulse/music/
│   │   │   ├── RhythmPulseApplication.kt     # Application 入口（Koin 初始化）
│   │   │   │
│   │   │   ├── domain/                       # 领域层
│   │   │   │   ├── model/                    #   业务实体
│   │   │   │   │   ├── Track.kt
│   │   │   │   │   ├── Playlist.kt
│   │   │   │   │   ├── Artist.kt
│   │   │   │   │   ├── Album.kt
│   │   │   │   │   ├── PlayerState.kt
│   │   │   │   │   └── HomeData.kt
│   │   │   │   ├── repository/               #   仓库接口
│   │   │   │   │   ├── MusicRepository.kt
│   │   │   │   │   └── PlayerRepository.kt
│   │   │   │   └── usecase/                  #   用例
│   │   │   │       ├── GetHomeDataUseCase.kt
│   │   │   │       ├── GetPlaylistDetailUseCase.kt
│   │   │   │       ├── PlayTrackUseCase.kt
│   │   │   │       ├── PlayPlaylistUseCase.kt
│   │   │   │       ├── ControlPlaybackUseCase.kt
│   │   │   │       ├── ObservePlayerStateUseCase.kt
│   │   │   │       └── SearchTracksUseCase.kt
│   │   │   │
│   │   │   ├── data/                         # 数据层
│   │   │   │   ├── remote/                   #   远程数据源
│   │   │   │   │   ├── api/
│   │   │   │   │   │   └── MusicApi.kt       #     Retrofit API 接口
│   │   │   │   │   ├── dto/
│   │   │   │   │   │   ├── TrackDto.kt
│   │   │   │   │   │   ├── PlaylistDto.kt
│   │   │   │   │   │   ├── ArtistDto.kt
│   │   │   │   │   │   ├── AlbumDto.kt
│   │   │   │   │   │   ├── HomeResponseDto.kt
│   │   │   │   │   │   ├── SearchResponseDto.kt
│   │   │   │   │   │   ├── TracksContainerDto.kt
│   │   │   │   │   │   ├── OwnerDto.kt
│   │   │   │   │   │   ├── FollowersDto.kt
│   │   │   │   │   │   ├── ImageDto.kt
│   │   │   │   │   │   └── DtoMapper.kt      #     DTO → Domain 映射
│   │   │   │   │   └── MusicRemoteDataSource.kt
│   │   │   │   ├── local/                    #   本地数据源
│   │   │   │   │   └── MusicLocalDataSource.kt
│   │   │   │   └── repository/               #   仓库实现
│   │   │   │       ├── MusicRepositoryImpl.kt
│   │   │   │       └── PlayerRepositoryImpl.kt
│   │   │   │
│   │   │   ├── framework/                    # 框架层
│   │   │   │   ├── player/
│   │   │   │   │   └── ExoPlayerManager.kt   #   ExoPlayer 封装
│   │   │   │   ├── service/
│   │   │   │   │   └── MusicPlaybackService.kt #  后台播放服务
│   │   │   │   └── di/
│   │   │   │       └── KoinModules.kt        #   DI 模块定义
│   │   │   │
│   │   │   └── presentation/                 # 表现层
│   │   │       ├── theme/
│   │   │       │   ├── Color.kt              #   色彩方案
│   │   │       │   ├── Type.kt               #   字体排版
│   │   │       │   └── Theme.kt              #   主题组合
│   │   │       ├── ui/
│   │   │       │   └── MainActivity.kt        #   主 Activity + 导航
│   │   │       ├── home/
│   │   │       │   ├── HomeScreen.kt          #   首页
│   │   │       │   └── HomeViewModel.kt
│   │   │       ├── playlist/
│   │   │       │   ├── PlaylistScreen.kt      #   歌单页
│   │   │       │   └── PlaylistViewModel.kt
│   │   │       ├── player/
│   │   │       │   ├── FullPlayerScreen.kt    #   全屏播放器
│   │   │       │   └── PlayerViewModel.kt
│   │   │       ├── queue/
│   │   │       │   ├── QueueScreen.kt         #   队列页
│   │   │       │   └── QueueViewModel.kt
│   │   │       ├── search/
│   │   │       │   ├── SearchScreen.kt        #   搜索页
│   │   │       │   └── SearchViewModel.kt
│   │   │       └── components/
│   │   │           └── MiniPlayerBar.kt      #   迷你播放器组件
│   │   │
│   │   └── res/                              # 资源文件
│   │       ├── drawable/
│   │       ├── mipmap/
│   │       ├── values/
│   │       └── xml/
│   ├── androidTest/                          # 仪器化测试
│   └── test/                                 # 单元测试
└── docs/
    ├── ARCHITECTURE.md                       # 本文档
    └── SCAFFOLD_GUIDE.md                     # 脚手架指南
```

---

## 附录：架构设计原则

1. **依赖方向**：所有依赖指向内部（Domain Layer），外部层依赖内部层的抽象
2. **接口隔离**：Repository 接口在 Domain 层定义，实现在 Data 层提供
3. **单向数据流**：UI 事件 → ViewModel → UseCase → Repository → DataSource
4. **状态不可变**：所有 UI 状态通过 `sealed class`/`data class` 表达
5. **错误传播**：UseCase 通过 `Result<T>` 类型传播错误
6. **协程优先**：所有异步操作使用 suspend 函数和 Flow
7. **生命周期安全**：ViewModel 使用 `viewModelScope` 管理协程生命周期