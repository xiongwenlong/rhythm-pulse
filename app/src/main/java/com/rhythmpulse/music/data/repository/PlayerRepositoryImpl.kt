package com.rhythmpulse.music.data.repository

import com.rhythmpulse.music.domain.model.PlayerState
import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.model.Track
import com.rhythmpulse.music.domain.repository.PlayerRepository
import com.rhythmpulse.music.framework.player.ExoPlayerManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

class PlayerRepositoryImpl(
    private val exoPlayerManager: ExoPlayerManager
) : PlayerRepository {

    private val _queue = MutableStateFlow<List<Track>>(emptyList())

    override fun observeQueue(): Flow<List<Track>> = _queue.asStateFlow()

    private val _playerState = combine(
        exoPlayerManager.isPlaying,
        exoPlayerManager.currentTrack,
        exoPlayerManager.playbackPosition,
        exoPlayerManager.duration
    ) { isPlaying, currentTrack, position, duration ->
        when {
            currentTrack == null -> PlayerState.Idle
            isPlaying -> PlayerState.Playing(
                currentTrack = currentTrack,
                position = position,
                duration = duration,
                isPlaying = true
            )
            else -> PlayerState.Paused(
                currentTrack = currentTrack,
                position = position,
                duration = duration,
                isPlaying = false
            )
        }
    }

    override suspend fun playTrack(track: Track) {
        exoPlayerManager.playTrack(track)
    }

    override suspend fun playPlaylist(playlist: Playlist, startIndex: Int) {
        _queue.value = playlist.tracks
        exoPlayerManager.playPlaylist(playlist.tracks, startIndex)
    }

    override suspend fun pause() {
        exoPlayerManager.pause()
    }

    override suspend fun resume() {
        exoPlayerManager.resume()
    }

    override suspend fun next() {
        exoPlayerManager.next()
    }

    override suspend fun previous() {
        exoPlayerManager.previous()
    }

    override suspend fun seekTo(positionMs: Long) {
        exoPlayerManager.seekTo(positionMs)
    }

    override suspend fun setSpeed(speed: Float) {
        exoPlayerManager.setPlaybackSpeed(speed)
    }

    override fun observePlayerState(): Flow<PlayerState> = _playerState

    override suspend fun addToQueue(track: Track) {
        _queue.value = _queue.value + track
    }

    override suspend fun clearQueue() {
        _queue.value = emptyList()
    }

    override suspend fun release() {
        exoPlayerManager.release()
    }
}