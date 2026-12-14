package com.example.tokosync.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private val Context.tokenStore by preferencesDataStore("tokosync_tokens")

/** Mengelola penyimpanan access token dan refresh token pada DataStore. */
class TokenManager(private val context: Context) {
    private val accessKey = stringPreferencesKey("access_token")
    private val refreshKey = stringPreferencesKey("refresh_token")
    private val _sessionExpired = MutableStateFlow(false)

    /** Mengambil access token terbaru dari DataStore. */
    val accessToken: Flow<String?> = context.tokenStore.data.map { it[accessKey] }

    /** Mengamati status sesi yang kedaluwarsa. */
    val sessionExpired: StateFlow<Boolean> = _sessionExpired

    /** Menyimpan token baru dan mengaktifkan kembali sesi. */
    suspend fun save(access: String, refresh: String) {
        context.tokenStore.edit {
            it[accessKey] = access
            it[refreshKey] = refresh
        }
        _sessionExpired.value = false
    }

    /** Mengambil refresh token dari DataStore. */
    suspend fun refreshToken(): String? = context.tokenStore.data.map { it[refreshKey] }.first()

    /** Menghapus seluruh token dan menandai sesi sebagai kedaluwarsa. */
    suspend fun clear() {
        context.tokenStore.edit { it.clear() }
        _sessionExpired.value = true
    }
}
