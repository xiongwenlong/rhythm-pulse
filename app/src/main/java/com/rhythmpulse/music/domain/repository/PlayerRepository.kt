package com.rhythmpulse.music.domain.repository

import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.model.PlayerState
import com.rhythmpulse.music.domain.model.Track
import kotlinx.coroutines.flow.Flow

interface PlayerRepository {

    suspend fun playTrack(track: Track)

    suspend fun playPlaylist(playlist: Playlist, startIndex: Int = 0)

    suspend fun pause()

    suspend fun resume()

    suspend fun next()

    suspend fun previous()

    suspend fun seekTo(positionMs: Long)

    suspend fun setSpeed(speed: Float)

    fun observePlayerState(): Flow<PlayerState>

    fun observeQueue(): Flow<List<Track>>

    suspend fun addToQueue(track: Track)

    suspend fun clearQueue()

    suspend fun release()
}