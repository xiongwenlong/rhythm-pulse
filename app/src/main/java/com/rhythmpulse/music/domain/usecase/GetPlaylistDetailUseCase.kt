package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.repository.MusicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetPlaylistDetailUseCase(
    private val musicRepository: MusicRepository
) {

    operator fun invoke(playlistId: String, playlistName: String = ""): Flow<Result<Playlist>> = flow {
        try {
            val playlist = musicRepository.getPlaylist(playlistId, playlistName)
            emit(Result.success(playlist))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}