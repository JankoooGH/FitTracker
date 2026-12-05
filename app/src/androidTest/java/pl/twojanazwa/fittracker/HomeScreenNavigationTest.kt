package pl.twojanazwa.fittracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pl.twojanazwa.fittracker.ui.home.HomeScreen

@RunWith(AndroidJUnit4::class)
class HomeScreenNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUp() {
        TestSession.resetAndLogin()
    }

    @Test
    fun homeScreen_bottomNavTabs_navigateCorrectly() {
        composeTestRule.setContent {
            HomeScreen(onLogout = {})
        }

        // Verify default tab is Dziennik
        composeTestRule.onNodeWithTag("nav_tab_dziennik").assertIsSelected()

        // Click Plany tab
        composeTestRule.onNodeWithTag("nav_tab_plany").performClick()
        composeTestRule.onNodeWithTag("nav_tab_plany").assertIsSelected()

        // Click Aktywność tab
        composeTestRule.onNodeWithTag("nav_tab_aktywnosc").performClick()
        composeTestRule.onNodeWithTag("nav_tab_aktywnosc").assertIsSelected()

        // Click Statystyki tab
        composeTestRule.onNodeWithTag("nav_tab_statystyki").performClick()
        composeTestRule.onNodeWithTag("nav_tab_statystyki").assertIsSelected()

        // Click Dziennik tab back
        composeTestRule.onNodeWithTag("nav_tab_dziennik").performClick()
        composeTestRule.onNodeWithTag("nav_tab_dziennik").assertIsSelected()
    }

    @Test
    fun profileMenu_logout_callsOnLogout() {
        var loggedOut = false
        composeTestRule.setContent {
            HomeScreen(onLogout = { loggedOut = true })
        }

        composeTestRule.onNodeWithTag("btn_profile").performClick()
        composeTestRule.onNodeWithTag("btn_logout").performClick()

        assertTrue(loggedOut)
    }
}
