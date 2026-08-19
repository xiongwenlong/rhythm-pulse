package com.rhythmpulse.music.data.remote.api

import com.rhythmpulse.music.data.remote.dto.JamendoAlbumDto
import com.rhythmpulse.music.data.remote.dto.JamendoPlaylistDto
import com.rhythmpulse.music.data.remote.dto.JamendoResponse
import com.rhythmpulse.music.data.remote.dto.JamendoTrackDto
import retrofit2.http.GET
import retrofit2.http.Query

interface MusicApi {

    @GET("tracks")
    suspend fun searchTracks(
        @Query("client_id") clientId: String,
        @Query("namesearch") namesearch: String,
        @Query("limit") limit: Int = 30,
        @Query("audioformat") audioformat: String = "mp32"
    ): JamendoResponse<JamendoTrackDto>

    @GET("tracks")
    suspend fun getTracksByTag(
        @Query("client_id") clientId: String,
        @Query("tags") tags: String,
        @Query("limit") limit: Int = 20,
        @Query("order") order: String = "popularity_total",
        @Query("audioformat") audioformat: String = "mp32"
    ): JamendoResponse<JamendoTrackDto>

    @GET("tracks")
    suspend fun getTrackById(
        @Query("client_id") clientId: String,
        @Query("id") id: String,
        @Query("audioformat") audioformat: String = "mp32"
    ): JamendoResponse<JamendoTrackDto>

    @GET("albums/tracks")
    suspend fun getAlbumsWithTracks(
        @Query("client_id") clientId: String,
        @Query("artist_name") artistName: String? = null,
        @Query("limit") limit: Int = 10,
        @Query("order") order: String = "popularity_total",
        @Query("audioformat") audioformat: String = "mp32"
    ): JamendoResponse<JamendoAlbumDto>

    @GET("playlists")
    suspend fun getPlaylists(
        @Query("client_id") clientId: String,
        @Query("limit") limit: Int = 10
    ): JamendoResponse<JamendoPlaylistDto>

    @GET("tracks")
    suspend fun getPopularTracks(
        @Query("client_id") clientId: String,
        @Query("limit") limit: Int = 30,
        @Query("order") order: String = "popularity_total",
        @Query("audioformat") audioformat: String = "mp32"
    ): JamendoResponse<JamendoTrackDto>

    @GET("tracks")
    suspend fun getNewReleases(
        @Query("client_id") clientId: String,
        @Query("limit") limit: Int = 20,
        @Query("order") order: String = "releasedate_desc",
        @Query("audioformat") audioformat: String = "mp32"
    ): JamendoResponse<JamendoTrackDto>
}