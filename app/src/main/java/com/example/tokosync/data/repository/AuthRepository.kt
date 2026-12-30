package com.example.tokosync.data.repository

import com.example.tokosync.data.local.TokenManager
import com.example.tokosync.data.model.LoginRequest
import com.example.tokosync.data.model.RegisterRequest
import com.example.tokosync.data.remote.ApiService
import org.json.JSONObject
import retrofit2.HttpException

/** Repository untuk mengelola autentikasi pengguna dengan backend. */
class AuthRepository(
    private val api: ApiService,
    private val tokens: TokenManager
) {
    /** Melakukan login dan menyimpan token autentikasi. */
    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        try {
            val response = api.login(LoginRequest(email.trim(), password))
            val data = response.data ?: error(response.message ?: "Login gagal")
            tokens.save(data.accessToken, data.refreshToken)
        } catch (exception: HttpException) {
            val responseMessage = exception.response()?.errorBody()?.string()?.let { body ->
                runCatching { JSONObject(body).optString("message") }.getOrNull()
            }.orEmpty()
            val message = responseMessage.ifBlank {
                if (exception.code() == 401) "Email atau password salah" else "Login gagal (${exception.code()})"
            }
            error(message)
        }
    }

    /** Membuat akun admin baru. */
    suspend fun register(name: String, email: String, password: String): Result<Unit> =
        runCatching {
            try {
                val response = api.register(RegisterRequest(name, email, password))
                if (!response.success) error(response.message ?: "Registrasi gagal")
            } catch (exception: HttpException) {
                val message = exception.response()?.errorBody()?.string()?.let { body ->
                    runCatching { JSONObject(body).optString("message") }.getOrNull()
                }.orEmpty()
                error(message.ifBlank { "Registrasi gagal" })
            }
        }

    /** Menghapus token lokal saat pengguna keluar dari aplikasi. */
    suspend fun logout() = tokens.clear()
}
