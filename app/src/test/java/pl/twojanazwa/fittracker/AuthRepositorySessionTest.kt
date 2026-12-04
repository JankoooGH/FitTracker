package pl.twojanazwa.fittracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test

class AuthRepositorySessionTest {

    private lateinit var app: FitTrackerApp
    private lateinit var planDao: FakeWorkoutPlanDao
    private lateinit var historyDao: FakeCompletedWorkoutDao

    @Before
    fun setUp() {
        app = FitTrackerApp()
        planDao = FakeWorkoutPlanDao()
        historyDao = FakeCompletedWorkoutDao()
    }

    @Test
    fun getRepositoryForUser_logoutAndSwitchUser_returnsRepositoryWithDifferentUserId() {
        val repoUser1 = app.getRepositoryForUser("user1@fittracker.pl", planDao, historyDao)
        val repoUser1Again = app.getRepositoryForUser("user1@fittracker.pl", planDao, historyDao)

        assertEquals(repoUser1, repoUser1Again)

        app.clearUserSessionRepository()

        val repoUser2 = app.getRepositoryForUser("user2@fittracker.pl", planDao, historyDao)
        assertNotEquals(repoUser1, repoUser2)
    }
}
