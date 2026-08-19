package com.rhythmpulse.music.domain.model

data class Playlist(
    val id: String,
    val name: String,
    val description: String,
    val coverUrl: String,
    val tracks: List<Track> = emptyList(),
    val owner: String,
    val createdAt: Long
)