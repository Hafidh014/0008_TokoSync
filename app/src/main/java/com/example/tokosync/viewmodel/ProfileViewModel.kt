package com.example.tokosync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tokosync.data.model.User
import com.example.tokosync.data.remote.RetrofitClient
import com.example.tokosync.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Menyimpan state tampilan profil pengguna. */
data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val errorMessage: String? = null
)

/** ViewModel yang menghubungkan halaman profil dengan repository. */
class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProfileRepository(RetrofitClient.api(application))
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    init { loadProfile() }

    /** Memuat data profil pengguna dari backend. */
    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState(isLoading = true)
            repository.getProfile().fold(
                { _uiState.value = ProfileUiState(user = it) },
                { _uiState.value = ProfileUiState(errorMessage = it.message) }
            )
        }
    }
}
