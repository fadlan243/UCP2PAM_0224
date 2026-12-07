package com.example.ternakku.data.remote

import com.example.ternakku.data.local.SessionEvents
import com.example.ternakku.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val isAuthCall = request.url.encodedPath.contains("/auth/")

        val builder = request.newBuilder()
        if (!isAuthCall) {
            val token = runBlocking { tokenManager.token.first() }
            if (!token.isNullOrBlank()) {
                builder.addHeader("Authorization", "Bearer $token")
            }
        }

        val response = chain.proceed(builder.build())

        // Backend: 401 = token tidak ada, 403 = token invalid/kadaluarsa
        // Kalau kena di endpoint yang dilindungi -> hapus sesi lalu paksa balik ke login
        if (!isAuthCall && (response.code == 401 || response.code == 403)) {
            runBlocking { tokenManager.clear() }
            SessionEvents.notifyExpired()
        }
        return response
    }
}