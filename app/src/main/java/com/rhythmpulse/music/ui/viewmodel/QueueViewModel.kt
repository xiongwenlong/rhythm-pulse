package com.rhythmpulse.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rhythmpulse.music.domain.model.Track
import com.rhythmpulse.music.domain.repository.PlayerRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class QueueViewModel(
    private val playerRepository: PlayerRepository
) : ViewModel() {

    val queue: StateFlow<List<Track>> = playerRepository.observeQueue()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    fun addToQueue(track: Track) {
        viewModelScope.launch {
            playerRepository.addToQueue(track)
        }
    }

    fun removeFromQueue(index: Int) {
        viewModelScope.launch {
            val currentList = queue.value
            if (index in currentList.indices) {
                val updatedList = currentList.filterIndexed { i, _ -> i != index }
                playerRepository.clearQueue()
                updatedList.forEach {
                    playerRepository.addToQueue(it)
                }
            }
        }
    }

    fun clearQueue() {
        viewModelScope.launch {
            playerRepository.clearQueue()
        }
    }

    fun playFromQueue(index: Int) {
        viewModelScope.launch {
            _currentIndex.value = index
        }
    }
}
