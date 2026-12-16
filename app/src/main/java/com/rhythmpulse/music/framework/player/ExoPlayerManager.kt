package com.rhythmpulse.music.framework.player

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import com.rhythmpulse.music.domain.model.Track
import com.rhythmpulse.music.framework.service.MusicPlaybackService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient

class ExoPlayerManager(private val context: Context) {

    private val okHttpClient = OkHttpClient.Builder().build()

    private val dataSourceFactory = DefaultDataSource.Factory(
        context,
        OkHttpDataSource.Factory(okHttpClient)
    )

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var positionUpdateJob: Job? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack: StateFlow<Track?> = _currentTrack.asStateFlow()

    private val _playbackPosition = MutableStateFlow(0L)
    val playbackPosition: StateFlow<Long> = _playbackPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _queue = mutableListOf<Track>()
    private var _currentIndex = 0

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(playing: Boolean) {
            _isPlaying.value = playing
            if (playing) {
                startPositionUpdates()
            } else {
                stopPositionUpdates()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_READY -> {
                    _duration.value = exoPlayer.duration
                }
                Player.STATE_ENDED -> {
                    if (_currentIndex < _queue.size - 1) {
                        next()
                    }
                }
                Player.STATE_IDLE -> {
                    _duration.value = 0L
                    _playbackPosition.value = 0L
                }
                Player.STATE_BUFFERING -> { }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            super.onPlayerError(error)
            android.util.Log.e("ExoPlayerManager", "Player error: ${error.message}", error.cause)
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            super.onMediaItemTransition(mediaItem, reason)
        }
    }

    init {
        exoPlayer.addListener(listener)
    }

    private fun startPositionUpdates() {
        stopPositionUpdates()
        positionUpdateJob = scope.launch {
            while (isActive && exoPlayer.isPlaying) {
                _playbackPosition.value = exoPlayer.currentPosition
                delay(500)
            }
        }
    }

    private fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }

    fun createMediaItem(track: Track): MediaItem {
        _currentTrack.value = track
        _duration.value = track.duration
        _playbackPosition.value = 0L
        return MediaItem.fromUri(Uri.parse(track.audioUrl))
    }

    // 播放真正开始后再把 Service 拉成前台服务，保证 MediaSession 有内容可展示，
    // 同时避免 startForegroundService 后无通知导致的 ANR/崩溃
    private fun ensurePlaybackService() {
        runCatching { MusicPlaybackService.start(context) }
    }

    fun play() {
        exoPlayer.playWhenReady = true
        ensurePlaybackService()
    }

    fun pause() {
        exoPlayer.playWhenReady = false
    }

    fun resume() {
        exoPlayer.playWhenReady = true
    }

    fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs)
        _playbackPosition.value = positionMs
    }

    fun next() {
        if (_currentIndex < _queue.size - 1) {
            _currentIndex++
            val track = _queue[_currentIndex]
            playTrack(track)
        }
    }

    fun previous() {
        if (_currentIndex > 0) {
            _currentIndex--
            val track = _queue[_currentIndex]
            playTrack(track)
        } else {
            seekTo(0L)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        exoPlayer.setPlaybackSpeed(speed)
    }

    fun playTrack(track: Track) {
        _currentTrack.value = track
        _duration.value = track.duration
        _playbackPosition.value = 0L

        val uri = Uri.parse(track.audioUrl)
        val mediaItem = MediaItem.fromUri(uri)
        val mediaSource = ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(mediaItem)

        exoPlayer.setMediaSource(mediaSource)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        ensurePlaybackService()
    }

    fun playPlaylist(tracks: List<Track>, startIndex: Int = 0) {
        _queue.clear()
        _queue.addAll(tracks)
        _currentIndex = startIndex

        _currentTrack.value = tracks[startIndex]
        _duration.value = tracks[startIndex].duration
        _playbackPosition.value = 0L

        val mediaItems = tracks.map { track ->
            MediaItem.fromUri(Uri.parse(track.audioUrl))
        }
        exoPlayer.setMediaItems(mediaItems, true)
        exoPlayer.prepare()
        exoPlayer.seekTo(startIndex, 0)
        exoPlayer.playWhenReady = true
        ensurePlaybackService()
    }

    fun release() {
        stopPositionUpdates()
        scope.cancel()
        exoPlayer.removeListener(listener)
        exoPlayer.release()
        _isPlaying.value = false
        _currentTrack.value = null
        _playbackPosition.value = 0L
        _duration.value = 0L
        _queue.clear()
        _currentIndex = 0
    }

    fun getPlayer(): ExoPlayer = exoPlayer

    fun getQueue(): List<Track> = _queue.toList()

    fun getCurrentIndex(): Int = _currentIndex
}
