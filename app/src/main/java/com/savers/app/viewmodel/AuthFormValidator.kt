package com.savers.app.viewmodel

/**
 * Validasi form autentikasi di sisi klien mengikuti SRS Savers v0.4 dan docs/API_CONTRACT_v0.4.md:
 * - Nama lengkap: 1-100 karakter setelah trim.
 * - Email: format email valid, maksimal 150 karakter setelah trim.
 * - Kata sandi: 8-72 karakter (batas bcrypt).
 * - Konfirmasi kata sandi: wajib sama dengan kata sandi.
 */
object AuthFormValidator {
    const val NAME_MAX_LENGTH = 100
    const val EMAIL_MAX_LENGTH = 150
    const val PASSWORD_MIN_LENGTH = 8
    const val PASSWORD_MAX_LENGTH = 72

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Nama lengkap wajib diisi."
            trimmed.length > NAME_MAX_LENGTH -> "Nama lengkap maksimal $NAME_MAX_LENGTH karakter."
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email wajib diisi."
            trimmed.length > EMAIL_MAX_LENGTH -> "Email maksimal $EMAIL_MAX_LENGTH karakter."
            !EMAIL_REGEX.matches(trimmed) -> "Format email tidak valid."
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isEmpty() -> "Kata sandi wajib diisi."
            password.length < PASSWORD_MIN_LENGTH -> "Kata sandi minimal $PASSWORD_MIN_LENGTH karakter."
            password.length > PASSWORD_MAX_LENGTH -> "Kata sandi maksimal $PASSWORD_MAX_LENGTH karakter."
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isEmpty() -> "Konfirmasi kata sandi wajib diisi."
            confirmPassword != password -> "Konfirmasi kata sandi tidak cocok."
            else -> null
        }
    }
}
