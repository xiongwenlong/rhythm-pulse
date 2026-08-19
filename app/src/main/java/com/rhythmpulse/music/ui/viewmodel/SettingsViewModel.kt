package com.rhythmpulse.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.rhythmpulse.music.data.remote.ApiConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class SettingsUiState {
    data class Success(
        val jamendoClientId: String,
        val useJamendo: Boolean,
        val useLocalMusic: Boolean,
        val localMusicCount: Int
    ) : SettingsUiState()
    data object Loading : SettingsUiState()
}

class SettingsViewModel(
    private val apiConfig: ApiConfig
) : ViewModel() {

    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Loading)
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _localMusicCount = MutableStateFlow(0)
    val localMusicCount: StateFlow<Int> = _localMusicCount.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        _uiState.value = SettingsUiState.Success(
            jamendoClientId = apiConfig.jamendoClientId,
            useJamendo = apiConfig.hasJamendoClientId(),
            useLocalMusic = false,
            localMusicCount = _localMusicCount.value
        )
    }

    fun saveJamendoClientId(clientId: String) {
        apiConfig.jamendoClientId = clientId.trim()
        loadSettings()
    }

    fun clearJamendoClientId() {
        apiConfig.clearJamendoClientId()
        loadSettings()
    }

    fun isJamendoConfigured(): Boolean = apiConfig.hasJamendoClientId()

    fun setLocalMusicCount(count: Int) {
        _localMusicCount.value = count
        val currentState = _uiState.value
        if (currentState is SettingsUiState.Success) {
            _uiState.value = currentState.copy(localMusicCount = count)
        }
    }
}
