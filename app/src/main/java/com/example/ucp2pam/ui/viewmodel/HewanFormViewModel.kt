package com.example.ucp2pam.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.model.Resource
import com.example.ucp2pam.data.remote.ServiceLocator
import kotlinx.coroutines.launch

/** Dipakai untuk Tambah (tanpa id) dan Edit (id dari argumen navigasi). */
class HewanFormViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val repo = ServiceLocator.repository

    private val editId: Int? = savedStateHandle.get<Int>("id")?.takeIf { it >= 0 }
    val isEdit: Boolean = editId != null

    var nama by mutableStateOf("")
    var jenis by mutableStateOf("")
    var harga by mutableStateOf("")
    var tanggalLahir by mutableStateOf("")
    var status by mutableStateOf("tersedia")

    var isLoading by mutableStateOf(false)
        private set
    var isSaving by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init {
        if (editId != null) loadData(editId)
    }

    private fun loadData(id: Int) {
        viewModelScope.launch {
            isLoading = true
            when (val result = repo.getHewanById(id)) {
                is Resource.Success -> result.data.data?.let {
                    nama = it.nama
                    jenis = it.jenis
                    harga = it.harga.toString()
                    tanggalLahir = it.tanggalLahir?.take(10) ?: ""
                    status = it.status
                }
                is Resource.Error -> error = result.message
            }
            isLoading = false
        }
    }

    fun save(onSuccess: () -> Unit) {
        val n = nama.trim()
        val j = jenis.trim()
        val h = harga.trim().toIntOrNull()
        val t = tanggalLahir.trim()

        if (n.isEmpty()) { error = "Nama hewan wajib diisi"; return }
        if (j.isEmpty()) { error = "Jenis hewan wajib diisi"; return }
        if (h == null || h <= 0) { error = "Harga harus berupa angka lebih dari 0"; return }
        if (t.isNotEmpty() && !Regex("""\d{4}-\d{2}-\d{2}""").matches(t)) {
            error = "Format tanggal lahir harus YYYY-MM-DD"
            return
        }

        val request = HewanRequest(
            nama = n,
            jenis = j,
            harga = h,
            tanggalLahir = t.ifEmpty { null },
            status = status
        )

        viewModelScope.launch {
            isSaving = true
            error = null
            val result = if (editId != null) repo.updateHewan(editId, request)
            else repo.createHewan(request)
            isSaving = false
            when (result) {
                is Resource.Success -> onSuccess()
                is Resource.Error -> error = result.message
            }
        }
    }
}