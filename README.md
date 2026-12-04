# RhythmPulse - 创新音乐播放器

> 一款基于 Clean Architecture + MVVM 架构的现代 Android 音乐播放器，面向国内用户设计。

![License](https://img.shields.io/badge/license-MIT-blue.svg)
![Language](https://img.shields.io/badge/language-Kotlin-orange.svg)
![Platform](https://img.shields.io/badge/platform-Android-green.svg)
![Architecture](https://img.shields.io/badge/architecture-Clean%20Architecture%20%2B%20MVVM-purple.svg)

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
| Kotlin | 2.0+ | 主语言 |
| Jetpack Compose | 1.0+ | UI 构建 |
| Material3 | - | 设计系统 |
| Media3 ExoPlayer | 1.8.0 | 音频播放 |
| Retrofit | 2.9+ | 网络请求 |
| Koin | 3.5+ | 依赖注入 |
| Coil | 2.5+ | 图片加载 |
| Palette | - | 颜色提取 |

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

- Android Studio Hedgehog 或更高版本
- JDK 17
- Android SDK 34
- Gradle 8.0+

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
