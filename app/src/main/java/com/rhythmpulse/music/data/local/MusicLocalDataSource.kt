package com.rhythmpulse.music.data.local

import android.content.Context
import com.rhythmpulse.music.domain.model.Album
import com.rhythmpulse.music.domain.model.HomeData
import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.model.Track

class MusicLocalDataSource(private val context: Context) {

    companion object {
        private const val MOCK_IMAGE = "https://jamendo.com/img/120x120/noalbum.png"
    }

    suspend fun getMockHomeData(): HomeData {
        val trending = getMockTrendingTracks()
        return HomeData(
            banners = getMockPlaylists().take(2),
            featuredPlaylists = getMockPlaylists(),
            trendingTracks = trending,
            newReleases = emptyList(),
            artists = emptyList()
        )
    }

    suspend fun getMockPlaylist(id: String): Playlist {
        val tracks = getMockTrendingTracks().take(10)
        return Playlist(
            id = id,
            name = "热门精选",
            description = "Jamendo 热门推荐",
            coverUrl = MOCK_IMAGE,
            tracks = tracks,
            owner = "Jamendo",
            createdAt = System.currentTimeMillis()
        )
    }

    suspend fun getMockSearchResults(query: String): List<Track> {
        return getMockTrendingTracks().filter { it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true) }
            .ifEmpty { getMockTrendingTracks() }
    }

    suspend fun getMockTrendingTracks(): List<Track> {
        return listOf(
            Track("1", "Midnight Drive", "Neon Dreams", "Electric Nights", 210000,
                "https://audio.jamendo.com/stream/preview1.mp3", MOCK_IMAGE, popularity = 15000),
            Track("2", "Summer Breeze", "Coastal Waves", "Ocean Vibes", 185000,
                "https://audio.jamendo.com/stream/preview2.mp3", MOCK_IMAGE, popularity = 12000),
            Track("3", "City Lights", "Urban Echo", "Metropolitan", 240000,
                "https://audio.jamendo.com/stream/preview3.mp3", MOCK_IMAGE, popularity = 18000),
            Track("4", "Mountain High", "Alpine Soul", "Peaks & Valleys", 195000,
                "https://audio.jamendo.com/stream/preview4.mp3", MOCK_IMAGE, popularity = 9500),
            Track("5", "Desert Mirage", "Sahara Sounds", "Dune Sessions", 220000,
                "https://audio.jamendo.com/stream/preview5.mp3", MOCK_IMAGE, popularity = 11000),
            Track("6", "Forest Whispers", "Green Echo", "Woodland Tales", 205000,
                "https://audio.jamendo.com/stream/preview6.mp3", MOCK_IMAGE, popularity = 8500),
            Track("7", "Ocean Deep", "Blue Current", "Abyss", 230000,
                "https://audio.jamendo.com/stream/preview7.mp3", MOCK_IMAGE, popularity = 14000),
            Track("8", "Starlight", "Cosmic Wave", "Galactic Journey", 250000,
                "https://audio.jamendo.com/stream/preview8.mp3", MOCK_IMAGE, popularity = 20000)
        )
    }

    suspend fun getMockPlaylists(): List<Playlist> {
        val tracks = getMockTrendingTracks()
        return listOf(
            Playlist("p1", "今日推荐", "为你精选", MOCK_IMAGE, tracks.take(5), "RhythmPulse", System.currentTimeMillis()),
            Playlist("p2", "热门榜单", "最新热门单曲", MOCK_IMAGE, tracks.take(8), "RhythmPulse", System.currentTimeMillis()),
            Playlist("p3", "放松时刻", "轻音乐合集", MOCK_IMAGE, tracks.take(4), "RhythmPulse", System.currentTimeMillis()),
            Playlist("p4", "工作背景", "专注音乐", MOCK_IMAGE, tracks.take(6), "RhythmPulse", System.currentTimeMillis())
        )
    }
}