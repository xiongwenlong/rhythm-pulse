package com.rhythmpulse.music.data.remote

import com.rhythmpulse.music.data.remote.api.ItunesApi
import com.rhythmpulse.music.data.remote.api.MusicApi
import com.rhythmpulse.music.data.remote.dto.toAlbumList
import com.rhythmpulse.music.data.remote.dto.toPlaylistList
import com.rhythmpulse.music.data.remote.dto.toTrack
import com.rhythmpulse.music.data.remote.dto.toTrackList
import com.rhythmpulse.music.domain.model.Album
import com.rhythmpulse.music.domain.model.HomeData
import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.model.Track

class MusicRemoteDataSource(
    private val jamendoApi: MusicApi,
    private val itunesApi: ItunesApi,
    private val apiConfig: ApiConfig
) {

    private val clientId: String
        get() = apiConfig.jamendoClientId

    private fun useJamendo(): Boolean = apiConfig.hasJamendoClientId()

    suspend fun getHomeData(): HomeData {
        return if (useJamendo()) {
            getHomeDataJamendo()
        } else {
            getHomeDataItunes()
        }
    }

    private suspend fun getHomeDataJamendo(): HomeData {
        val trendingTracks = try {
            jamendoApi.getPopularTracks(clientId = clientId, limit = 20).results.toTrackList()
        } catch (e: Exception) {
            emptyList()
        }

        val playlists = createJamendoPlaylists()

        return HomeData(
            banners = playlists.take(2),
            featuredPlaylists = playlists,
            trendingTracks = trendingTracks,
            newReleases = try {
                jamendoApi.getNewReleases(clientId = clientId, limit = 10).results.toTrackList()
                    .map { track ->
                        Album(
                            id = "album_${track.id}",
                            title = track.album,
                            artist = track.artist,
                            coverUrl = track.coverUrl,
                            releaseDate = "",
                            trackCount = 1,
                            tracks = listOf(track)
                        )
                    }.distinctBy { it.title }
            } catch (e: Exception) {
                emptyList()
            },
            artists = emptyList()
        )
    }

    private suspend fun getHomeDataItunes(): HomeData {
        val trendingTracks = try {
            itunesApi.getByGenre(genre = "pop", limit = 20)
                .results.filter { it.kind == "song" }.toTrackList()
        } catch (e: Exception) {
            emptyList()
        }

        val playlists = createItunesPlaylists()

        return HomeData(
            banners = playlists.take(2),
            featuredPlaylists = playlists,
            trendingTracks = trendingTracks,
            newReleases = try {
                itunesApi.getNewReleases(limit = 10)
                    .results.filter { it.wrapperType == "collection" }.toAlbumList()
            } catch (e: Exception) {
                emptyList()
            },
            artists = emptyList()
        )
    }

    private suspend fun createJamendoPlaylists(): List<Playlist> {
        val categories = listOf(
            "pop" to "流行热歌",
            "rock" to "摇滚经典",
            "electronic" to "电子节拍",
            "jazz" to "爵士风情",
            "hip-hop" to "嘻哈街区",
            "classical" to "古典之声"
        )
        return try {
            categories.map { (tag, name) ->
                val tracks = jamendoApi.getTracksByTag(
                    clientId = clientId,
                    tags = tag,
                    limit = 8
                ).results.toTrackList()
                Playlist(
                    id = "pl_$tag",
                    name = name,
                    description = "$name 精选合集",
                    coverUrl = tracks.firstOrNull()?.coverUrl.orEmpty(),
                    tracks = tracks,
                    owner = "Jamendo",
                    createdAt = System.currentTimeMillis()
                )
            }.filter { it.tracks.isNotEmpty() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private suspend fun createItunesPlaylists(): List<Playlist> {
        val categories = listOf(
            "pop" to "流行热歌",
            "rock" to "摇滚经典",
            "hip hop" to "嘻哈街区",
            "jazz" to "爵士风情"
        )
        return try {
            categories.map { (genre, name) ->
                val tracks = itunesApi.getByGenre(genre = genre, limit = 8)
                    .results.filter { it.kind == "song" }.toTrackList()
                Playlist(
                    id = "pl_$genre",
                    name = name,
                    description = "$name 精选合集",
                    coverUrl = tracks.firstOrNull()?.coverUrl.orEmpty(),
                    tracks = tracks,
                    owner = "Apple Music",
                    createdAt = System.currentTimeMillis()
                )
            }.filter { it.tracks.isNotEmpty() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private val tagDisplayNames = mapOf(
        "pop" to "流行热歌",
        "rock" to "摇滚经典",
        "electronic" to "电子节拍",
        "jazz" to "爵士风情",
        "hip-hop" to "嘻哈街区",
        "hip hop" to "嘻哈街区",
        "classical" to "古典之声"
    )

    private fun displayNameOf(tag: String): String = tagDisplayNames[tag] ?: tag

    private val tagDisplayNames = mapOf(
        "pop" to "流行热歌",
        "rock" to "摇滚经典",
        "electronic" to "电子节拍",
        "jazz" to "爵士风情",
        "hip-hop" to "嘻哈街区",
        "hip hop" to "嘻哈街区",
        "classical" to "古典之声"
    )

    private fun displayNameOf(tag: String): String = tagDisplayNames[tag] ?: tag

    suspend fun getPlaylist(tag: String, name: String): Playlist {
        return if (useJamendo()) {
            val tracks = try {
                jamendoApi.getTracksByTag(
                    clientId = clientId,
                    tags = tag,
                    limit = 20
                ).results.toTrackList()
            } catch (e: Exception) {
                emptyList()
            }
            Playlist(
                id = "pl_$tag",
                name = name.ifBlank { displayNameOf(tag) },
                description = "${name.ifBlank { displayNameOf(tag) }} 精选合集",
                coverUrl = tracks.firstOrNull()?.coverUrl.orEmpty(),
                tracks = tracks,
                owner = "Jamendo",
                createdAt = System.currentTimeMillis()
            )
        } else {
            val tracks = try {
                itunesApi.getByGenre(genre = tag, limit = 20)
                    .results.filter { it.kind == "song" }.toTrackList()
            } catch (e: Exception) {
                emptyList()
            }
            Playlist(
                id = "pl_$tag",
                name = name.ifBlank { displayNameOf(tag) },
                description = "${name.ifBlank { displayNameOf(tag) }} 精选合集",
                coverUrl = tracks.firstOrNull()?.coverUrl.orEmpty(),
                tracks = tracks,
                owner = "Apple Music",
                createdAt = System.currentTimeMillis()
            )
        }
    }

    suspend fun getTrack(id: String): Track {
        return if (useJamendo()) {
            try {
                jamendoApi.getTrackById(clientId = clientId, id = id)
                    .results.firstOrNull()?.toTrack()
                    ?: throw Exception("Track not found")
            } catch (e: Exception) {
                throw Exception("Track not found")
            }
        } else {
            try {
                itunesApi.getTrackById(id = id)
                    .results.firstOrNull()?.toTrack()
                    ?: throw Exception("Track not found")
            } catch (e: Exception) {
                throw Exception("Track not found")
            }
        }
    }

    suspend fun searchTracks(query: String): List<Track> {
        return if (useJamendo()) {
            try {
                jamendoApi.searchTracks(
                    clientId = clientId,
                    namesearch = query
                ).results.toTrackList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            try {
                itunesApi.searchTracks(term = query)
                    .results.filter { it.kind == "song" }.toTrackList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun getTrendingTracks(): List<Track> {
        return if (useJamendo()) {
            try {
                jamendoApi.getPopularTracks(clientId = clientId, limit = 20).results.toTrackList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            try {
                itunesApi.getByGenre(genre = "pop", limit = 20)
                    .results.filter { it.kind == "song" }.toTrackList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun getTracksByTag(tag: String): List<Track> {
        return if (useJamendo()) {
            try {
                jamendoApi.getTracksByTag(
                    clientId = clientId,
                    tags = tag,
                    limit = 20
                ).results.toTrackList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            try {
                itunesApi.getByGenre(genre = tag, limit = 20)
                    .results.filter { it.kind == "song" }.toTrackList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun getNewReleases(): List<Album> {
        return if (useJamendo()) {
            try {
                jamendoApi.getNewReleases(clientId = clientId, limit = 20).results.toTrackList()
                    .map { track ->
                        Album(
                            id = "album_${track.id}",
                            title = track.album,
                            artist = track.artist,
                            coverUrl = track.coverUrl,
                            releaseDate = "",
                            trackCount = 1,
                            tracks = listOf(track)
                        )
                    }.distinctBy { it.title }
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            try {
                itunesApi.getNewReleases(limit = 20)
                    .results.filter { it.wrapperType == "collection" }.toAlbumList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun getPlaylists(): List<Playlist> {
        return if (useJamendo()) {
            try {
                jamendoApi.getPlaylists(clientId = clientId, limit = 10).results.toPlaylistList()
            } catch (e: Exception) {
                createJamendoPlaylists()
            }
        } else {
            createItunesPlaylists()
        }
    }
}