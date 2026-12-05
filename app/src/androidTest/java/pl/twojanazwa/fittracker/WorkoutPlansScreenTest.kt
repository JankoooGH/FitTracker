package pl.twojanazwa.fittracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import pl.twojanazwa.fittracker.data.ExerciseCatalog
import pl.twojanazwa.fittracker.ui.workout.WorkoutPlansScreen
import pl.twojanazwa.fittracker.ui.workout.WorkoutPlansViewModel

@RunWith(AndroidJUnit4::class)
class WorkoutPlansScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var viewModel: WorkoutPlansViewModel

    @Before
    fun setUp() {
        TestSession.resetAndLogin()
        val app = ApplicationProvider.getApplicationContext<FitTrackerApp>()
        val repository = app.getRepositoryForUser(TestSession.EMAIL)
        composeTestRule.runOnUiThread {
            viewModel = WorkoutPlansViewModel(app, repository)
        }
    }

    @After
    fun tearDown() {
        TestSession.logout()
    }

    private fun addAnyExerciseToEditedPlan() {
        composeTestRule.runOnUiThread {
            viewModel.addExerciseToEditingPlan(ExerciseCatalog.getExercisesForBodyPart("klatka").first())
        }
    }

    @Test
    fun workoutPlans_saveWithoutTitle_showsErrorOrStaysInEdit() {
        composeTestRule.setContent {
            WorkoutPlansScreen(viewModel = viewModel)
        }

        // Click "+ Nowy plan"
        composeTestRule.onNodeWithTag("btn_new_plan").performClick()

        // Add exercise to edited plan
        addAnyExerciseToEditedPlan()

        // Try to save without entering title
        composeTestRule.onNodeWithTag("btn_save_plan").performClick()

        // Verify we stay on edit view ("EDYCJA PLANU") and "Twoje plany (1)" is not shown
        composeTestRule.onNodeWithText("EDYCJA PLANU").assertIsDisplayed()
        composeTestRule.onNodeWithText("Twoje plany (1)").assertDoesNotExist()
    }

    @Test
    fun workoutPlans_addValidPlan_appearsOnList() {
        composeTestRule.setContent {
            WorkoutPlansScreen(viewModel = viewModel)
        }

        // Click "+ Nowy plan"
        composeTestRule.onNodeWithTag("btn_new_plan").performClick()

        // Enter plan title
        composeTestRule.onNodeWithTag("input_plan_title").performTextInput("Hipertrofia A")

        // Add exercise to edited plan
        addAnyExerciseToEditedPlan()

        // Click save
        composeTestRule.onNodeWithTag("btn_save_plan").performClick()

        // Wait until "Twoje plany (1)" appears
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Twoje plany (1)").fetchSemanticsNodes().isNotEmpty()
        }

        // Verify plan title is displayed
        composeTestRule.onNodeWithText("Hipertrofia A").assertIsDisplayed()
    }

    @Test
    fun workoutPlans_addPlanThenDelete_removesPlanFromUi() {
        composeTestRule.setContent {
            WorkoutPlansScreen(viewModel = viewModel)
        }

        // Click "+ Nowy plan"
        composeTestRule.onNodeWithTag("btn_new_plan").performClick()

        // Enter plan title
        composeTestRule.onNodeWithTag("input_plan_title").performTextInput("Plan Do Usuniecia")

        // Add exercise to edited plan
        addAnyExerciseToEditedPlan()

        // Click save
        composeTestRule.onNodeWithTag("btn_save_plan").performClick()

        // Wait until "Twoje plany (1)" appears
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Twoje plany (1)").fetchSemanticsNodes().isNotEmpty()
        }

        // Click delete
        composeTestRule.onNodeWithContentDescription("Usuń").performClick()

        // Wait until "Twoje plany (1)" disappears
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Twoje plany (1)").fetchSemanticsNodes().isEmpty()
        }

        // Verify plan is removed from UI
        composeTestRule.onNodeWithText("Plan Do Usuniecia").assertDoesNotExist()
    }
}
