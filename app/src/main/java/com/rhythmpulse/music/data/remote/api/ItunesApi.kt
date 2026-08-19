package com.rhythmpulse.music.data.remote.api

import com.rhythmpulse.music.data.remote.dto.ItunesSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ItunesApi {

    @GET("search")
    suspend fun searchTracks(
        @Query("term") term: String,
        @Query("entity") entity: String = "musicTrack",
        @Query("limit") limit: Int = 30
    ): ItunesSearchResponse

    @GET("search")
    suspend fun getByGenre(
        @Query("term") genre: String,
        @Query("entity") entity: String = "musicTrack",
        @Query("limit") limit: Int = 20
    ): ItunesSearchResponse

    @GET("lookup")
    suspend fun getTrackById(
        @Query("id") id: String,
        @Query("entity") entity: String = "song"
    ): ItunesSearchResponse

    @GET("search")
    suspend fun getNewReleases(
        @Query("term") term: String = "new",
        @Query("entity") entity: String = "musicTrack",
        @Query("limit") limit: Int = 20
    ): ItunesSearchResponse
}