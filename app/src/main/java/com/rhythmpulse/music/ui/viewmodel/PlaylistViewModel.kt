package com.rhythmpulse.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rhythmpulse.music.domain.model.Playlist
import com.rhythmpulse.music.domain.usecase.GetPlaylistDetailUseCase
import com.rhythmpulse.music.domain.usecase.PlayPlaylistUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class PlaylistUiState {
    data object Loading : PlaylistUiState()
    data class Success(val playlist: Playlist) : PlaylistUiState()
    data class Error(val message: String) : PlaylistUiState()
}

class PlaylistViewModel(
    private val getPlaylistDetailUseCase: GetPlaylistDetailUseCase,
    private val playPlaylistUseCase: PlayPlaylistUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<PlaylistUiState>(PlaylistUiState.Loading)
    val uiState: StateFlow<PlaylistUiState> = _uiState.asStateFlow()

    fun loadPlaylist(playlistId: String, playlistName: String = "") {
        viewModelScope.launch {
            _uiState.value = PlaylistUiState.Loading
            try {
                getPlaylistDetailUseCase(playlistId, playlistName).collect { result ->
                    result.onSuccess { playlist ->
                        _uiState.value = PlaylistUiState.Success(playlist)
                    }.onFailure { throwable ->
                        _uiState.value = PlaylistUiState.Error(
                            throwable.message ?: "加载失败，请检查网络连接"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = PlaylistUiState.Error(
                    e.message ?: "未知错误"
                )
            }
        }
    }

    fun retry(playlistId: String, playlistName: String = "") {
        loadPlaylist(playlistId, playlistName)
    }

    fun playAll() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state is PlaylistUiState.Success) {
                playPlaylistUseCase(state.playlist)
            }
        }
    }
}
