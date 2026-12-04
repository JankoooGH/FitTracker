package pl.twojanazwa.fittracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import pl.twojanazwa.fittracker.ui.workout.WorkoutPlansScreen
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

    @Test
    fun workoutPlans_addPlanThenDelete_removesPlanFromUi() {
        composeTestRule.setContent {
            WorkoutPlansScreen()
        }

        // Click "+ Nowy plan"
        composeTestRule.onNodeWithTag("btn_new_plan").performClick()

        // Enter plan title
        composeTestRule.onNodeWithTag("input_plan_title").performTextInput("Plan Do Usuniecia")

        // Click save
        composeTestRule.onNodeWithTag("btn_save_plan").performClick()

        // Verify plan is listed
        composeTestRule.onNodeWithText("Plan Do Usuniecia").assertIsDisplayed()

        // Click delete icon
        composeTestRule.onNodeWithContentDescription("Usuń plan").performClick()

        // Verify plan is removed from list
        composeTestRule.onNodeWithText("Plan Do Usuniecia").assertDoesNotExist()
    }
}
