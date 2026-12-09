package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.ownershipDataStore by preferencesDataStore(name = "ternak_ownership")

// Mencatat id hewan mana yang dimiliki akun mana.
// Backend tidak punya kolom pemilik, jadi pemisahan data per akun dilakukan di sini.
class OwnershipManager(private val context: Context) {

    private fun key(userId: String) = stringSetPreferencesKey("owned_$userId")

    fun ownedIds(userId: String): Flow<Set<Int>> =
        context.ownershipDataStore.data.map { prefs ->
            prefs[key(userId)].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
        }

    suspend fun owns(userId: String, hewanId: Int): Boolean =
        ownedIds(userId).first().contains(hewanId)

    suspend fun add(userId: String, hewanId: Int) {
        context.ownershipDataStore.edit { prefs ->
            prefs[key(userId)] = prefs[key(userId)].orEmpty() + hewanId.toString()
        }
    }

    suspend fun remove(userId: String, hewanId: Int) {
        context.ownershipDataStore.edit { prefs ->
            prefs[key(userId)] = prefs[key(userId)].orEmpty() - hewanId.toString()
        }
    }
}