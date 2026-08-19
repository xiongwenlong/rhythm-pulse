package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.domain.model.Track
import com.rhythmpulse.music.domain.repository.MusicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SearchTracksUseCase(
    private val musicRepository: MusicRepository
) {

    operator fun invoke(query: String): Flow<Result<List<Track>>> = flow {
        try {
            val tracks = musicRepository.searchTracks(query)
            emit(Result.success(tracks))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}