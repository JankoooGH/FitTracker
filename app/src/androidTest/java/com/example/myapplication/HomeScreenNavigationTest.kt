package com.example.myapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.ui.home.HomeScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_bottomNavTabs_navigateCorrectly() {
        composeTestRule.setContent {
            HomeScreen(onLogout = {})
        }

        // Verify default is Dziennik
        composeTestRule.onNodeWithText("Dziennik").assertIsDisplayed()

        // Click Plany tab
        composeTestRule.onNodeWithTag("nav_tab_plany").performClick()
        composeTestRule.onNodeWithText("Plany treningowe").assertIsDisplayed()

        // Click Aktywność tab
        composeTestRule.onNodeWithTag("nav_tab_aktywnosc").performClick()
        composeTestRule.onNodeWithText("Aktywność").assertIsDisplayed()

        // Click Statystyki tab
        composeTestRule.onNodeWithTag("nav_tab_statystyki").performClick()
        composeTestRule.onNodeWithText("Statystyki").assertIsDisplayed()

        // Click Dziennik tab back
        composeTestRule.onNodeWithTag("nav_tab_dziennik").performClick()
        composeTestRule.onNodeWithText("Dziennik").assertIsDisplayed()
    }
}
