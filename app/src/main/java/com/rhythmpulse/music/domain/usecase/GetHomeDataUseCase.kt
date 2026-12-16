package com.rhythmpulse.music.domain.usecase

import com.rhythmpulse.music.domain.model.HomeData
import com.rhythmpulse.music.domain.repository.MusicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetHomeDataUseCase(
    private val musicRepository: MusicRepository
) {

    // emit 必须放在 try/catch 之外：下游取消时 emit 会抛 AbortFlowException，
    // 若在 catch 中再次 emit 会破坏 Flow 的异常透明性并导致崩溃
    operator fun invoke(): Flow<Result<HomeData>> = flow {
        val result = try {
            Result.success(musicRepository.getHomeData())
        } catch (e: Exception) {
            Result.failure(e)
        }
        emit(result)
    }
}
