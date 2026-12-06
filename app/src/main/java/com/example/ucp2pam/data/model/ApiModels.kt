package com.example.ucp2pam.data.model


import com.google.gson.annotations.SerializedName

// ---------- Auth ----------
data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserDto(
    val id: String?,
    val username: String?
)

// Respons login backend: { message, token, user }
data class LoginResponse(
    val message: String?,
    val token: String?,
    val user: UserDto?
)

// Respons umum: { success?, message }  (register, delete, dll.)
data class GenericResponse(
    val success: Boolean?,
    val message: String?
)

// ---------- Katalog Hewan ----------
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val harga: Int,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val status: String
)

// Respons katalog: { success, message, data }
data class DataResponse<T>(
    val success: Boolean?,
    val message: String?,
    val data: T?
)