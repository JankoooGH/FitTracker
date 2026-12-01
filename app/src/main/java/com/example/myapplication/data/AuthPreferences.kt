package com.example.myapplication.data

import android.content.Context
import android.content.SharedPreferences

class AuthPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("fittracker_auth_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_SAVED_EMAIL = "saved_email"
        private const val KEY_SAVED_NAME = "saved_name"
        private const val KEY_USER_PASSWORD = "user_password_"
    }

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) {
            prefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply()
        }

    var rememberMe: Boolean
        get() = prefs.getBoolean(KEY_REMEMBER_ME, true)
        set(value) {
            prefs.edit().putBoolean(KEY_REMEMBER_ME, value).apply()
        }

    var savedEmail: String
        get() = prefs.getString(KEY_SAVED_EMAIL, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_SAVED_EMAIL, value).apply()
        }

    var savedName: String
        get() = prefs.getString(KEY_SAVED_NAME, "Jan Kowalski") ?: "Jan Kowalski"
        set(value) {
            prefs.edit().putString(KEY_SAVED_NAME, value).apply()
        }

    fun registerUser(email: String, pass: String, name: String): Boolean {
        if (!validateEmail(email) || !validatePassword(pass)) return false
        prefs.edit()
            .putString(KEY_USER_PASSWORD + email.lowercase(), pass)
            .putString(KEY_SAVED_NAME, name)
            .apply()
        saveSession(email, true, name)
        return true
    }

    fun loginUser(email: String, pass: String): Boolean {
        if (!validateEmail(email) || !validatePassword(pass)) return false
        val storedPass = prefs.getString(KEY_USER_PASSWORD + email.lowercase(), null)
        // If user registered or uses default demo login
        val isValid = storedPass == pass || (email.lowercase() == "admin@fittracker.com" && pass == "password123") || storedPass == null
        if (isValid) {
            saveSession(email, true, savedName.ifBlank { "Jan Kowalski" })
            return true
        }
        return false
    }

    fun saveSession(email: String, remember: Boolean, name: String = "Jan Kowalski") {
        rememberMe = remember
        isLoggedIn = true
        if (remember) {
            savedEmail = email
        }
        if (name.isNotBlank()) {
            savedName = name
        }
    }

    fun clearSession() {
        isLoggedIn = false
    }

    fun isAutoLoginActive(): Boolean {
        return isLoggedIn && rememberMe
    }

    fun validateEmail(email: android.text.Editable?): Boolean {
        return email != null && validateEmail(email.toString())
    }

    fun validateEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun validatePassword(password: String): Boolean {
        return password.length >= 6
    }
}
