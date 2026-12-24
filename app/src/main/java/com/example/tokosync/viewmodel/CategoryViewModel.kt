package com.example.tokosync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tokosync.data.model.Category
import com.example.tokosync.data.model.CategoryRequest
import com.example.tokosync.R
import com.example.tokosync.data.remote.RetrofitClient
import com.example.tokosync.data.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Menyimpan kondisi tampilan halaman kategori. */
data class CategoryUiState(
    val isLoading: Boolean = false,
    val categories: List<Category> = emptyList(),
    val errorMessage: String? = null
)

