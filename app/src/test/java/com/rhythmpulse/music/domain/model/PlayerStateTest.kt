package com.rhythmpulse.music.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PlayerState 是 UI 的唯一状态来源，这里固化它的默认值与相等性语义。
 */
class PlayerStateTest {

    private val track = Track(
        id = "track-1",
        title = "测试歌曲",
        artist = "测试歌手",
        album = "测试专辑",
        duration = 180_000L,
        audioUrl = "https://example.com/1.mp3",
        coverUrl = "https://example.com/1.jpg"
    )

    @Test
    fun `Idle 是单例对象`() {
        assertTrue(PlayerState.Idle is PlayerState)
        assertEquals(PlayerState.Idle, PlayerState.Idle)
    }

    @Test
    fun `Playing 默认处于播放中且进度为 0`() {
        val state = PlayerState.Playing(currentTrack = track)

        assertTrue(state.isPlaying)
        assertEquals(0L, state.position)
        assertEquals(0L, state.duration)
        assertEquals(1.0f, state.playbackSpeed, 0.0f)
    }

    @Test
    fun `Paused 默认不在播放中`() {
        val state = PlayerState.Paused(currentTrack = track)

        assertEquals(false, state.isPlaying)
    }

    @Test
    fun `相同字段的 Playing 相等，进度不同则不相等`() {
        val first = PlayerState.Playing(currentTrack = track, position = 1_000L)
        val second = PlayerState.Playing(currentTrack = track, position = 1_000L)
        val third = PlayerState.Playing(currentTrack = track, position = 2_000L)

        assertEquals(first, second)
        assertNotEquals(first, third)
    }

    @Test
    fun `Playing 与 Paused 是不同状态`() {
        val playing = PlayerState.Playing(currentTrack = track)
        val paused = PlayerState.Paused(currentTrack = track)

        assertNotEquals(playing as PlayerState, paused as PlayerState)
    }
}
