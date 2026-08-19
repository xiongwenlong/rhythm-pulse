package com.rhythmpulse.music.domain.repository

import com.rhythmpulse.music.domain.model.Album
import com.rhythmpulse.music.domain.model.HomeData
import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.model.Track

interface MusicRepository {

    suspend fun getHomeData(): HomeData

    suspend fun getPlaylist(id: String, name: String = ""): Playlist

    suspend fun getTrack(id: String): Track

    suspend fun searchTracks(query: String): List<Track>

    suspend fun getTrendingTracks(): List<Track>

    suspend fun getTracksByTag(tag: String): List<Track>

    suspend fun getNewReleases(): List<Album>

    suspend fun getPlaylists(): List<Playlist>
}