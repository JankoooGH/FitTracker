package com.example.myapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.ui.workout.WorkoutPlansScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkoutPlansScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun workoutPlans_saveWithoutTitle_showsErrorOrStaysInEdit() {
        composeTestRule.setContent {
            WorkoutPlansScreen()
        }

        // Click "+ Nowy plan"
        composeTestRule.onNodeWithTag("btn_new_plan").performClick()

        // Try to save without title
        composeTestRule.onNodeWithTag("btn_save_plan").performClick()

        // Verify we stay on edit view ("EDYCJA PLANU")
        composeTestRule.onNodeWithText("EDYCJA PLANU").assertIsDisplayed()
    }

    @Test
    fun workoutPlans_addValidPlan_appearsOnList() {
        composeTestRule.setContent {
            WorkoutPlansScreen()
        }

        // Click "+ Nowy plan"
        composeTestRule.onNodeWithTag("btn_new_plan").performClick()

        // Enter plan title
        composeTestRule.onNodeWithTag("input_plan_title").performTextInput("Hipertrofia A")

        // Click save
        composeTestRule.onNodeWithTag("btn_save_plan").performClick()

        // Verify we return to list view and plan title is shown
        composeTestRule.onNodeWithText("Plany treningowe").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hipertrofia A").assertIsDisplayed()
    }
}
