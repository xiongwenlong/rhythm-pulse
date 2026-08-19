package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.domain.model.HomeData
import com.rhythmpulse.music.domain.repository.MusicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetHomeDataUseCase(
    private val musicRepository: MusicRepository
) {

    operator fun invoke(): Flow<Result<HomeData>> = flow {
        try {
            val data = musicRepository.getHomeData()
            emit(Result.success(data))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}