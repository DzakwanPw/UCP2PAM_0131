package com.example.ucp2pam.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.Resource
import com.example.ucp2pam.data.remote.ServiceLocator
import kotlinx.coroutines.launch

sealed interface ListUiState {
    data object Loading : ListUiState
    data class Success(val items: List<Hewan>) : ListUiState
    data class Error(val message: String) : ListUiState
}

class HewanListViewModel : ViewModel() {
    private val repo = ServiceLocator.repository

    var uiState by mutableStateOf<ListUiState>(ListUiState.Loading)
        private set

    var query by mutableStateOf("")
        private set

    /** Pesan singkat untuk Snackbar (mis. hasil hapus). */
    var message by mutableStateOf<String?>(null)
        private set

    fun onQueryChange(value: String) {
        query = value
    }

    fun consumeMessage() {
        message = null
    }

    fun load() {
        viewModelScope.launch {
            if (uiState !is ListUiState.Success) uiState = ListUiState.Loading
            when (val result = repo.getHewan()) {
                is Resource.Success -> uiState = ListUiState.Success(result.data.data ?: emptyList())
                is Resource.Error -> uiState = ListUiState.Error(result.message)
            }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            when (val result = repo.deleteHewan(id)) {
                is Resource.Success -> {
                    message = result.data.message ?: "Data hewan berhasil dihapus"
                    load()
                }
                is Resource.Error -> message = result.message
            }
        }
    }
}