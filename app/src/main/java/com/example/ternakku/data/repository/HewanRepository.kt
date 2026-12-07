package com.example.ternakku.data.repository

import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.util.Resource
import com.example.ternakku.util.safeApiCall

class HewanRepository(private val api: ApiService) {

    private fun <T> nonNull(data: T?): T = data ?: throw IllegalStateException("Data kosong dari server")

    suspend fun getAll(): Resource<List<HewanDto>> =
        safeApiCall { api.getAllHewan().data.orEmpty() }

    suspend fun getById(id: Int): Resource<HewanDto> =
        safeApiCall { nonNull(api.getHewanById(id).data) }

    suspend fun create(body: HewanRequest): Resource<HewanDto> =
        safeApiCall { nonNull(api.createHewan(body).data) }

    suspend fun update(id: Int, body: HewanRequest): Resource<HewanDto> =
        safeApiCall { nonNull(api.updateHewan(id, body).data) }

    suspend fun delete(id: Int): Resource<String> =
        safeApiCall { api.deleteHewan(id).message ?: "Data hewan berhasil dihapus" }
}