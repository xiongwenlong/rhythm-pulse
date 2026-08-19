package com.rhythmpulse.music.domain.model

sealed class PlayerState {
    data object Idle : PlayerState()
    data object Loading : PlayerState()
    data class Playing(
        val currentTrack: Track,
        val position: Long = 0L,
        val duration: Long = 0L,
        val isPlaying: Boolean = true,
        val playbackSpeed: Float = 1.0f
    ) : PlayerState()
    data class Paused(
        val currentTrack: Track,
        val position: Long = 0L,
        val duration: Long = 0L,
        val isPlaying: Boolean = false,
        val playbackSpeed: Float = 1.0f
    ) : PlayerState()
}