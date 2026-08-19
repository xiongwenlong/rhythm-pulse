package com.rhythmpulse.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rhythmpulse.music.domain.model.Track
import com.rhythmpulse.music.domain.usecase.SearchTracksUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SearchUiState {
    data object Idle : SearchUiState()
    data object Loading : SearchUiState()
    data class Success(val results: List<Track>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val searchTracksUseCase: SearchTracksUseCase
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun search(query: String) {
        _query.value = query
        if (query.isBlank()) {
            _uiState.value = SearchUiState.Idle
            return
        }
        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            try {
                searchTracksUseCase(query).collect { result ->
                    result.onSuccess { tracks ->
                        _uiState.value = SearchUiState.Success(tracks)
                    }.onFailure { throwable ->
                        _uiState.value = SearchUiState.Error(
                            throwable.message ?: "搜索失败，请检查网络连接"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = SearchUiState.Error(
                    e.message ?: "未知错误"
                )
            }
        }
    }

    fun clearResults() {
        _query.value = ""
        _uiState.value = SearchUiState.Idle
    }
}
