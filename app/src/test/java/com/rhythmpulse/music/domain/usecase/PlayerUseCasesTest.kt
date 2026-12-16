package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.domain.model.PlayerState
import com.rhythmpulse.music.testing.FakePlayerRepository
import com.rhythmpulse.music.testing.testPlaylist
import com.rhythmpulse.music.testing.testTrack
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerUseCasesTest {

    private val repository = FakePlayerRepository()

    @Test
    fun `播单曲会用正确的 Track 调用仓库`() = runTest {
        val track = testTrack(id = "track-42")

        PlayTrackUseCase(repository).invoke(track)

        assertEquals(1, repository.playedTracks.size)
        assertEquals("track-42", repository.playedTracks.first().id)
    }

    @Test
    fun `播歌单会带上起始下标`() = runTest {
        val playlist = testPlaylist()

        PlayPlaylistUseCase(repository).invoke(playlist, startIndex = 2)

        assertEquals(1, repository.playedPlaylists.size)
        assertEquals(2, repository.playedPlaylists.first().second)
        assertEquals("摇滚经典", repository.playedPlaylists.first().first.name)
    }

    @Test
    fun `控制类用例逐项透传到仓库`() = runTest {
        val useCase = ControlPlaybackUseCase(repository)

        useCase.pause()
        useCase.resume()
        useCase.next()
        useCase.previous()
        useCase.seekTo(30_000L)
        useCase.setSpeed(1.5f)

        assertEquals(1, repository.pauseCount)
        assertEquals(1, repository.resumeCount)
        assertEquals(1, repository.nextCount)
        assertEquals(1, repository.previousCount)
        assertEquals(listOf(30_000L), repository.seekPositions)
        assertEquals(listOf(1.5f), repository.speedChanges)
    }

    @Test
    fun `观察状态会透传仓库的最新状态`() = runTest {
        val track = testTrack()
        repository.emitState(PlayerState.Playing(currentTrack = track, position = 5_000L))

        val state = ObservePlayerStateUseCase(repository).invoke().first()

        assertTrue(state is PlayerState.Playing)
        assertEquals(5_000L, (state as PlayerState.Playing).position)
    }

    @Test
    fun `初始状态为 Idle`() = runTest {
        val state = ObservePlayerStateUseCase(repository).invoke().first()

        assertEquals(PlayerState.Idle, state)
    }
}
