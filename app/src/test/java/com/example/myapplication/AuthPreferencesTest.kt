package com.example.myapplication

import com.example.myapplication.data.AuthValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthPreferencesTest {

    @Test
    fun validateEmail_validEmails_returnsTrue() {
        assertTrue(AuthValidator.validateEmail("jan.kowalski@gmail.com"))
        assertTrue(AuthValidator.validateEmail("user.test@domain.co.uk"))
        assertTrue(AuthValidator.validateEmail("admin@fittracker.pl"))
    }

    @Test
    fun validateEmail_invalidEmails_returnsFalse() {
        assertFalse(AuthValidator.validateEmail("invalid-email"))
        assertFalse(AuthValidator.validateEmail("user@"))
        assertFalse(AuthValidator.validateEmail("@domain.com"))
        assertFalse(AuthValidator.validateEmail(""))
    }

    @Test
    fun validatePassword_validPasswords_returnsTrue() {
        assertTrue(AuthValidator.validatePassword("password123"))
        assertTrue(AuthValidator.validatePassword("pass1234"))
        assertTrue(AuthValidator.validatePassword("A1b2c3d4"))
    }

    @Test
    fun validatePassword_invalidPasswords_returnsFalse() {
        assertFalse(AuthValidator.validatePassword("password"))  // missing digit
        assertFalse(AuthValidator.validatePassword("12345678"))  // missing letter
        assertFalse(AuthValidator.validatePassword("short1"))    // under 8 chars
        assertFalse(AuthValidator.validatePassword(""))          // empty
    }

    @Test
    fun hashPassword_sameInput_verifiesSuccessfully() {
        val password = "StrongPassword123"
        val salt = AuthValidator.generateSalt()
        val hash = AuthValidator.hashPassword(password, salt)

        assertTrue(AuthValidator.verifyPassword(password, salt, hash))
        assertFalse(AuthValidator.verifyPassword("WrongPassword123", salt, hash))
    }
}
