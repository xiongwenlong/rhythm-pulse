package com.rhythmpulse.music.presentation.player

import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.palette.graphics.Palette
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.ImageLoader
import com.rhythmpulse.music.domain.model.PlayerState
import com.rhythmpulse.music.ui.viewmodel.PlayerViewModel
import kotlin.math.abs

private val SPEED_OPTIONS = listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f)

private fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FullPlayerScreen(
    viewModel: PlayerViewModel,
    onDismiss: () -> Unit,
    onOpenQueue: () -> Unit
) {
    val playerState by viewModel.playerState.collectAsStateWithLifecycle(
        initialValue = com.rhythmpulse.music.domain.model.PlayerState.Idle
    )
    val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()

    var dominantColor by remember { mutableStateOf<Int?>(null) }
    var vibrantColor by remember { mutableStateOf<Int?>(null) }
    var isExiting by remember { mutableStateOf(false) }

    var shuffleEnabled by remember { mutableStateOf(false) }
    var repeatMode by remember { mutableIntStateOf(0) }
    var showSpeedMenu by remember { mutableStateOf(false) }
    var currentSpeed by remember { mutableFloatStateOf(1.0f) }
    var showLyrics by remember { mutableStateOf(false) }

    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    var isSeeking by remember { mutableStateOf(false) }
    var seekPosition by remember { mutableFloatStateOf(0f) }

    val context = LocalContext.current

    val track = currentTrack
    val state = playerState
    val isPlaying = state is com.rhythmpulse.music.domain.model.PlayerState.Playing
    val position = when (state) {
        is com.rhythmpulse.music.domain.model.PlayerState.Playing -> state.position
        is com.rhythmpulse.music.domain.model.PlayerState.Paused -> state.position
        else -> 0L
    }
    val duration = when (state) {
        is com.rhythmpulse.music.domain.model.PlayerState.Playing -> state.duration
        is com.rhythmpulse.music.domain.model.PlayerState.Paused -> state.duration
        else -> track?.duration ?: 0L
    }

    LaunchedEffect(track?.coverUrl) {
        track?.coverUrl?.let { url ->
            try {
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .allowHardware(false)
                    .build()
                val imageLoader = ImageLoader.Builder(context).build()
                val result = imageLoader.execute(request)
                val drawable = result.drawable
                val bitmap = if (drawable is BitmapDrawable) {
                    drawable.bitmap
                } else {
                    drawable?.toBitmap()
                }
                bitmap?.let { bmp ->
                    val palette = Palette.from(bmp).generate()
                    dominantColor = palette.getDominantColor(0xFF9C27B0.toInt())
                    vibrantColor = palette.getVibrantColor(
                        (dominantColor ?: 0xFFE040FB.toInt())
                    )
                }
            } catch (_: Exception) { }
        }
    }

    val bgColor by animateColorAsState(
        targetValue = Color(dominantColor ?: 0xFF121212.toInt()),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "bgColor"
    )
    val accentColor by animateColorAsState(
        targetValue = Color(vibrantColor ?: 0xFFE040FB.toInt()),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "accentColor"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = {
                        isDragging = false
                        if (dragOffsetY > 300f && abs(dragOffsetY) > abs(dragOffsetX)) {
                            isExiting = true
                            onDismiss()
                        } else if (dragOffsetX < -200f && abs(dragOffsetX) > abs(dragOffsetY)) {
                            viewModel.next()
                        } else if (dragOffsetX > 200f && abs(dragOffsetX) > abs(dragOffsetY)) {
                            viewModel.previous()
                        }
                        dragOffsetX = 0f
                        dragOffsetY = 0f
                    },
                    onDragCancel = {
                        isDragging = false
                        dragOffsetX = 0f
                        dragOffsetY = 0f
                    }
                ) { change, dragAmount ->
                    change.consume()
                    dragOffsetX += dragAmount.x
                    dragOffsetY += dragAmount.y
                }
            }
            .graphicsLayer {
                translationX = dragOffsetX
                translationY = if (isDragging) dragOffsetY * 0.5f else 0f
                alpha = 1f - (abs(dragOffsetY) / 800f).coerceIn(0f, 0.8f)
            }
    ) {
        DynamicBackground(
            startColor = bgColor,
            endColor = accentColor,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onDismiss() },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = Color.White.copy(alpha = 0.87f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "关闭播放器",
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = "正在播放",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.87f)
                )

                IconButton(
                    onClick = { onOpenQueue() },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = Color.White.copy(alpha = 0.87f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.QueueMusic,
                        contentDescription = "播放队列",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .size(320.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = {
                                showLyrics = !showLyrics
                            }
                        )
                    }
            ) {
                AlbumCoverWithRotation(
                    coverUrl = track?.coverUrl,
                    isPlaying = isPlaying,
                    modifier = Modifier.fillMaxSize()
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = showLyrics,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    LyricsOverlay(
                        lyrics = track?.lyrics,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = track?.title ?: "未选择曲目",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = track?.artist ?: "",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            WaveformVisualizer(
                isPlaying = isPlaying && !isSeeking,
                progress = if (duration > 0L) position.toFloat() / duration.toFloat() else 0f,
                progressColor = accentColor,
                backgroundColor = Color.White.copy(alpha = 0.15f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            val currentPositionMs = if (isSeeking) seekPosition.toLong() else position

            Slider(
                value = if (duration > 0L) {
                    if (isSeeking) seekPosition else position.toFloat()
                } else 0f,
                onValueChange = { newPosition ->
                    if (!isSeeking) {
                        isSeeking = true
                        seekPosition = position.toFloat()
                        viewModel.pause()
                    }
                    seekPosition = newPosition
                },
                onValueChangeFinished = {
                    if (isSeeking) {
                        viewModel.seekTo(seekPosition.toLong())
                        isSeeking = false
                        if (isPlaying) {
                            viewModel.resume()
                        }
                    }
                },
                valueRange = 0f..(duration.toFloat().coerceAtLeast(1f)),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = accentColor,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(currentPositionMs),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = formatDuration(duration),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = { shuffleEnabled = !shuffleEnabled },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = if (shuffleEnabled) accentColor else Color.White.copy(alpha = 0.7f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "随机播放",
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(
                    onClick = { viewModel.previous() },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = Color.White
                    ),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "上一首",
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(
                    onClick = { viewModel.playPause() },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.White,
                        contentColor = bgColor
                    ),
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "暂停" else "播放",
                        modifier = Modifier.size(40.dp)
                    )
                }

                IconButton(
                    onClick = { viewModel.next() },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = Color.White
                    ),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "下一首",
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(
                    onClick = {
                        repeatMode = (repeatMode + 1) % 3
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = when (repeatMode) {
                            1 -> accentColor
                            2 -> accentColor
                            else -> Color.White.copy(alpha = 0.7f)
                        }
                    )
                ) {
                    Icon(
                        imageVector = when (repeatMode) {
                            2 -> Icons.Default.RepeatOne
                            else -> Icons.Default.Repeat
                        },
                        contentDescription = when (repeatMode) {
                            0 -> "不循环"
                            1 -> "列表循环"
                            else -> "单曲循环"
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .clickable { showSpeedMenu = true }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${currentSpeed}x",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "速度",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }

                    DropdownMenu(
                        expanded = showSpeedMenu,
                        onDismissRequest = { showSpeedMenu = false }
                    ) {
                        SPEED_OPTIONS.forEach { speed ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${speed}x",
                                        color = if (speed == currentSpeed) accentColor
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    currentSpeed = speed
                                    viewModel.setPlaybackSpeed(speed)
                                    showSpeedMenu = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .clickable { /* TODO: 收藏功能 */ }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = "收藏",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "收藏",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .clickable { showLyrics = !showLyrics }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showLyrics) "隐藏歌词" else "歌词",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumCoverWithRotation(
    coverUrl: String?,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "coverRotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "coverRotation"
    )

    val scaleModifier = if (isPlaying) {
        modifier.graphicsLayer {
            rotationZ = rotation
        }
    } else {
        modifier
    }

    Box(
        modifier = scaleModifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .border(
                width = 2.dp,
                color = Color.White.copy(alpha = 0.3f),
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        AsyncImage(
            model = coverUrl,
            contentDescription = "专辑封面",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
                .border(
                    width = 3.dp,
                    color = Color.White.copy(alpha = 0.8f),
                    shape = CircleShape
                )
        )
    }
}

@Composable
fun WaveformVisualizer(
    isPlaying: Boolean,
    progress: Float,
    progressColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    barCount: Int = 64
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val animOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveformOffset"
    )

    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barWidth = canvasWidth / (barCount * 2)
        val gap = barWidth
        val centerY = canvasHeight / 2f

        val progressX = canvasWidth * progress

        for (i in 0 until barCount) {
            val x = i * (barWidth + gap)
            val pi = kotlin.math.PI.toFloat()
            val phase = (i.toFloat() / barCount) * pi * 4f
            val baseAmplitude = kotlin.math.sin(phase + animOffset * pi * 2f)
            val harmonics = kotlin.math.sin(phase * 2.7f + animOffset * pi * 3f) * 0.3f
            val rawHeight = (baseAmplitude + harmonics + 1.3f) / 2.6f
            val playingScale = if (isPlaying) 1f else 0.3f
            val barHeight = (rawHeight * canvasHeight * 0.85f * playingScale).coerceIn(4f, canvasHeight)

            val isBeforeProgress = x < progressX
            val color = if (isBeforeProgress) progressColor else backgroundColor

            drawRoundRect(
                color = color,
                topLeft = Offset(x, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun DynamicBackground(
    startColor: Color,
    endColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        startColor.copy(alpha = 0.95f),
                        endColor.copy(alpha = 0.85f)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        startColor.copy(alpha = 0.4f),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.3f, height * 0.2f),
                    radius = width * 0.6f
                ),
                radius = width * 0.6f
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        endColor.copy(alpha = 0.3f),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.7f, height * 0.8f),
                    radius = width * 0.5f
                ),
                radius = width * 0.5f
            )
        }
    }
}

@Composable
private fun LyricsOverlay(
    lyrics: String?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(Color.Black.copy(alpha = 0.75f)),
        contentAlignment = Alignment.Center
    ) {
        if (!lyrics.isNullOrBlank()) {
            Text(
                text = lyrics,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QueueMusic,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "暂无歌词",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "长按封面关闭歌词",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }
    }
}