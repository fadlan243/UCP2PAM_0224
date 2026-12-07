package com.example.ternakku.util

import kotlin.coroutines.cancellation.CancellationException

sealed interface Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>
    data class Error(val message: String) : Resource<Nothing>
}

// Bungkus semua pemanggilan API biar error-nya rapi jadi pesan yang bisa dibaca user
suspend fun <T> safeApiCall(block: suspend () -> T): Resource<T> =
    try {
        Resource.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Resource.Error(e.toUserMessage())
    }