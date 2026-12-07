package com.example.ternakku.ui.hewan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.util.Resource
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanDetailUiState(
    val isLoading: Boolean = true,
    val item: HewanDto? = null,
    val errorMessage: String? = null
)

class HewanDetailViewModel(
    private val repo: HewanRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val id: Int = savedStateHandle.get<Int>("id") ?: -1

    private val _state = MutableStateFlow(HewanDetailUiState())
    val state: StateFlow<HewanDetailUiState> = _state.asStateFlow()

    private val _deleted = Channel<String>(Channel.BUFFERED)
    val deleted = _deleted.receiveAsFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repo.getById(id)) {
                is Resource.Success -> _state.update { HewanDetailUiState(isLoading = false, item = result.data) }
                is Resource.Error -> _state.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun delete() {
        viewModelScope.launch {
            when (val result = repo.delete(id)) {
                is Resource.Success -> _deleted.send(result.data)
                is Resource.Error -> _messages.send(result.message)
            }
        }
    }
}