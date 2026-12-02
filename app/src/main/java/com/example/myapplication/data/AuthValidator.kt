package com.example.myapplication.data

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object AuthValidator {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private const val PBKDF2_ITERATIONS = 120000
    private const val SALT_BYTE_SIZE = 16
    private const val HASH_BYTE_SIZE = 32

    fun validateEmail(email: String): Boolean {
        return email.isNotBlank() && EMAIL_REGEX.matches(email.trim())
    }

    fun validatePassword(password: String): Boolean {
        if (password.length < 8) return false
        val hasDigit = password.any { it.isDigit() }
        val hasLetter = password.any { it.isLetter() }
        return hasDigit && hasLetter
    }

    fun hashPassword(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, HASH_BYTE_SIZE * 8)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }

    fun generateSalt(): ByteArray {
        val salt = ByteArray(SALT_BYTE_SIZE)
        SecureRandom().nextBytes(salt)
        return salt
    }

    fun verifyPassword(inputPassword: String, salt: ByteArray, expectedHash: ByteArray): Boolean {
        val computedHash = hashPassword(inputPassword, salt)
        return MessageDigest.isEqual(expectedHash, computedHash)
    }
}
