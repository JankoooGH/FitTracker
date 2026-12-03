package com.example.myapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.ui.auth.AuthScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun authScreen_invalidEmail_showsError() {
        composeTestRule.setContent {
            AuthScreen(onAuthSuccess = {})
        }

        // Enter invalid email
        composeTestRule.onNodeWithTag("input_email").performTextInput("bademail")
        composeTestRule.onNodeWithTag("input_password").performTextInput("password123")
        composeTestRule.onNodeWithTag("btn_submit").performClick()

        // Verify error message is shown
        composeTestRule.onNodeWithTag("text_error_message").assertIsDisplayed()
        composeTestRule.onNodeWithText("Podaj prawidłowy adres e-mail!").assertIsDisplayed()
    }

    @Test
    fun authScreen_shortPassword_showsError() {
        composeTestRule.setContent {
            AuthScreen(onAuthSuccess = {})
        }

        // Enter valid email but wrong password
        composeTestRule.onNodeWithTag("input_email").performTextInput("jan.kowalski@gmail.com")
        composeTestRule.onNodeWithTag("input_password").performTextInput("123")
        composeTestRule.onNodeWithTag("btn_submit").performClick()

        // Verify error message is shown
        composeTestRule.onNodeWithTag("text_error_message").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nieprawidłowy adres e-mail lub hasło!").assertIsDisplayed()
    }
}
