package com.rhythmpulse.music.presentation.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rhythmpulse.music.domain.model.PlayerState
import com.rhythmpulse.music.domain.model.Track
import com.rhythmpulse.music.presentation.components.MiniPlayerBar
import com.rhythmpulse.music.presentation.home.HomeScreen
import com.rhythmpulse.music.presentation.local.LocalMusicScreen
import com.rhythmpulse.music.presentation.player.FullPlayerScreen
import com.rhythmpulse.music.presentation.playlist.PlaylistScreen
import com.rhythmpulse.music.presentation.queue.QueueScreen
import com.rhythmpulse.music.presentation.search.SearchScreen
import com.rhythmpulse.music.presentation.settings.SettingsScreen
import com.rhythmpulse.music.presentation.theme.RhythmPulseTheme
import com.rhythmpulse.music.ui.viewmodel.PlayerViewModel
import org.koin.androidx.compose.KoinAndroidContext
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {

    // Android 13+ 需要运行时授予通知权限，否则前台播放通知不可见
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()
        enableEdgeToEdge()
        setContent {
            KoinAndroidContext {
                RhythmPulseTheme {
                    RhythmPulseApp()
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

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
    data object LocalMusic : Routes("local_music")
    data object Settings : Routes("settings")
}

data class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String,
    val routes: Routes
)

val bottomNavItems = listOf(
    BottomNavItem(
        route = Routes.Home.route,
        icon = Icons.Default.Home,
        label = "首页",
        routes = Routes.Home
    ),
    BottomNavItem(
        route = Routes.Search.route,
        icon = Icons.Default.Search,
        label = "搜索",
        routes = Routes.Search
    ),
    BottomNavItem(
        route = Routes.LocalMusic.route,
        icon = Icons.Default.MusicNote,
        label = "本地",
        routes = Routes.LocalMusic
    ),
    BottomNavItem(
        route = Routes.Queue.route,
        icon = Icons.Default.QueueMusic,
        label = "队列",
        routes = Routes.Queue
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RhythmPulseApp() {
    val navController = rememberNavController()
    val playerViewModel: PlayerViewModel = koinViewModel()
    val playerState by playerViewModel.playerState.collectAsStateWithLifecycle(initialValue = PlayerState.Idle)
    val currentTrack by playerViewModel.currentTrack.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    var miniPlayerVisible by remember { mutableStateOf(false) }
    var fullPlayerVisible by remember { mutableStateOf(false) }

    miniPlayerVisible = playerState is PlayerState.Playing || playerState is PlayerState.Paused

    val sheetState = rememberModalBottomSheetState()

    if (fullPlayerVisible) {
        ModalBottomSheet(
            onDismissRequest = { fullPlayerVisible = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            FullPlayerScreen(
                viewModel = playerViewModel,
                onDismiss = { fullPlayerVisible = false },
                onOpenQueue = {
                    fullPlayerVisible = false
                    navController.navigate(Routes.Queue.route)
                }
            )
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                AnimatedVisibility(
                    visible = miniPlayerVisible && !fullPlayerVisible,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    MiniPlayerBar(
                        track = currentTrack,
                        playerState = playerState,
                        onClick = { fullPlayerVisible = true },
                        onPlayPause = { playerViewModel.togglePlayback() },
                        onNext = { playerViewModel.next() },
                        onPrevious = { playerViewModel.previous() }
                    )
                }

                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any {
                                it.route == item.route
                            } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.Home.route) {
                HomeScreen(
                    onTrackClick = { track ->
                        playerViewModel.playTrack(track)
                    },
                    onPlaylistClick = { playlistId ->
                        navController.navigate(Routes.Playlist.createRoute(playlistId))
                    },
                    onSettingsClick = {
                        navController.navigate(Routes.Settings.route)
                    }
                )
            }

            composable(
                route = Routes.Playlist.route,
                arguments = listOf(navArgument("playlistId") { type = NavType.StringType })
            ) { backStackEntry ->
                val playlistId = backStackEntry.arguments?.getString("playlistId") ?: ""
                PlaylistScreen(
                    playlistId = playlistId,
                    onTrackClick = { track ->
                        playerViewModel.playTrack(track)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.Player.route) {
                fullPlayerVisible = true
            }

            composable(Routes.Queue.route) {
                QueueScreen(
                    onTrackClick = { track ->
                        playerViewModel.playTrack(track)
                    }
                )
            }

            composable(Routes.Search.route) {
                SearchScreen(
                    onTrackClick = { track ->
                        playerViewModel.playTrack(track)
                    }
                )
            }

            composable(Routes.LocalMusic.route) {
                LocalMusicScreen(
                    onBack = { navController.popBackStack() },
                    onTrackClick = { track ->
                        playerViewModel.playTrack(track)
                    }
                )
            }

            composable(Routes.Settings.route) {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onLocalMusicClick = {
                        navController.navigate(Routes.LocalMusic.route)
                    }
                )
            }
        }
    }
}
