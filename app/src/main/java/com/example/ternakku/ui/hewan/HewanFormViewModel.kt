package com.example.ternakku.ui.hewan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.util.Resource
import com.example.ternakku.util.Validators
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = StatusHewan.TERSEDIA,
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,
    val isLoading: Boolean = false, // lagi ngambil data lama (mode edit)
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

sealed interface FormEvent {
    data class Saved(val message: String) : FormEvent
}

class HewanFormViewModel(
    private val repo: HewanRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // id = -1 artinya mode tambah, selain itu mode edit
    private val id: Int = savedStateHandle.get<Int>("id") ?: -1
    val isEdit: Boolean = id != -1

    private val _state = MutableStateFlow(HewanFormUiState(isLoading = isEdit))
    val state: StateFlow<HewanFormUiState> = _state.asStateFlow()

    private val _events = Channel<FormEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        if (isEdit) loadExisting()
    }

    private fun loadExisting() {
        viewModelScope.launch {
            when (val result = repo.getById(id)) {
                is Resource.Success -> {
                    val h = result.data
                    _state.update {
                        it.copy(
                            nama = h.nama,
                            jenis = h.jenis,
                            tanggalLahir = h.tanggalLahir?.take(10).orEmpty(),
                            harga = h.harga.toString(),
                            status = h.status ?: StatusHewan.TERSEDIA,
                            isLoading = false
                        )
                    }
                }
                is Resource.Error -> _state.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onNamaChange(v: String) = _state.update { it.copy(nama = v, namaError = null) }
    fun onJenisChange(v: String) = _state.update { it.copy(jenis = v, jenisError = null) }
    fun onTanggalChange(v: String) = _state.update { it.copy(tanggalLahir = v, tanggalError = null) }
    fun onHargaChange(v: String) = _state.update { it.copy(harga = v, hargaError = null) }
    fun onStatusChange(v: String) = _state.update { it.copy(status = v) }
    fun clearError() = _state.update { it.copy(errorMessage = null) }

    fun save() {
        val s = _state.value
        if (s.isSaving || s.isLoading) return

        val namaErr = Validators.nama(s.nama)
        val jenisErr = Validators.jenis(s.jenis)
        val tanggalErr = Validators.tanggalLahir(s.tanggalLahir)
        val hargaErr = Validators.harga(s.harga)

        if (listOf(namaErr, jenisErr, tanggalErr, hargaErr).any { it != null }) {
            _state.update {
                it.copy(namaError = namaErr, jenisError = jenisErr, tanggalError = tanggalErr, hargaError = hargaErr)
            }
            return
        }

        val body = HewanRequest(
            nama = s.nama.trim(),
            jenis = s.jenis.trim(),
            tanggalLahir = s.tanggalLahir,
            harga = s.harga.toInt(),
            status = s.status
        )

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (isEdit) repo.update(id, body) else repo.create(body)
            when (result) {
                is Resource.Success -> {
                    _state.update { it.copy(isSaving = false) }
                    _events.send(
                        FormEvent.Saved(if (isEdit) "Data berhasil diperbarui" else "Data berhasil ditambahkan")
                    )
                }
                is Resource.Error -> _state.update { it.copy(isSaving = false, errorMessage = result.message) }
            }
        }
    }
}