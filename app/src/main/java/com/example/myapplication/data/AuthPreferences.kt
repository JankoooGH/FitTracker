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
    }

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply()

    var rememberMe: Boolean
        get() = prefs.getBoolean(KEY_REMEMBER_ME, true)
        set(value) = prefs.edit().putBoolean(KEY_REMEMBER_ME, value).apply()

    var savedEmail: String
        get() = prefs.getString(KEY_SAVED_EMAIL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_SAVED_EMAIL, value).apply()

    var savedName: String
        get() = prefs.getString(KEY_SAVED_NAME, "Jan Kowalski") ?: "Jan Kowalski"
        set(value) = prefs.edit().putString(KEY_SAVED_NAME, value).apply()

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
        // Keep savedEmail if rememberMe is enabled so user doesn't re-type email
    }

    fun isAutoLoginActive(): Boolean {
        return isLoggedIn && rememberMe
    }
}
