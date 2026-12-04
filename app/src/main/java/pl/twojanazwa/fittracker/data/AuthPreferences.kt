package pl.twojanazwa.fittracker.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class AuthPreferences(context: Context) {

    private val prefs: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                "fittracker_secure_auth_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            throw SecurityException("Błąd szyfrowania pamięci urządzenia: ${e.message}", e)
        }
    }

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_SAVED_EMAIL = "saved_email"
        private const val KEY_SAVED_NAME_PREFIX = "saved_name_"
        private const val KEY_CURRENT_USER_EMAIL = "current_user_email"
        private const val KEY_USER_PASSWORD_HASH = "user_password_hash_"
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
        get() {
            val email = currentUserId ?: savedEmail
            if (email.isBlank()) return ""
            return prefs.getString(KEY_SAVED_NAME_PREFIX + email.lowercase(), "") ?: ""
        }
        set(value) {
            val email = currentUserId ?: savedEmail
            if (email.isNotBlank() && value.isNotBlank()) {
                prefs.edit().putString(KEY_SAVED_NAME_PREFIX + email.lowercase(), value).apply()
            }
        }

    var currentUserId: String?
        get() = prefs.getString(KEY_CURRENT_USER_EMAIL, null)
        private set(value) {
            if (value != null) {
                prefs.edit().putString(KEY_CURRENT_USER_EMAIL, value).apply()
            } else {
                prefs.edit().remove(KEY_CURRENT_USER_EMAIL).apply()
            }
        }

    fun registerUser(email: String, pass: String, name: String): Boolean {
        if (!validateEmail(email) || !validatePassword(pass)) return false

        val salt = AuthValidator.generateSalt()
        val hash = AuthValidator.hashPassword(pass, salt)

        val saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashBase64 = Base64.encodeToString(hash, Base64.NO_WRAP)
        val storedValue = "$saltBase64:$hashBase64"

        prefs.edit()
            .putString(KEY_USER_PASSWORD_HASH + email.lowercase(), storedValue)
            .putString(KEY_SAVED_NAME_PREFIX + email.lowercase(), name)
            .apply()
        saveSession(email, true, name)
        return true
    }

    fun loginUser(email: String, pass: String): Boolean {
        if (!validateEmail(email) || !validatePassword(pass)) return false
        val cleanEmail = email.lowercase()
        val storedValue = prefs.getString(KEY_USER_PASSWORD_HASH + cleanEmail, null) ?: return false

        val parts = storedValue.split(":")
        if (parts.size != 2) return false

        val salt = try {
            Base64.decode(parts[0], Base64.NO_WRAP)
        } catch (e: Exception) {
            return false
        }
        val expectedHash = try {
            Base64.decode(parts[1], Base64.NO_WRAP)
        } catch (e: Exception) {
            return false
        }

        if (AuthValidator.verifyPassword(pass, salt, expectedHash)) {
            saveSession(email, rememberMe, savedName)
            return true
        }
        return false
    }

    fun saveSession(email: String, remember: Boolean, name: String = "") {
        rememberMe = remember
        isLoggedIn = true
        currentUserId = email
        if (remember) {
            savedEmail = email
        }
        if (name.isNotBlank()) {
            savedName = name
        }
    }

    fun clearSession() {
        isLoggedIn = false
        currentUserId = null
    }

    fun isAutoLoginActive(): Boolean {
        return isLoggedIn && rememberMe && !currentUserId.isNullOrBlank()
    }

    fun validateEmail(email: String): Boolean {
        return AuthValidator.validateEmail(email)
    }

    fun validatePassword(password: String): Boolean {
        return AuthValidator.validatePassword(password)
    }
}
