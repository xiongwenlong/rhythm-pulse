package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.domain.repository.PlayerRepository

class ControlPlaybackUseCase(
    private val playerRepository: PlayerRepository
) {

    suspend fun pause() {
        playerRepository.pause()
    }

    suspend fun resume() {
        playerRepository.resume()
    }

    suspend fun next() {
        playerRepository.next()
    }

    suspend fun previous() {
        playerRepository.previous()
    }

    suspend fun seekTo(positionMs: Long) {
        playerRepository.seekTo(positionMs)
    }

    suspend fun setSpeed(speed: Float) {
        playerRepository.setSpeed(speed)
    }
}