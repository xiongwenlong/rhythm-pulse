package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.testing.FakeMusicRepository
import com.rhythmpulse.music.testing.testTrack
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MusicUseCasesTest {

    @Test
    fun `搜索成功返回 Result success`() = runTest {
        val repository = FakeMusicRepository(tracks = listOf(testTrack(id = "a"), testTrack(id = "b")))

        val result = SearchTracksUseCase(repository).invoke("love").first()

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        assertEquals("love", repository.lastQuery)
    }

    @Test
    fun `搜索异常被包装成 Result failure 而非抛出`() = runTest {
        val repository = FakeMusicRepository(failWith = IOException("断网"))

        val result = SearchTracksUseCase(repository).invoke("jay").first()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun `歌单详情会透传 id 与名称`() = runTest {
        val repository = FakeMusicRepository()

        val result = GetPlaylistDetailUseCase(repository).invoke("pl_rock", "摇滚经典").first()

        assertTrue(result.isSuccess)
        assertEquals("pl_rock", repository.lastPlaylistId)
        assertEquals("摇滚经典", repository.lastPlaylistName)
        assertEquals("摇滚经典", result.getOrNull()?.name)
    }

    @Test
    fun `歌单详情异常被包装成 Result failure`() = runTest {
        val repository = FakeMusicRepository(failWith = IllegalStateException("接口异常"))

        val result = GetPlaylistDetailUseCase(repository).invoke("pl_pop").first()

        assertTrue(result.isFailure)
        assertEquals("接口异常", result.exceptionOrNull()?.message)
    }

    @Test
    fun `首页数据失败时返回 Result failure`() = runTest {
        val repository = FakeMusicRepository(failWith = IOException("超时"))

        val result = GetHomeDataUseCase(repository).invoke().first()

        assertTrue(result.isFailure)
    }

    @Test
    fun `首页数据成功时携带热门单曲`() = runTest {
        val repository = FakeMusicRepository(tracks = listOf(testTrack(), testTrack(id = "b")))

        val result = GetHomeDataUseCase(repository).invoke().first()

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.trendingTracks?.size)
    }
}
