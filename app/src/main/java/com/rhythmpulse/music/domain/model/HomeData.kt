package com.rhythmpulse.music.domain.model

data class HomeData(
    val banners: List<Playlist> = emptyList(),
    val featuredPlaylists: List<Playlist> = emptyList(),
    val trendingTracks: List<Track> = emptyList(),
    val newReleases: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList()
)