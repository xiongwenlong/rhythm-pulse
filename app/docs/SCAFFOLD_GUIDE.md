# RhythmPulse 脚手架代码说明文档

## 1. 快速开始

### 1.1 环境要求

| 工具 | 最低版本 | 推荐版本 |
|------|----------|----------|
| Android Studio | Hedgehog (2023.1.1) | Iguana (2023.2) 或更新 |
| JDK | 17 | 17 (Android Studio 自带) |
| Kotlin | 1.9+ | 与 Gradle 插件一致 |
| Gradle | 8.5+ | 8.7 |
| compileSdk | 36 | 36 |
| minSdk | 24 | 24 (Android 7.0) |
| targetSdk | 36 | 36 |
| Gradle JDK | 17 | 17 |

### 1.2 项目导入步骤

1. **克隆项目**：
   ```bash
   git clone <repository-url>
   cd app
   ```

2. **打开项目**：
   - 启动 Android Studio
   - 选择 `File → Open`
   - 选中项目根目录 `app/`
   - 等待 Gradle Sync 完成（首次可能需要数分钟）

3. **配置 API 端点**：
   - 打开 `framework/di/KoinModules.kt`
   - 修改 `BASE_URL` 常量为实际 API 地址：
     ```kotlin
     private const val BASE_URL = "https://api.your-server.com/"
     ```

4. **配置签名**（仅发布构建需要）：
   - 在项目根目录创建 `keystore.properties`
   - 在 `build.gradle.kts` 中引用签名配置

### 1.3 构建和运行

#### Debug 构建

```bash
# 命令行
./gradlew assembleDebug

# 安装到连接的设备
./gradlew installDebug
```

#### 在 Android Studio 中运行

1. 选择运行配置 `app`
2. 选择目标设备（模拟器或物理设备，需 API 24+）
3. 点击 `Run` (▶) 按钮
4. 首次运行会自动创建 `ExoPlayerManager` 等单例组件

#### 构建变体

| 变体 | 用途 | 特点 |
|------|------|------|
| `debug` | 开发调试 | 包含调试信息、日志、未混淆代码 |
| `release` | 正式发布 | 代码混淆（当前未启用）、资源压缩 |

---

## 2. 模块说明

### 2.1 包结构与职责

```mermaid
graph TB
    subgraph "com.rhythmpulse.music"
        direction TB

        APP[RhythmPulseApplication]

        subgraph domain [领域层]
            MODEL[model/]
            REPO[repository/]
            UC[usecase/]
        end

        subgraph data [数据层]
            REMOTE[remote/]
            LOCAL[local/]
            DATA_REPO[repository/]
        end

        subgraph framework [框架层]
            PLAYER[player/]
            SERVICE[service/]
            DI[di/]
        end

        subgraph presentation [表现层]
            THEME[theme/]
            UI[ui/]
            HOME[home/]
            PLAYLIST[playlist/]
            PLAYER_UI[player/]
            QUEUE[queue/]
            SEARCH[search/]
            COMPONENTS[components/]
        end
    end

    APP --> DI
    DI --> domain
    DI --> data
    DI --> framework
    DI --> presentation

    UC --> REPO
    REPO --> MODEL
    DATA_REPO --> REPO
    DATA_REPO --> REMOTE
    DATA_REPO --> LOCAL
    DATA_REPO --> PLAYER
    SERVICE --> PLAYER
    UI --> HOME
    UI --> PLAYLIST
    UI --> PLAYER_UI
    UI --> QUEUE
    UI --> SEARCH
    HOME --> THEME
    PLAYLIST --> THEME
    PLAYER_UI --> THEME
    PLAYER_UI --> COMPONENTS

    style domain fill:#E8F5E9,stroke:#2E7D32
    style data fill:#FFF3E0,stroke:#EF6C00
    style framework fill:#F3E5F5,stroke:#7B1FA2
    style presentation fill:#E3F2FD,stroke:#1565C0
```

### 2.2 关键类说明

#### 2.2.1 入口与初始化

| 类 | 文件路径 | 职责 |
|----|----------|------|
| `RhythmPulseApplication` | `RhythmPulseApplication.kt` | Application 子类，在 `onCreate()` 中初始化 Koin DI 容器 |
| `MainActivity` | `presentation/ui/MainActivity.kt` | 主 Activity，承载 Compose 界面、导航和迷你播放器 |

#### 2.2.2 领域层核心

| 类 | 文件路径 | 职责 |
|----|----------|------|
| `Track` | `domain/model/Track.kt` | 单曲数据类，包含播放 URL 和封面 |
| `PlayerState` | `domain/model/PlayerState.kt` | 播放器状态密封类，UI 通过它渲染不同界面 |
| `GetHomeDataUseCase` | `domain/usecase/GetHomeDataUseCase.kt` | 获取首页聚合数据的用例 |
| `ControlPlaybackUseCase` | `domain/usecase/ControlPlaybackUseCase.kt` | 封装所有播放控制操作 |
| `ObservePlayerStateUseCase` | `domain/usecase/ObservePlayerStateUseCase.kt` | 暴露播放器状态流供 UI 订阅 |

#### 2.2.3 数据层核心

| 类 | 文件路径 | 职责 |
|----|----------|------|
| `MusicApi` | `data/remote/api/MusicApi.kt` | Retrofit 接口，定义所有 HTTP 端点 |
| `MusicRemoteDataSource` | `data/remote/MusicRemoteDataSource.kt` | 调用 API 并将 DTO 转换为领域模型 |
| `DtoMapper` | `data/remote/dto/DtoMapper.kt` | 扩展函数集合：`TrackDto.toDomain()` 等 |
| `MusicRepositoryImpl` | `data/repository/MusicRepositoryImpl.kt` | 实现 `MusicRepository`，协调远程/本地数据源 |
| `PlayerRepositoryImpl` | `data/repository/PlayerRepositoryImpl.kt` | 实现 `PlayerRepository`，通过 `combine` 合并多个状态流 |
| `MusicLocalDataSource` | `data/local/MusicLocalDataSource.kt` | DataStore 缓存管理 |

#### 2.2.4 框架层核心

| 类 | 文件路径 | 职责 |
|----|----------|------|
| `ExoPlayerManager` | `framework/player/ExoPlayerManager.kt` | 封装 ExoPlayer，管理播放队列、位置更新、状态流 |
| `MusicPlaybackService` | `framework/service/MusicPlaybackService.kt` | `MediaSessionService` 子类，处理后台播放和音频焦点 |
| `KoinModules` | `framework/di/KoinModules.kt` | 定义 `networkModule`、`dataModule`、`domainModule`、`viewModelModule` |

#### 2.2.5 表现层核心

| 类 | 文件路径 | 职责 |
|----|----------|------|
| `RhythmPulseTheme` | `presentation/theme/Theme.kt` | Material 3 主题 Composable |
| `HomeScreen` / `HomeViewModel` | `presentation/home/` | 首页 UI 和逻辑 |
| `FullPlayerScreen` / `PlayerViewModel` | `presentation/player/` | 全屏播放器 UI 和逻辑 |
| `MiniPlayerBar` | `presentation/components/MiniPlayerBar.kt` | 迷你播放器组件（带手势和波形动画） |
| `WaveformVisualizer` | `presentation/player/FullPlayerScreen.kt` | 波形可视化 Canvas 组件 |
| `DynamicBackground` | `presentation/player/FullPlayerScreen.kt` | 径向渐变背景组件 |

---

## 3. 核心组件使用

### 3.1 ViewModel 使用模式

#### 3.1.1 创建 ViewModel

```kotlin
// 1. 定义 UI 状态（推荐使用 sealed interface）
sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val data: DetailData) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

// 2. 创建 ViewModel
class DetailViewModel(
    private val getDetailUseCase: GetDetailUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadData(id: String) {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            getDetailUseCase(id).collect { result ->
                result.onSuccess { data ->
                    _uiState.value = DetailUiState.Success(data)
                }.onFailure { throwable ->
                    _uiState.value = DetailUiState.Error(
                        throwable.message ?: "未知错误"
                    )
                }
            }
        }
    }
}
```

#### 3.1.2 在 Composable 中使用

```kotlin
@Composable
fun DetailScreen(id: String) {
    val viewModel: DetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(id) {
        viewModel.loadData(id)
    }

    when (uiState) {
        DetailUiState.Loading -> LoadingIndicator()
        is DetailUiState.Success -> Content((uiState as DetailUiState.Success).data)
        is DetailUiState.Error -> ErrorView((uiState as DetailUiState.Error).message)
    }
}
```

#### 3.1.3 关键要点

- 使用 `koinViewModel()` 获取实例，自动注入依赖
- 使用 `collectAsStateWithLifecycle()` 订阅，生命周期安全
- 使用 `viewModelScope.launch` 管理协程生命周期
- UI 状态使用 `sealed interface` + `data class` 模式

### 3.2 UseCase 调用方式

#### 3.2.1 创建新的 UseCase

```kotlin
class GetArtistDetailUseCase(
    private val musicRepository: MusicRepository
) {
    operator fun invoke(artistId: String): Flow<Result<ArtistDetail>> = flow {
        try {
            val detail = musicRepository.getArtistDetail(artistId)
            emit(Result.success(detail))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
```

#### 3.2.2 注册到 Koin

```kotlin
// 在 KoinModules.kt 的 domainModule 中添加
val domainModule = module {
    // ... 现有 useCases
    factory { GetArtistDetailUseCase(get()) }
}
```

#### 3.2.3 在 ViewModel 中使用

```kotlin
class ArtistViewModel(
    private val getArtistDetailUseCase: GetArtistDetailUseCase
) : ViewModel() {
    fun loadArtist(id: String) {
        viewModelScope.launch {
            getArtistDetailUseCase(id).collect { result ->
                // 处理结果
            }
        }
    }
}
```

### 3.3 Repository 实现要点

#### 3.3.1 添加数据方法

```kotlin
// 1. 在接口中定义（domain/repository/）
interface MusicRepository {
    suspend fun getArtistDetail(id: String): ArtistDetail
}

// 2. 在 RemoteDataSource 中实现
class MusicRemoteDataSource(private val musicApi: MusicApi) {
    suspend fun getArtistDetail(id: String): ArtistDetail {
        return musicApi.getArtistDetail(id).toDomain()
    }
}

// 3. 在 Repository 实现中调用
class MusicRepositoryImpl(
    private val remoteDataSource: MusicRemoteDataSource,
    private val localDataSource: MusicLocalDataSource
) : MusicRepository {
    override suspend fun getArtistDetail(id: String): ArtistDetail {
        return remoteDataSource.getArtistDetail(id)
    }
}
```

#### 3.3.2 PlayerRepository 模式

`PlayerRepositoryImpl` 是特殊的仓库实现，它不直接管理播放，而是通过 `combine` 合并 `ExoPlayerManager` 的多个状态流：

```kotlin
private val _playerState = combine(
    exoPlayerManager.isPlaying,
    exoPlayerManager.currentTrack,
    exoPlayerManager.playbackPosition,
    exoPlayerManager.duration
) { isPlaying, currentTrack, position, duration ->
    // 转换为 PlayerState 密封类
}
```

### 3.4 MediaSessionService 配置

#### 3.4.1 注册 Service

在 `AndroidManifest.xml` 中已配置：

```xml
<service
    android:name=".framework.service.MusicPlaybackService"
    android:exported="true"
    android:foregroundServiceType="mediaPlayback">
    <intent-filter>
        <action android:name="androidx.media3.session.MediaSessionService" />
    </intent-filter>
</service>
```

#### 3.4.2 启动服务

```kotlin
// 在播放开始时调用
MusicPlaybackService.start(context)
```

#### 3.4.3 配置媒体通知

如需自定义通知样式，修改 `MusicPlaybackService.createPlayerNotificationManager()`：

```kotlin
playerNotificationManager = PlayerNotificationManager.Builder(
    this, NOTIFICATION_ID, CHANNEL_ID
)
    .setMediaSession(mediaSession)
    .setPlayer(exoPlayerManager.getPlayer())
    .setNotificationListener(...)
    .build()
```

#### 3.4.4 权限要求

```xml
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

---

## 4. UI 组件

### 4.1 主题系统

#### 4.1.1 使用标准主题

```kotlin
@Composable
fun MyScreen(content: @Composable () -> Unit) {
    RhythmPulseTheme {
        // 你的页面内容
    }
}
```

#### 4.1.2 使用动态取色主题

```kotlin
@Composable
fun DynamicThemeScreen(dominantColor: Color?) {
    RhythmPulseDynamicTheme(dominantColor = dominantColor) {
        // 主题色会根据 dominantColor 调整
    }
}
```

#### 4.1.3 颜色使用

```kotlin
MaterialTheme.colorScheme.primary          // 主色
MaterialTheme.colorScheme.onPrimary        // 主色上的文字
MaterialTheme.colorScheme.surface          // 背景表面
MaterialTheme.colorScheme.onSurface        // 表面文字
MaterialTheme.colorScheme.primaryContainer // 主色容器
```

#### 4.1.4 深色/浅色模式

主题会自动响应系统设置（`isSystemInDarkTheme()`）。如需强制切换：

```kotlin
RhythmPulseTheme(darkTheme = true, dynamicColor = false) {
    // 强制深色模式，禁用动态取色
}
```

### 4.2 导航实现

#### 4.2.1 路由定义

在 `presentation/ui/MainActivity.kt` 中定义：

```kotlin
sealed class Routes(val route: String) {
    data object Home : Routes("home")
    data object Playlist : Routes("playlist/{playlistId}") {
        fun createRoute(playlistId: String) = "playlist/$playlistId"
    }
    data object Player : Routes("player/{trackId}") {
        fun createRoute(trackId: String) = "player/$trackId"
    }
    data object Queue : Routes("queue")
    data object Search : Routes("search")
}
```

#### 4.2.2 底部导航项

```kotlin
val bottomNavItems = listOf(
    BottomNavItem(route = Routes.Home.route, icon = Icons.Default.Home, label = "首页", routes = Routes.Home),
    BottomNavItem(route = Routes.Search.route, icon = Icons.Default.Search, label = "搜索", routes = Routes.Search),
    BottomNavItem(route = Routes.Queue.route, icon = Icons.Default.QueueMusic, label = "队列", routes = Routes.Queue),
    BottomNavItem(route = Routes.Playlist.route, icon = Icons.Default.LibraryMusic, label = "收藏", routes = Routes.Playlist)
)
```

#### 4.2.3 添加新路由

```kotlin
// 1. 在 Routes 中添加
data object Profile : Routes("profile")

// 2. 在 NavHost 中添加
NavHost(navController, startDestination = Routes.Home.route) {
    // ... 现有路由
    composable(Routes.Profile.route) {
        ProfileScreen()
    }
}
```

### 4.3 自定义组件

#### 4.3.1 波形可视化 (WaveformVisualizer)

```kotlin
@Composable
fun WaveformVisualizer(
    isPlaying: Boolean,      // 播放状态
    progress: Float,        // 进度 (0f ~ 1f)
    progressColor: Color,   // 已播放部分颜色
    backgroundColor: Color, // 未播放部分颜色
    barCount: Int = 64      // 波形条数量
)

// 使用示例
WaveformVisualizer(
    isPlaying = isPlaying,
    progress = position.toFloat() / duration.toFloat(),
    progressColor = accentColor,
    backgroundColor = Color.White.copy(alpha = 0.15f),
    modifier = Modifier.fillMaxWidth().height(60.dp)
)
```

#### 4.3.2 迷你播放器 (MiniPlayerBar)

```kotlin
@Composable
fun MiniPlayerBar(
    track: Track?,
    playerState: PlayerState,
    onClick: () -> Unit,        // 点击回调（打开全屏播放器）
    onPlayPause: () -> Unit,    // 播放/暂停回调
    onNext: () -> Unit,         // 下一首（可选）
    onPrevious: () -> Unit,     // 上一首（可选）
    modifier: Modifier = Modifier
)

// 特性：
// - 拖拽手势（上滑打开播放器、左右滑切换曲目）
// - 波形指示器动画
// - 进度条同步
// - 封面模糊遮罩
```

#### 4.3.3 动态背景 (DynamicBackground)

```kotlin
@Composable
fun DynamicBackground(
    startColor: Color,   // 起始颜色（通常是 Palette 主色）
    endColor: Color,     // 结束颜色（通常是 Palette 活力色）
    modifier: Modifier = Modifier
)

// 使用示例（配合 Palette）
LaunchedEffect(track?.coverUrl) {
    val bitmap = loadBitmap(track!!.coverUrl)
    val palette = Palette.from(bitmap).generate()
    dominantColor = palette.getDominantColor(Color(0xFF9C27B0))
    vibrantColor = palette.getVibrantColor(dominantColor!!.copy(alpha = 0.6f))
}

DynamicBackground(
    startColor = dominantColor ?: Color(0xFF121212),
    endColor = vibrantColor ?: Color(0xFFE040FB),
    modifier = Modifier.fillMaxSize()
)
```

#### 4.3.4 Shimmer 加载骨架屏

```kotlin
// 在 HomeScreen 中已实现
@Composable
private fun ShimmerPlaceholder(height: Dp, width: Dp, shape: Shape)

// 或直接使用 ShimmerLoadingContent()
@Composable
private fun ShimmerLoadingContent()
```

---

## 5. 扩展指南

### 5.1 添加新的 API 接口

**场景**：添加「获取艺人详情」接口

**步骤 1**：在 `MusicApi` 中添加端点

```kotlin
// data/remote/api/MusicApi.kt
interface MusicApi {
    // ... 现有接口
    @GET("v1/artists/{id}")
    suspend fun getArtistDetail(@Path("id") id: String): ArtistDetailDto
}
```

**步骤 2**：创建 DTO 类

```kotlin
// data/remote/dto/ArtistDetailDto.kt
data class ArtistDetailDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("images") val images: List<ImageDto> = emptyList(),
    @SerializedName("followers") val followers: FollowersDto? = null,
    @SerializedName("genres") val genres: List<String> = emptyList(),
    @SerializedName("top_tracks") val topTracks: List<TrackDto> = emptyList()
)
```

**步骤 3**：在 `DtoMapper` 中添加映射

```kotlin
// data/remote/dto/DtoMapper.kt
fun ArtistDetailDto.toDomain(): ArtistDetail {
    return ArtistDetail(
        id = id,
        name = name,
        imageUrl = images.firstOrNull()?.url.orEmpty(),
        followers = followers?.total ?: 0,
        genres = genres,
        topTracks = topTracks.map { it.toDomain() }
    )
}
```

**步骤 4**：在 `RemoteDataSource` 中添加方法

```kotlin
// data/remote/MusicRemoteDataSource.kt
suspend fun getArtistDetail(id: String): ArtistDetail {
    return musicApi.getArtistDetail(id).toDomain()
}
```

**步骤 5**：在 Repository 接口和实现中添加方法

```kotlin
// domain/repository/MusicRepository.kt
suspend fun getArtistDetail(id: String): ArtistDetail

// data/repository/MusicRepositoryImpl.kt
override suspend fun getArtistDetail(id: String): ArtistDetail {
    return remoteDataSource.getArtistDetail(id)
}
```

**步骤 6**：创建 UseCase 并注册

```kotlin
// domain/usecase/GetArtistDetailUseCase.kt
class GetArtistDetailUseCase(private val musicRepository: MusicRepository) {
    operator fun invoke(id: String): Flow<Result<ArtistDetail>> = flow {
        try {
            val data = musicRepository.getArtistDetail(id)
            emit(Result.success(data))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}

// KoinModules.kt
factory { GetArtistDetailUseCase(get()) }
```

### 5.2 新增页面和导航

**步骤 1**：创建 Screen 和 ViewModel

```kotlin
// presentation/profile/ProfileScreen.kt
@Composable
fun ProfileScreen(
    userId: String,
    profileViewModel: ProfileViewModel = koinViewModel()
) {
    val uiState by profileViewModel.uiState.collectAsStateWithLifecycle()
    profileViewModel.loadProfile(userId)
    // ... UI 实现
}

// presentation/profile/ProfileViewModel.kt
class ProfileViewModel(
    private val getProfileUseCase: GetProfileUseCase
) : ViewModel() {
    // ...
}
```

**步骤 2**：在 `KoinModules.kt` 注册 ViewModel

```kotlin
viewModel { ProfileViewModel(get()) }
```

**步骤 3**：在 `Routes` 中定义路由

```kotlin
sealed class Routes(val route: String) {
    // ...
    data object Profile : Routes("profile/{userId}") {
        fun createRoute(userId: String) = "profile/$userId"
    }
}
```

**步骤 4**：在 `NavHost` 中注册

```kotlin
NavHost(navController, startDestination = ...) {
    // ...
    composable(
        route = Routes.Profile.route,
        arguments = listOf(navArgument("userId") { type = NavType.StringType })
    ) { backStackEntry ->
        val userId = backStackEntry.arguments?.getString("userId") ?: ""
        ProfileScreen(userId = userId)
    }
}
```

**步骤 5**：（可选）添加到底部导航

```kotlin
val bottomNavItems = listOf(
    // ... 现有项
    BottomNavItem(
        route = Routes.Profile.route,
        icon = Icons.Default.Person,
        label = "我的",
        routes = Routes.Profile
    )
)
```

### 5.3 实现自定义播放器功能

#### 5.3.1 添加播放模式（随机/循环）

在 `ExoPlayerManager` 中添加逻辑：

```kotlin
private var shuffleMode = false
private var repeatMode = RepeatMode.OFF

enum class RepeatMode { OFF, ALL, ONE }

fun toggleShuffle() {
    shuffleMode = !shuffleMode
    exoPlayer.shuffleModeEnabled = shuffleMode
}

fun cycleRepeatMode() {
    repeatMode = when (repeatMode) {
        RepeatMode.OFF -> RepeatMode.ALL
        RepeatMode.ALL -> RepeatMode.ONE
        RepeatMode.ONE -> RepeatMode.OFF
    }
    exoPlayer.repeatMode = when (repeatMode) {
        RepeatMode.OFF -> Player.REPEAT_MODE_OFF
        RepeatMode.ALL -> Player.REPEAT_MODE_ALL
        RepeatMode.ONE -> Player.REPEAT_MODE_ONE
    }
}
```

在 `PlayerRepository` 和 `PlayerRepositoryImpl` 中暴露对应方法，然后在 `ControlPlaybackUseCase` 和 `PlayerViewModel` 中调用。

#### 5.3.2 添加歌词同步

```kotlin
// 1. 在 domain/model/Track.kt 添加歌词数据类
data class Lyric(val timeMs: Long, val text: String)

// 2. 在 PlayerState.Playing 中添加当前歌词字段
data class Playing(
    val currentTrack: Track,
    val position: Long,
    val lyrics: List<Lyric> = emptyList(),
    val currentLyricIndex: Int = 0,
    // ...
) : PlayerState()

// 3. 在 FullPlayerScreen 中实现歌词自动滚动
LaunchedEffect(position) {
    val index = lyrics.indexOfLast { it.timeMs <= position }
    if (index >= 0) {
        currentLyricIndex = index
    }
}
```

#### 5.3.3 添加音频可视化

如需实时频谱可视化，需要：

1. 在 `ExoPlayerManager` 中获取 `AudioProcessor` 输出
2. 创建 `Visualizer` 类处理 FFT 数据
3. 暴露 `StateFlow<FloatArray>` 供 UI 订阅
4. 创建 `SpectrumVisualizer` Composable 渲染频谱

### 5.4 添加单元测试

#### 5.4.1 测试 UseCase

```kotlin
// src/test/java/com/rhythmpulse/music/domain/usecase/GetHomeDataUseCaseTest.kt
class GetHomeDataUseCaseTest {

    @get:Rule
    val testCoroutineRule = TestCoroutineRule()

    private lateinit var mockRepository: MusicRepository
    private lateinit var useCase: GetHomeDataUseCase

    @Before
    fun setup() {
        mockRepository = mock()
        useCase = GetHomeDataUseCase(mockRepository)
    }

    @Test
    fun `invoke should return success when repository returns data`() = testCoroutineRule.runTest {
        val testData = HomeData(trendingTracks = listOf(testTrack))
        whenever(mockRepository.getHomeData()).thenReturn(testData)

        val results = useCase().toList()

        assertEquals(1, results.size)
        assertTrue(results[0].isSuccess)
        assertEquals(testData, results[0].getOrNull())
    }

    @Test
    fun `invoke should return failure when repository throws`() = testCoroutineRule.runTest {
        whenever(mockRepository.getHomeData()).thenThrow(RuntimeException("Network error"))

        val results = useCase().toList()

        assertEquals(1, results.size)
        assertTrue(results[0].isFailure)
    }
}
```

#### 5.4.2 测试 ViewModel

```kotlin
class HomeViewModelTest {

    @get:Rule
    val testCoroutineRule = TestCoroutineRule()

    private lateinit var mockUseCase: GetHomeDataUseCase
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        mockUseCase = mock()
        whenever(mockUseCase()).thenReturn(flow { emit(Result.success(testData)) })
        viewModel = HomeViewModel(mockUseCase)
    }

    @Test
    fun `initial state should be Loading`() = testCoroutineRule.runTest {
        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Loading)
    }
}
```

#### 5.4.3 测试 Repository

```kotlin
class PlayerRepositoryImplTest {

    private lateinit var mockExoPlayerManager: ExoPlayerManager
    private lateinit var repository: PlayerRepositoryImpl

    @Before
    fun setup() {
        mockExoPlayerManager = mock()
        repository = PlayerRepositoryImpl(mockExoPlayerManager)
    }

    @Test
    fun `observePlayerState should emit Idle when no track`() = runTest {
        whenever(mockExoPlayerManager.isPlaying).thenReturn(MutableStateFlow(false))
        whenever(mockExoPlayerManager.currentTrack).thenReturn(MutableStateFlow(null))
        whenever(mockExoPlayerManager.playbackPosition).thenReturn(MutableStateFlow(0L))
        whenever(mockExoPlayerManager.duration).thenReturn(MutableStateFlow(0L))

        val state = repository.observePlayerState().first()
        assertTrue(state is PlayerState.Idle)
    }
}
```

---

## 6. 常见问题

### Q1: 如何更换 API 基础 URL？

修改 `framework/di/KoinModules.kt` 中的 `BASE_URL` 常量：

```kotlin
private const val BASE_URL = "https://your-new-api.com/"
```

### Q2: 如何添加网络请求拦截器？

在 `networkModule` 的 OkHttpClient 配置中添加：

```kotlin
single {
    val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    val authInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer $TOKEN")
            .build()
        chain.proceed(request)
    }
    OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(authInterceptor)
        .build()
}
```

### Q3: 播放器在后台被系统杀死怎么办？

1. 确保 `MusicPlaybackService` 使用 `startForegroundService()` 启动
2. 在 `onDestroy()` 中正确释放资源
3. 保存播放状态到 `MusicLocalDataSource`（DataStore）
4. 应用重启时恢复上次状态

### Q4: 如何处理 ExoPlayer 的内存泄漏？

`ExoPlayerManager` 已经在 `release()` 方法中处理：

```kotlin
fun release() {
    stopPositionUpdates()
    scope.cancel()
    exoPlayer.removeListener(listener)
    exoPlayer.release()
    // 重置所有状态流
}
```

确保在 `MusicPlaybackService.onDestroy()` 中调用 `exoPlayerManager.release()`。

### Q5: 如何添加新的 Koin 模块？

在 `KoinModules.kt` 中添加新的 module 声明，并加入 `appModules` 列表：

```kotlin
val analyticsModule = module {
    single { AnalyticsManager(get()) }
}

val appModules = listOf(
    networkModule,
    dataModule,
    domainModule,
    viewModelModule,
    analyticsModule  // 新增
)
```

### Q6: Room 数据库如何集成？

1. 添加依赖 `implementation("androidx.room:room-runtime:2.6.1")`
2. 创建 `@Entity` 实体类
3. 创建 `@Dao` 数据访问对象
4. 创建 `@Database` 数据库类
5. 在 `dataModule` 中注册 Room 单例
6. 创建 `MusicLocalDataSource` 的 Room 实现版本

### Q7: 如何自定义主题颜色？

修改 `presentation/theme/Color.kt` 中的颜色值。所有引用 `MaterialTheme.colorScheme.*` 的 UI 会自动更新。

### Q8: 支持哪些 Android 版本？

- **最低版本**：API 24 (Android 7.0 Nougat)
- **目标版本**：API 36 (Android 16)
- **动态取色**：API 31+ (Android 12+)
- **边缘到边缘显示**：API 24+（已启用）

### Q9: 如何添加单元测试依赖？

```kotlin
dependencies {
    // 现有的测试依赖
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.8.0")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.2.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("app.cash.turbine:turbine:1.0.0")  // 测试 Flow
}
```

### Q10: 项目中有哪些重复/遗留的代码？

项目中存在两套 ViewModel：
- `ui/viewmodel/`（旧版，在 `KoinModules.kt` 中注册）
- `presentation/*/`（新版，功能更完整）

`KoinModules.kt` 当前注册的是 `ui/viewmodel/` 下的版本。如需迁移到新版，将 `KoinModules.kt` 中的 import 改为 `presentation/*/` 下的 ViewModel。

---

## 附录：关键文件索引

| 用途 | 文件路径 |
|------|----------|
| 项目配置 | `build.gradle.kts` |
| 清单文件 | `src/main/AndroidManifest.xml` |
| Application | `RhythmPulseApplication.kt` |
| DI 配置 | `framework/di/KoinModules.kt` |
| API 接口 | `data/remote/api/MusicApi.kt` |
| ExoPlayer 封装 | `framework/player/ExoPlayerManager.kt` |
| 后台服务 | `framework/service/MusicPlaybackService.kt` |
| 主题配置 | `presentation/theme/Theme.kt` |
| 主界面/导航 | `presentation/ui/MainActivity.kt` |
| 全屏播放器 | `presentation/player/FullPlayerScreen.kt` |
| 迷你播放器 | `presentation/components/MiniPlayerBar.kt` |
| 首页 | `presentation/home/HomeScreen.kt` |
| DTO 映射 | `data/remote/dto/DtoMapper.kt` |