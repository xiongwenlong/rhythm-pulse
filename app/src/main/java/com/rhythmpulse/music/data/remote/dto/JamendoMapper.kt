package com.rhythmpulse.music.data.remote.dto

import com.rhythmpulse.music.domain.model.Album
import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.model.Track

fun JamendoTrackDto.toTrack(): Track {
    val durationMs = duration * 1000L
    return Track(
        id = id,
        title = name,
        artist = artistName,
        album = albumName,
        duration = durationMs,
        audioUrl = audio,
        coverUrl = albumImage.orEmpty(),
        lyrics = null,
        popularity = 0
    )
}

fun JamendoAlbumDto.toAlbum(): Album {
    return Album(
        id = id,
        title = name,
        artist = artistName,
        coverUrl = image.orEmpty(),
        releaseDate = releaseDate.orEmpty(),
        trackCount = tracks?.size ?: 0,
        tracks = tracks?.map { it.toTrack() } ?: emptyList()
    )
}

fun JamendoPlaylistDto.toPlaylist(): Playlist {
    val tracks = playlistTracks.orEmpty()
    return Playlist(
        id = id,
        name = name.orEmpty(),
        description = description.orEmpty(),
        coverUrl = backgroundImage.orEmpty(),
        tracks = tracks.map { it.toTrack() },
        owner = userName.orEmpty(),
        createdAt = System.currentTimeMillis()
    )
}

fun List<JamendoTrackDto>.toTrackList(): List<Track> = map { it.toTrack() }

fun List<JamendoAlbumDto>.toAlbumList(): List<Album> = map { it.toAlbum() }

fun List<JamendoPlaylistDto>.toPlaylistList(): List<Playlist> = map { it.toPlaylist() }