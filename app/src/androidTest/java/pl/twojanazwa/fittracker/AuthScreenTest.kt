package pl.twojanazwa.fittracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pl.twojanazwa.fittracker.ui.auth.AuthScreen

@RunWith(AndroidJUnit4::class)
class AuthScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setUp() {
        TestSession.logout()
    }

    @Test
    fun authScreen_invalidEmail_showsError() {
        composeTestRule.setContent {
            AuthScreen(onAuthSuccess = {})
        }

        composeTestRule.onNodeWithTag("input_email").performTextReplacement("bademail")
        composeTestRule.onNodeWithTag("input_password").performTextReplacement("password123")
        composeTestRule.onNodeWithTag("btn_submit").performScrollTo().performClick()

        composeTestRule.onNodeWithTag("text_error_message").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Podaj prawidłowy adres e-mail!").assertIsDisplayed()
    }

    @Test
    fun authScreen_shortPassword_showsError() {
        composeTestRule.setContent {
            AuthScreen(onAuthSuccess = {})
        }

        composeTestRule.onNodeWithTag("input_email").performTextReplacement("jan.kowalski@gmail.com")
        composeTestRule.onNodeWithTag("input_password").performTextReplacement("123")
        composeTestRule.onNodeWithTag("btn_submit").performScrollTo().performClick()

        composeTestRule.onNodeWithTag("text_error_message").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Nieprawidłowy adres e-mail lub hasło!").assertIsDisplayed()
    }
}
