package com.rhythmpulse.music.domain.model

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val audioUrl: String,
    val coverUrl: String,
    val lyrics: String? = null,
    val popularity: Int = 0,
    val isLocal: Boolean = false
)