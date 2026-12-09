package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.util.Resource
import com.example.ternakku.util.safeApiCall
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    val username: Flow<String?> = tokenManager.username

    suspend fun login(email: String, password: String): Resource<LoginResponse> = safeApiCall {
        val res = api.login(LoginRequest(email, password))
        val token = res.token
        if (token.isNullOrBlank()) throw IllegalStateException("Token tidak ditemukan pada response server")
        tokenManager.saveSession(
            token,
            res.user?.username.orEmpty(),
            res.user?.id.orEmpty()
        )
        res
    }

    suspend fun register(username: String, email: String, password: String): Resource<RegisterResponse> {
        val result = safeApiCall { api.register(RegisterRequest(username, email, password)) }

        // Backend sudah menangani email kembar dengan pesan jelas, jadi "Validation error" polos
        // di sini berarti username bentrok (MySQL menganggap huruf besar/kecil sama).
        if (result is Resource.Error && result.message.equals("Data bentrok dengan data yang sudah tersimpan di server", ignoreCase = true)) {
            return Resource.Error("Username \"$username\" sudah digunakan (huruf besar/kecil dianggap sama). Coba username lain.")
        }
        return result
    }

    suspend fun logout() = tokenManager.clear()
}