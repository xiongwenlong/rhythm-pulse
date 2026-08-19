package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.domain.model.Track
import com.rhythmpulse.music.domain.repository.PlayerRepository

class PlayTrackUseCase(
    private val playerRepository: PlayerRepository
) {

    suspend operator fun invoke(track: Track) {
        playerRepository.playTrack(track)
    }
}