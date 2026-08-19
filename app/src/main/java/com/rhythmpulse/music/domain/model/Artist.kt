package com.rhythmpulse.music.domain.model

data class Artist(
    val id: String,
    val name: String,
    val imageUrl: String,
    val followers: Int = 0,
    val genres: List<String> = emptyList()
)