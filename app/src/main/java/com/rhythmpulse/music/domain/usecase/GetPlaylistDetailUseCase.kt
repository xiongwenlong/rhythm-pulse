package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.repository.MusicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetPlaylistDetailUseCase(
    private val musicRepository: MusicRepository
) {

    // 同 GetHomeDataUseCase：emit 放在 try/catch 外，避免取消异常被当成业务异常再 emit
    operator fun invoke(playlistId: String, playlistName: String = ""): Flow<Result<Playlist>> = flow {
        val result = try {
            Result.success(musicRepository.getPlaylist(playlistId, playlistName))
        } catch (e: Exception) {
            Result.failure(e)
        }
        emit(result)
    }
}
