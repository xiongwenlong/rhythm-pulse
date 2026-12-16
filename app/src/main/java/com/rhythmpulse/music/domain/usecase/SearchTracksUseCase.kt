package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.domain.model.Track
import com.rhythmpulse.music.domain.repository.MusicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SearchTracksUseCase(
    private val musicRepository: MusicRepository
) {

    // 同 GetHomeDataUseCase：emit 放在 try/catch 外，保证取消时不会二次 emit
    operator fun invoke(query: String): Flow<Result<List<Track>>> = flow {
        val result = try {
            Result.success(musicRepository.searchTracks(query))
        } catch (e: Exception) {
            Result.failure(e)
        }
        emit(result)
    }
}
