package pl.twojanazwa.fittracker

import androidx.test.core.app.ApplicationProvider
import pl.twojanazwa.fittracker.data.AuthPreferences

object TestSession {
    const val EMAIL = "test.user@example.com"
    const val PASSWORD = "Test1234"

    /** Czysta baza + zalogowany użytkownik testowy. Wywoływać w @Before. */
    fun resetAndLogin() {
        val app = ApplicationProvider.getApplicationContext<FitTrackerApp>()
        app.clearUserSessionRepository()
        app.database.clearAllTables()
        val prefs = AuthPreferences(app)
        prefs.clearSession()
        prefs.registerUser(EMAIL, PASSWORD, "Test") // zwraca false, jeśli konto już istnieje, to OK
        prefs.saveSession(EMAIL, true, "Test")
    }

    /** Brak zalogowanego użytkownika. Dla testów ekranu logowania. */
    fun logout() {
        val app = ApplicationProvider.getApplicationContext<FitTrackerApp>()
        app.clearUserSessionRepository()
        AuthPreferences(app).clearSession()
    }
}
