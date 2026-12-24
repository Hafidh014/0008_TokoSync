package com.example.tokosync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tokosync.R
import com.example.tokosync.data.local.TokenManager
import com.example.tokosync.data.remote.RetrofitClient
import com.example.tokosync.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collect

/** Menyimpan state autentikasi untuk kebutuhan tampilan. */
data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isRegistered: Boolean = false,
    val errorMessage: String? = null,
    val errorResId: Int? = null
)

/** ViewModel yang mengatur proses login, registrasi, dan logout. */
class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository(
        api = RetrofitClient.api(application),
        tokens = TokenManager(application)
    )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    init {
        viewModelScope.launch {
            val manager = TokenManager(getApplication<Application>())
            if (manager.accessToken.first() != null) {
                _uiState.value = AuthUiState(isLoggedIn = true)
            }
            manager.sessionExpired.collect {
                if (it) _uiState.value = AuthUiState()
            }
        }
    }

    /** Memvalidasi input lalu menjalankan login melalui repository. */
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorResId = R.string.required_login_fields)
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            repository.login(email, password).fold(
                { _uiState.value = AuthUiState(isLoggedIn = true) },
                { _uiState.value = AuthUiState(errorMessage = it.message) }
            )
        }
    }

    /** Memvalidasi input lalu membuat akun baru melalui repository. */
    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorResId = R.string.required_register_fields)
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            repository.register(name, email, password).fold(
                { _uiState.value = AuthUiState(isRegistered = true) },
                { _uiState.value = AuthUiState(errorMessage = it.message) }
            )
        }
    }

    /** Mengembalikan tampilan ke form login setelah registrasi berhasil. */
    fun clearRegistrationState() {
        _uiState.value = AuthUiState()
    }

    /** Menghapus sesi pengguna dan mengembalikan state ke kondisi awal. */
    /** Mengamati token dan mengeluarkan pengguna saat sesi kedaluwarsa. */
    fun observeSession() {
        viewModelScope.launch {
            TokenManager(getApplication<Application>()).sessionExpired.collect {
                if (it) _uiState.value = AuthUiState()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = AuthUiState()
        }
    }
}
