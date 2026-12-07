package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// ---------- AUTH ----------
data class RegisterRequest(val username: String, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)

data class UserDto(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

data class RegisterResponse(
    val message: String? = null,
    val data: UserDto? = null
)

// ---------- KATALOG HEWAN ----------
object StatusHewan {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
}

data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String? = StatusHewan.TERSEDIA
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String,
    val harga: Int,
    val status: String
)

data class ApiResponse<T>(
    val success: Boolean? = null,
    val message: String? = null,
    val data: T? = null
)

data class MessageResponse(
    val success: Boolean? = null,
    val message: String? = null
)