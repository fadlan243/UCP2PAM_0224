package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.util.Resource
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.ternakku.data.model.StatusHewan

data class HewanListUiState(
    val isLoading: Boolean = false,
    val items: List<HewanDto> = emptyList(),
    val query: String = "",
    val statusFilter: String? = null, // null = semua
    val errorMessage: String? = null
) {
    // "S" di CRUDS = Search: cari berdasarkan nama / jenis, bisa digabung filter status
    val filtered: List<HewanDto>
        get() = items.filter { h ->
            val q = query.trim()
            val matchQuery = q.isEmpty() ||
                    h.nama.contains(q, ignoreCase = true) ||
                    h.jenis.contains(q, ignoreCase = true)
            val matchStatus = statusFilter == null || h.status.equals(statusFilter, ignoreCase = true)
            matchQuery && matchStatus
        }
    // Perbandingan stok: jumlah hewan TERSEDIA per jenis (maks. 5 jenis terbanyak)
    val stokTersedia: Map<String, Int>
        get() = items
            .filter { it.status.equals(StatusHewan.TERSEDIA, ignoreCase = true) }
            .groupingBy { it.jenis.trim().replaceFirstChar { c -> c.uppercase() } }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
            .take(5)
            .toMap()
}

class HewanListViewModel(
    private val repo: HewanRepository,
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HewanListUiState())
    val state: StateFlow<HewanListUiState> = _state.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    val username: Flow<String?> = authRepo.username

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repo.getAll()) {
                is Resource.Success -> _state.update { it.copy(isLoading = false, items = result.data) }
                is Resource.Error -> {
                    _state.update { it.copy(isLoading = false, errorMessage = result.message) }
                    _messages.send(result.message)
                }
            }
        }
    }

    fun onQueryChange(value: String) = _state.update { it.copy(query = value) }

    fun onStatusFilterChange(value: String?) = _state.update { it.copy(statusFilter = value) }

    fun delete(item: HewanDto) {
        viewModelScope.launch {
            when (val result = repo.delete(item.id)) {
                is Resource.Success -> {
                    _messages.send(result.data)
                    load()
                }
                is Resource.Error -> _messages.send(result.message)
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepo.logout()
            onDone()
        }
    }

}