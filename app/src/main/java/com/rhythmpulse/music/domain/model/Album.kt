package com.rhythmpulse.music.domain.model

data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val coverUrl: String,
    val releaseDate: String,
    val trackCount: Int = 0,
    val tracks: List<Track> = emptyList()
)