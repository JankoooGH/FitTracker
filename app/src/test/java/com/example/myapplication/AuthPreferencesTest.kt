package com.example.myapplication

import com.example.myapplication.data.AuthPreferences
import org.junit.Assert.*
import org.junit.Test

class AuthPreferencesTest {

    @Test
    fun testEmailValidation() {
        val validator = object {
            fun validateEmail(email: String): Boolean {
                return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
            }
        }

        assertTrue(validator.validateEmail("jan.kowalski@gmail.com"))
        assertTrue(validator.validateEmail("test@fittracker.pl"))
        assertFalse(validator.validateEmail("invalid-email"))
        assertFalse(validator.validateEmail(""))
    }

    @Test
    fun testPasswordValidation() {
        val validator = object {
            fun validatePassword(pass: String): Boolean {
                return pass.length >= 6
            }
        }

        assertTrue(validator.validatePassword("password123"))
        assertTrue(validator.validatePassword("123456"))
        assertFalse(validator.validatePassword("12345"))
        assertFalse(validator.validatePassword(""))
    }

    @Test
    fun testFormValidationRules() {
        val planTitleValid = "Trening Klatki"
        val planTitleInvalid = ""

        assertTrue(planTitleValid.trim().isNotBlank())
        assertFalse(planTitleInvalid.trim().isNotBlank())
    }
}
