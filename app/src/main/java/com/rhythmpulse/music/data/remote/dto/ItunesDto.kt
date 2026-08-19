package com.rhythmpulse.music.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.rhythmpulse.music.domain.model.Album
import com.rhythmpulse.music.domain.model.Track

data class ItunesSearchResponse(
    val resultCount: Int,
    val results: List<ItunesTrackDto>
)

data class ItunesTrackDto(
    @SerializedName("wrapperType") val wrapperType: String,
    @SerializedName("kind") val kind: String,
    @SerializedName("artistId") val artistId: Long,
    @SerializedName("collectionId") val collectionId: Long,
    @SerializedName("trackId") val trackId: Long,
    @SerializedName("artistName") val artistName: String,
    @SerializedName("collectionName") val collectionName: String?,
    @SerializedName("trackName") val trackName: String?,
    @SerializedName("previewUrl") val previewUrl: String?,
    @SerializedName("artworkUrl30") val artworkUrl30: String?,
    @SerializedName("artworkUrl60") val artworkUrl60: String?,
    @SerializedName("artworkUrl100") val artworkUrl100: String?,
    @SerializedName("trackTimeMillis") val trackTimeMillis: Long?,
    @SerializedName("releaseDate") val releaseDate: String?,
    @SerializedName("trackCount") val trackCount: Int?,
    @SerializedName("trackNumber") val trackNumber: Int?,
    @SerializedName("primaryGenreName") val primaryGenreName: String?
)

fun ItunesTrackDto.toTrack(): Track {
    val artworkUrl = artworkUrl100 ?: artworkUrl60 ?: artworkUrl30.orEmpty()
    val hdArtwork = artworkUrl
        .replace("100x100", "600x600")
        .replace("60x60", "600x600")
        .replace("30x30", "600x600")
    return Track(
        id = trackId.toString(),
        title = trackName ?: collectionName.orEmpty(),
        artist = artistName,
        album = collectionName.orEmpty(),
        duration = trackTimeMillis ?: 0L,
        audioUrl = previewUrl.orEmpty(),
        coverUrl = hdArtwork,
        lyrics = null,
        popularity = 0
    )
}

fun List<ItunesTrackDto>.toTrackList(): List<Track> = map { it.toTrack() }

fun List<ItunesTrackDto>.toAlbumList(): List<Album> = distinctBy { it.collectionId }.map {
    Album(
        id = it.collectionId.toString(),
        title = it.collectionName.orEmpty(),
        artist = it.artistName,
        coverUrl = it.artworkUrl100.orEmpty(),
        releaseDate = it.releaseDate.orEmpty(),
        trackCount = it.trackCount ?: 0,
        tracks = emptyList()
    )
}