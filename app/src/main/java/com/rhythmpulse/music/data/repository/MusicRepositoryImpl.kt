package com.rhythmpulse.music.data.repository

import com.rhythmpulse.music.data.local.MusicLocalDataSource
import com.rhythmpulse.music.data.remote.MusicRemoteDataSource
import com.rhythmpulse.music.domain.model.Album
import com.rhythmpulse.music.domain.model.HomeData
import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.model.Track
import com.rhythmpulse.music.domain.repository.MusicRepository

class MusicRepositoryImpl(
    private val remoteDataSource: MusicRemoteDataSource,
    private val localDataSource: MusicLocalDataSource
) : MusicRepository {

    override suspend fun getHomeData(): HomeData {
        return try {
            remoteDataSource.getHomeData()
        } catch (e: Exception) {
            localDataSource.getMockHomeData()
        }
    }

    override suspend fun getPlaylist(id: String, name: String): Playlist {
        return try {
            if (id.startsWith("pl_")) {
                val genre = id.removePrefix("pl_")
                remoteDataSource.getPlaylist(tag = genre, name = name.ifBlank { genre })
            } else {
                remoteDataSource.getTrack(id).let { track ->
                    Playlist(
                        id = id,
                        name = track.album,
                        description = "专辑歌曲",
                        coverUrl = track.coverUrl,
                        tracks = listOf(track),
                        owner = track.artist,
                        createdAt = System.currentTimeMillis()
                    )
                }
            }
        } catch (e: Exception) {
            localDataSource.getMockPlaylist(id)
        }
    }

    override suspend fun getTrack(id: String): Track {
        return remoteDataSource.getTrack(id)
    }

    override suspend fun searchTracks(query: String): List<Track> {
        return try {
            remoteDataSource.searchTracks(query)
        } catch (e: Exception) {
            localDataSource.getMockSearchResults(query)
        }
    }

    override suspend fun getTrendingTracks(): List<Track> {
        return try {
            remoteDataSource.getTrendingTracks()
        } catch (e: Exception) {
            localDataSource.getMockTrendingTracks()
        }
    }

    override suspend fun getTracksByTag(tag: String): List<Track> {
        return try {
            remoteDataSource.getTracksByTag(tag)
        } catch (e: Exception) {
            localDataSource.getMockTrendingTracks()
        }
    }

    override suspend fun getNewReleases(): List<Album> {
        return try {
            remoteDataSource.getNewReleases()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getPlaylists(): List<Playlist> {
        return try {
            remoteDataSource.getPlaylists()
        } catch (e: Exception) {
            localDataSource.getMockPlaylists()
        }
    }
}