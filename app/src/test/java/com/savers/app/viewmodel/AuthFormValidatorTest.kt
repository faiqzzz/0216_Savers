package com.savers.app.viewmodel

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AuthFormValidatorTest {
    @Test
    fun validateName_countsUnicodeCodePointsConsistently() {
        assertNotNull(AuthFormValidator.validateName("   "))
        // 100 emoji = 200 UTF-16 code units, tetapi hanya 100 karakter Unicode -> harus valid
        assertNull(AuthFormValidator.validateName("😀".repeat(100)))
        // 101 emoji = 101 karakter Unicode -> harus ditolak
        assertNotNull(AuthFormValidator.validateName("😀".repeat(101)))
    }

    @Test
    fun validateEmail_rejectsMalformedAndEmptyAddresses() {
        assertNotNull(AuthFormValidator.validateEmail(""))
        assertNotNull(AuthFormValidator.validateEmail("bukan-email"))
        assertNull(AuthFormValidator.validateEmail("  user@example.com  "))
    }

    @Test
    fun validateLoginPassword_doesNotEnforceRegistrationMinLength() {
        assertNotNull(AuthFormValidator.validateLoginPassword(""))
        assertNull(AuthFormValidator.validateLoginPassword("123"))
    }

    @Test
    fun validateRegistrationPassword_enforcesUnicodeMinAndUtf8ByteMax() {
        // 4 emoji = 8 UTF-16 code units, namun hanya 4 karakter Unicode -> ditolak
        assertNotNull(AuthFormValidator.validateRegistrationPassword("😀😀😀😀"))
        // 71 ASCII + 1 'é' (2 byte) = 73 byte UTF-8 -> ditolak
        assertNotNull(AuthFormValidator.validateRegistrationPassword("${"a".repeat(71)}é"))
        // 70 ASCII + 1 'é' (2 byte) = 72 byte UTF-8 -> valid
        assertNull(AuthFormValidator.validateRegistrationPassword("${"a".repeat(70)}é"))
    }
}
