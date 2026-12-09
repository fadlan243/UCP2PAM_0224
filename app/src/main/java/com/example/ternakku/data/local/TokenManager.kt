package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "ternak_session")

// Nyimpen JWT + username di DataStore
class TokenManager(private val context: Context) {
    private val tokenKey = stringPreferencesKey("jwt_token")
    private val usernameKey = stringPreferencesKey("username")

    val token: Flow<String?> = context.sessionDataStore.data.map { it[tokenKey] }
    val username: Flow<String?> = context.sessionDataStore.data.map { it[usernameKey] }

    private val userIdKey = stringPreferencesKey("user_id")

    val userId: Flow<String?> = context.sessionDataStore.data.map { it[userIdKey] }

    suspend fun saveSession(token: String, username: String, userId: String) {
        context.sessionDataStore.edit {
            it[tokenKey] = token
            it[usernameKey] = username
            it[userIdKey] = userId
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}

// Dipakai interceptor buat ngasih tau UI kalau token ditolak server (401/403)
object SessionEvents {
    private val _expired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val expired: SharedFlow<Unit> = _expired.asSharedFlow()

    fun notifyExpired() {
        _expired.tryEmit(Unit)
    }
}