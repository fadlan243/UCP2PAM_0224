package com.example.ternakku.util

import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> parseHttpError(this)
    is SocketTimeoutException -> "Koneksi timeout, coba lagi ya."
    is IOException -> "Gagal terhubung ke server. Pastikan backend sudah jalan dan BASE_URL benar."
    else -> message ?: "Terjadi kesalahan yang tidak terduga"
}

// Backend ngirim error dalam 2 bentuk:
// 1. { message: "..." }                         -> dari controller / middleware
// 2. { success:false, errors:[{ msg: "..." }] } -> dari express-validator
private fun parseHttpError(e: HttpException): String {
    val body = try {
        e.response()?.errorBody()?.string()
    } catch (_: Exception) {
        null
    }

    if (!body.isNullOrBlank()) {
        try {
            val json = JsonParser.parseString(body).asJsonObject
            val msg = json.get("message")
            if (msg != null && !msg.isJsonNull) {
                val text = msg.asString
                // Sequelize cuma kirim "Validation error" polos kalau data bentrok dengan unique constraint
                return if (text.equals("Validation error", ignoreCase = true)) {
                    "Data bentrok dengan data yang sudah tersimpan di server"
                } else {
                    text
                }
            }

            val errors = json.get("errors")
            if (errors != null && errors.isJsonArray) {
                val list = errors.asJsonArray.mapNotNull {
                    it.asJsonObject.get("msg")?.asString
                }
                if (list.isNotEmpty()) return list.joinToString("\n")
            }
        } catch (_: Exception) {
            // body bukan json, lanjut ke fallback
        }
    }

    return when (e.code()) {
        401 -> "Akses ditolak, silakan login terlebih dahulu"
        403 -> "Token tidak valid atau kadaluarsa"
        404 -> "Data tidak ditemukan"
        in 500..599 -> "Server sedang bermasalah"
        else -> "Terjadi kesalahan (kode ${e.code()})"
    }
}