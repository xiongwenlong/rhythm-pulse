package com.rhythmpulse.music.data.remote.dto

import com.google.gson.annotations.SerializedName

data class JamendoResponse<T>(
    val headers: JamendoHeaders,
    val results: List<T>
)

data class JamendoHeaders(
    val status: String,
    val code: Int,
    @SerializedName("error_message") val errorMessage: String,
    val warnings: String,
    @SerializedName("results_count") val resultsCount: Int
)

data class JamendoTrackDto(
    val id: String,
    val name: String,
    val duration: Int,
    @SerializedName("artist_id") val artistId: String,
    @SerializedName("artist_name") val artistName: String,
    @SerializedName("artist_idstr") val artistIdStr: String?,
    @SerializedName("album_name") val albumName: String,
    @SerializedName("album_id") val albumId: String,
    @SerializedName("license_ccurl") val licenseCcurl: String?,
    val position: Int?,
    @SerializedName("releasedate") val releaseDate: String?,
    @SerializedName("album_image") val albumImage: String?,
    val audio: String,
    @SerializedName("audiodownload") val audioDownload: String?,
    @SerializedName("prourl") val proUrl: String?,
    @SerializedName("shorturl") val shortUrl: String?,
    @SerializedName("shareurl") val shareUrl: String?,
    @SerializedName("audio_download_allowed") val audioDownloadAllowed: Boolean?,
    val waveform: String?
)

data class JamendoAlbumDto(
    val id: String,
    val name: String,
    @SerializedName("releasedate") val releaseDate: String?,
    @SerializedName("artist_id") val artistId: String,
    @SerializedName("artist_name") val artistName: String,
    val image: String?,
    val zip: String?,
    @SerializedName("shorturl") val shortUrl: String?,
    @SerializedName("shareurl") val shareUrl: String?,
    @SerializedName("zip_allowed") val zipAllowed: Boolean?,
    val tracks: List<JamendoTrackDto>?
)

data class JamendoPlaylistDto(
    val id: String,
    val name: String?,
    val description: String?,
    @SerializedName("background_image") val backgroundImage: String?,
    @SerializedName("createdate") val createDate: String?,
    @SerializedName("modifydate") val modifyDate: String?,
    val trackIds: List<String>?,
    @SerializedName("tracks") val playlistTracks: List<JamendoTrackDto>?,
    val user_id: String?,
    @SerializedName("user_name") val userName: String?,
    @SerializedName("nb_tracks") val nbTracks: Int?,
    val shareurl: String?,
    val shorturl: String?,
    val type: String?
)