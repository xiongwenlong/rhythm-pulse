package com.rhythmpulse.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rhythmpulse.music.domain.model.PlayerState
import com.rhythmpulse.music.domain.model.Track
import com.rhythmpulse.music.domain.usecase.ControlPlaybackUseCase
import com.rhythmpulse.music.domain.usecase.ObservePlayerStateUseCase
import com.rhythmpulse.music.domain.usecase.PlayTrackUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlayerViewModel(
    private val playTrackUseCase: PlayTrackUseCase,
    private val controlPlaybackUseCase: ControlPlaybackUseCase,
    observePlayerStateUseCase: ObservePlayerStateUseCase
) : ViewModel() {

    val playerState = observePlayerStateUseCase()

    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack: StateFlow<Track?> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    init {
        viewModelScope.launch {
            playerState.collect { state ->
                _isPlaying.value = state is PlayerState.Playing
            }
        }
    }

    fun playTrack(track: Track) {
        viewModelScope.launch {
            _currentTrack.value = track
            playTrackUseCase(track)
        }
    }

    fun pause() {
        viewModelScope.launch {
            controlPlaybackUseCase.pause()
        }
    }

    fun resume() {
        viewModelScope.launch {
            controlPlaybackUseCase.resume()
        }
    }

    fun togglePlayback() {
        if (_isPlaying.value) {
            pause()
        } else {
            resume()
        }
    }

    fun playPause() {
        togglePlayback()
    }

    fun next() {
        viewModelScope.launch {
            controlPlaybackUseCase.next()
        }
    }

    fun previous() {
        viewModelScope.launch {
            controlPlaybackUseCase.previous()
        }
    }

    fun seekTo(positionMs: Long) {
        viewModelScope.launch {
            controlPlaybackUseCase.seekTo(positionMs)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        viewModelScope.launch {
            controlPlaybackUseCase.setSpeed(speed)
        }
    }
}