package com.rhythmpulse.music.testing

import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.model.PlayerState
import com.rhythmpulse.music.domain.model.Track
import com.rhythmpulse.music.domain.repository.MusicRepository
import com.rhythmpulse.music.domain.repository.PlayerRepository
import com.rhythmpulse.music.domain.model.Album
import com.rhythmpulse.music.domain.model.HomeData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/**
 * 单元测试使用的假实现：只记录调用，不依赖 Android 运行时与 ExoPlayer。
 */
fun testTrack(
    id: String = "track-1",
    title: String = "测试歌曲",
    duration: Long = 180_000L
) = Track(
    id = id,
    title = title,
    artist = "测试歌手",
    album = "测试专辑",
    duration = duration,
    audioUrl = "https://example.com/$id.mp3",
    coverUrl = "https://example.com/$id.jpg"
)

fun testPlaylist(
    id: String = "pl_rock",
    name: String = "摇滚经典",
    tracks: List<Track> = listOf(testTrack())
) = Playlist(
    id = id,
    name = name,
    description = "测试歌单",
    coverUrl = "https://example.com/cover.jpg",
    tracks = tracks,
    owner = "Jamendo",
    createdAt = 0L
)

class FakePlayerRepository : PlayerRepository {

    val playedTracks = mutableListOf<Track>()
    val playedPlaylists = mutableListOf<Pair<Playlist, Int>>()
    val speedChanges = mutableListOf<Float>()
    val seekPositions = mutableListOf<Long>()
    var pauseCount = 0
    var resumeCount = 0
    var nextCount = 0
    var previousCount = 0
    var releaseCount = 0

    private val stateFlow = MutableStateFlow<PlayerState>(PlayerState.Idle)
    private val queueFlow = MutableStateFlow<List<Track>>(emptyList())

    fun emitState(state: PlayerState) {
        stateFlow.value = state
    }

    override suspend fun playTrack(track: Track) {
        playedTracks += track
        stateFlow.value = PlayerState.Playing(currentTrack = track)
    }

    override suspend fun playPlaylist(playlist: Playlist, startIndex: Int) {
        playedPlaylists += playlist to startIndex
    }

    override suspend fun pause() {
        pauseCount++
    }

    override suspend fun resume() {
        resumeCount++
    }

    override suspend fun next() {
        nextCount++
    }

    override suspend fun previous() {
        previousCount++
    }

    override suspend fun seekTo(positionMs: Long) {
        seekPositions += positionMs
    }

    override suspend fun setSpeed(speed: Float) {
        speedChanges += speed
    }

    override fun observePlayerState(): Flow<PlayerState> = stateFlow

    override fun observeQueue(): Flow<List<Track>> = queueFlow

    override suspend fun addToQueue(track: Track) {
        queueFlow.value = queueFlow.value + track
    }

    override suspend fun clearQueue() {
        queueFlow.value = emptyList()
    }

    override suspend fun release() {
        releaseCount++
    }
}

class FakeMusicRepository(
    private val tracks: List<Track> = listOf(testTrack()),
    private val playlist: Playlist = testPlaylist(),
    private val failWith: Throwable? = null
) : MusicRepository {

    var lastPlaylistId: String? = null
    var lastPlaylistName: String? = null
    var lastQuery: String? = null

    override suspend fun getHomeData(): HomeData {
        failWith?.let { throw it }
        return HomeData(trendingTracks = tracks)
    }

    override suspend fun getPlaylist(id: String, name: String): Playlist {
        lastPlaylistId = id
        lastPlaylistName = name
        failWith?.let { throw it }
        return playlist
    }

    override suspend fun getTrack(id: String): Track {
        failWith?.let { throw it }
        return tracks.first()
    }

    override suspend fun searchTracks(query: String): List<Track> {
        lastQuery = query
        failWith?.let { throw it }
        return tracks
    }

    override suspend fun getTrendingTracks(): List<Track> = tracks

    override suspend fun getTracksByTag(tag: String): List<Track> {
        failWith?.let { throw it }
        return tracks
    }

    override suspend fun getNewReleases(): List<Album> = emptyList()

    override suspend fun getPlaylists(): List<Playlist> = listOf(playlist)
}
