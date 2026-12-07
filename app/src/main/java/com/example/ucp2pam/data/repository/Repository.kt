package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.model.DataResponse
import com.example.ucp2pam.data.model.GenericResponse
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.model.LoginRequest
import com.example.ucp2pam.data.model.LoginResponse
import com.example.ucp2pam.data.model.RegisterRequest
import com.example.ucp2pam.data.model.Resource
import com.example.ucp2pam.data.remote.ApiService
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.Response
import java.io.IOException

class Repository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    val token: Flow<String?> = tokenManager.token
    val username: Flow<String?> = tokenManager.username

    // ---------- Auth ----------
    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        val result = safeCall { api.login(LoginRequest(email, password)) }
        if (result is Resource.Success) {
            val jwt = result.data.token
            if (jwt.isNullOrEmpty()) return Resource.Error("Token tidak diterima dari server")
            tokenManager.saveSession(jwt, result.data.user?.username ?: "")
        }
        return result
    }

    suspend fun register(username: String, email: String, password: String): Resource<GenericResponse> =
        safeCall { api.register(RegisterRequest(username, email, password)) }

    suspend fun logout() = tokenManager.clear()

    // ---------- Katalog (wajib token) ----------
    suspend fun getHewan(): Resource<DataResponse<List<Hewan>>> =
        safeCall(authRequired = true) { api.getHewan() }

    suspend fun getHewanById(id: Int): Resource<DataResponse<Hewan>> =
        safeCall(authRequired = true) { api.getHewanById(id) }

    suspend fun createHewan(request: HewanRequest): Resource<DataResponse<Hewan>> =
        safeCall(authRequired = true) { api.createHewan(request) }

    suspend fun updateHewan(id: Int, request: HewanRequest): Resource<DataResponse<Hewan>> =
        safeCall(authRequired = true) { api.updateHewan(id, request) }

    suspend fun deleteHewan(id: Int): Resource<GenericResponse> =
        safeCall(authRequired = true) { api.deleteHewan(id) }

    // ---------- Helper ----------
    private suspend fun <T> safeCall(
        authRequired: Boolean = false,
        block: suspend () -> Response<T>
    ): Resource<T> {
        return try {
            val response = block()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) Resource.Success(body)
                else Resource.Error("Respons server kosong", response.code())
            } else {
                val code = response.code()
                // Backend: 401 = token tidak ada, 403 = token tidak valid/kedaluwarsa
                if (authRequired && (code == 401 || code == 403)) {
                    tokenManager.clear()
                    Resource.Error("Sesi berakhir, silakan login kembali", code)
                } else {
                    Resource.Error(parseError(response), code)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server. Pastikan backend berjalan dan alamat API benar.")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Terjadi kesalahan tak terduga")
        }
    }

    /** Membaca pesan error dari body: { message } atau { errors: [{ msg }] } */
    private fun parseError(response: Response<*>): String {
        val fallback = "Terjadi kesalahan (kode ${response.code()})"
        val raw = try {
            response.errorBody()?.string()
        } catch (e: Exception) {
            null
        }
        if (raw.isNullOrBlank()) return fallback
        return try {
            val obj = JsonParser.parseString(raw).asJsonObject
            when {
                obj.has("message") && !obj.get("message").isJsonNull -> obj.get("message").asString
                obj.has("errors") -> obj.getAsJsonArray("errors")
                    .joinToString("\n") { it.asJsonObject.get("msg").asString }
                else -> fallback
            }
        } catch (e: Exception) {
            fallback
        }
    }
}