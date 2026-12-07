package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.remote.ServiceLocator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Memantau status login (berdasarkan token tersimpan). null = masih memuat. */
class SessionViewModel : ViewModel() {
    private val repo = ServiceLocator.repository

    val isLoggedIn: StateFlow<Boolean?> = repo.token
        .map<String?, Boolean?> { !it.isNullOrEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun logout() {
        viewModelScope.launch { repo.logout() }
    }
}