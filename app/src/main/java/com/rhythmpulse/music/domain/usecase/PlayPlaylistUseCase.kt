package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.repository.PlayerRepository

class PlayPlaylistUseCase(
    private val playerRepository: PlayerRepository
) {

    suspend operator fun invoke(playlist: Playlist, startIndex: Int = 0) {
        playerRepository.playPlaylist(playlist, startIndex)
    }
}