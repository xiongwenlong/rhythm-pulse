package com.rhythmpulse.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rhythmpulse.music.domain.model.HomeData
import com.rhythmpulse.music.domain.usecase.GetHomeDataUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(val data: HomeData) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel(
    private val getHomeDataUseCase: GetHomeDataUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                getHomeDataUseCase().collect { result ->
                    result.onSuccess { data ->
                        _uiState.value = HomeUiState.Success(data)
                    }.onFailure { throwable ->
                        _uiState.value = HomeUiState.Error(
                            throwable.message ?: "加载失败，请检查网络连接"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(
                    e.message ?: "未知错误"
                )
            }
        }
    }

    fun retry() {
        loadHomeData()
    }
}