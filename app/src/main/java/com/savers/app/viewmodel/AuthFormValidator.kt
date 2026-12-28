package com.savers.app.viewmodel

/**
 * Validasi form autentikasi di sisi klien mengikuti SRS Savers v0.4 dan docs/API_CONTRACT_v0.4.md:
 * - Nama lengkap: 1-100 karakter setelah trim.
 * - Email: format email valid, maksimal 150 karakter setelah trim.
 * - Kata sandi Register: minimal 8 karakter Unicode, maksimal 72 byte UTF-8 (batas bcrypt).
 * - Kata sandi Login: wajib diisi (tanpa batas minimum registrasi).
 * - Konfirmasi kata sandi: wajib sama dengan kata sandi.
 */
object AuthFormValidator {
    const val NAME_MAX_LENGTH = 100
    const val EMAIL_MAX_LENGTH = 150
    const val PASSWORD_MIN_UNICODE_CHARS = 8
    const val PASSWORD_MAX_UTF8_BYTES = 72

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Nama lengkap wajib diisi."
            trimmed.codePointCount(0, trimmed.length) > NAME_MAX_LENGTH ->
                "Nama lengkap maksimal $NAME_MAX_LENGTH karakter."
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Alamat email wajib diisi."
            trimmed.length > EMAIL_MAX_LENGTH -> "Alamat email maksimal $EMAIL_MAX_LENGTH karakter."
            !EMAIL_REGEX.matches(trimmed) -> "Format alamat email tidak valid. Contoh: nama@email.com."
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? {
        return if (password.isEmpty()) {
            "Kata sandi wajib diisi."
        } else {
            null
        }
    }

    fun validateRegistrationPassword(password: String): String? {
        val unicodeCharCount = password.codePointCount(0, password.length)
        val utf8ByteCount = password.toByteArray(Charsets.UTF_8).size
        return when {
            password.isEmpty() -> "Kata sandi wajib diisi."
            unicodeCharCount < PASSWORD_MIN_UNICODE_CHARS ->
                "Kata sandi minimal $PASSWORD_MIN_UNICODE_CHARS karakter."
            utf8ByteCount > PASSWORD_MAX_UTF8_BYTES ->
                "Kata sandi melebihi batas maksimum $PASSWORD_MAX_UTF8_BYTES byte UTF-8."
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isEmpty() -> "Konfirmasi kata sandi wajib diisi."
            confirmPassword != password -> "Konfirmasi kata sandi tidak cocok dengan kata sandi."
            else -> null
        }
    }
}
