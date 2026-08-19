package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.domain.model.PlayerState
import com.rhythmpulse.music.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow

class ObservePlayerStateUseCase(
    private val playerRepository: PlayerRepository
) {

    operator fun invoke(): Flow<PlayerState> {
        return playerRepository.observePlayerState()
    }
}