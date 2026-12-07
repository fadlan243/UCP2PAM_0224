package com.example.ternakku.util

import android.util.Patterns

// Aturannya disamakan dengan validasi di backend (auth.validation.js & hewan.validation.js)
// supaya request dari app tidak pernah ditolak karena validasi.
object Validators {

    fun username(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Username wajib diisi"
            v.length < 3 -> "Username minimal 3 karakter"
            v.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            else -> null
        }
    }

    fun email(value: String): String? = when {
        value.isBlank() -> "Email wajib diisi"
        !Patterns.EMAIL_ADDRESS.matcher(value).matches() -> "Format email salah"
        else -> null
    }

    fun passwordRegister(value: String): String? = when {
        value.isEmpty() -> "Password wajib diisi"
        value.length < 8 -> "Password minimal 8 karakter"
        else -> null
    }

    fun confirmPassword(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "Konfirmasi password wajib diisi"
        confirm != password -> "Konfirmasi password tidak sama"
        else -> null
    }

    // huruf (termasuk huruf beraksara lain), spasi, titik, apostrof, dan strip
    private val hurufRegex = Regex("""^\p{L}[\p{L}\s.'-]*$""")

    private fun validasiHuruf(value: String, label: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "$label wajib diisi"
            v.any { it.isDigit() } -> "$label tidak boleh mengandung angka"
            !hurufRegex.matches(v) -> "$label hanya boleh berisi huruf"
            else -> null
        }
    }

    fun nama(value: String): String? = validasiHuruf(value, "Nama hewan")

    fun jenis(value: String): String? = validasiHuruf(value, "Jenis hewan")
    fun harga(value: String): String? {
        if (value.isBlank()) return "Harga wajib diisi"
        val n = value.toLongOrNull() ?: return "Harga harus berupa angka"
        return when {
            n <= 0 -> "Harga harus lebih dari 0"
            n > 2_000_000_000L -> "Harga terlalu besar"
            else -> null
        }
    }

    fun tanggalLahir(value: String): String? = when {
        value.isBlank() -> "Tanggal lahir wajib dipilih"
        !Regex("""^\d{4}-\d{2}-\d{2}$""").matches(value) -> "Format tanggal salah (YYYY-MM-DD)"
        else -> null
    }
}