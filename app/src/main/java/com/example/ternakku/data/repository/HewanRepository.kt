package com.example.ternakku.data.repository

import com.example.ternakku.data.local.OwnershipManager
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.util.Resource
import com.example.ternakku.util.safeApiCall
import kotlinx.coroutines.flow.first

class HewanRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager,
    private val ownership: OwnershipManager
) {

    private fun <T> nonNull(data: T?): T = data ?: throw IllegalStateException("Data kosong dari server")

    private suspend fun currentUserId(): String = tokenManager.userId.first().orEmpty()

    // Hewan milik akun lain diperlakukan seperti tidak ada
    private suspend fun ensureOwned(userId: String, id: Int) {
        if (userId.isBlank() || !ownership.owns(userId, id)) {
            throw IllegalStateException("Hewan tidak ditemukan")
        }
    }

    suspend fun getAll(): Resource<List<HewanDto>> = safeApiCall {
        val userId = currentUserId()
        val owned = ownership.ownedIds(userId).first()
        api.getAllHewan().data.orEmpty().filter { it.id in owned }
    }

    suspend fun getById(id: Int): Resource<HewanDto> = safeApiCall {
        ensureOwned(currentUserId(), id)
        nonNull(api.getHewanById(id).data)
    }

    suspend fun create(body: HewanRequest): Resource<HewanDto> = safeApiCall {
        val userId = currentUserId()
        val created = nonNull(api.createHewan(body).data)
        if (userId.isNotBlank()) ownership.add(userId, created.id)
        created
    }

    suspend fun update(id: Int, body: HewanRequest): Resource<HewanDto> = safeApiCall {
        ensureOwned(currentUserId(), id)
        nonNull(api.updateHewan(id, body).data)
    }

    suspend fun delete(id: Int): Resource<String> = safeApiCall {
        val userId = currentUserId()
        ensureOwned(userId, id)
        val message = api.deleteHewan(id).message ?: "Data hewan berhasil dihapus"
        ownership.remove(userId, id)
        message
    }
}