package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.TreinoToonDatabase
import com.example.data.repository.ActiveExerciseEntry
import com.example.data.repository.ActiveSetInput
import com.example.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("TreinoToon", appName)
    }

    @Test
    fun `offline seed, workout logging, and json backup work end-to-end`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, TreinoToonDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = WorkoutRepository(db.workoutDao())
            repo.ensureSeeded()

            // Calling ensureAdvancedLowerBodyWorkouts again on an already-seeded DB must remain idempotent
            repo.ensureSeeded()

            val routines = repo.routinesFlow.first()
            assertEquals(6, routines.size)
            assertTrue(routines.any { it.routine.name.contains("Glúteos Avançado") })
            assertTrue(routines.any { it.routine.name.contains("Pernas Avançado") })

            val exercises = repo.exercisesFlow.first()
            assertEquals(17, exercises.size)

            val initialLogs = repo.workoutLogsFlow.first()
            assertTrue(initialLogs.size >= 18)

            // Log a new workout session
            val firstRoutine = routines.first()
            val firstItem = firstRoutine.items.first()
            repo.completeWorkoutSession(
                routineId = firstRoutine.routine.id,
                routineName = firstRoutine.routine.name,
                durationSeconds = 1800,
                entries = listOf(
                    ActiveExerciseEntry(
                        routineItemId = firstItem.item.id,
                        exercise = firstItem.exercise,
                        sets = listOf(
                            ActiveSetInput(1, 70f, 10, completed = true),
                            ActiveSetInput(2, 72.5f, 8, completed = true),
                        ),
                        restSeconds = 75,
                    )
                ),
                notes = "Novo recorde!",
            )

            val updatedLogs = repo.workoutLogsFlow.first()
            assertEquals(initialLogs.size + 1, updatedLogs.size)

            val jsonBackup = repo.exportBackupJson()
            assertTrue(jsonBackup.contains("TreinoToon"))
            assertTrue(jsonBackup.contains("Novo recorde!"))
        } finally {
            db.close()
        }
    }

    @Test
    fun `every exercise animation type has 4-phase demo and series protocol`() {
        com.example.data.model.CartoonAnimationType.entries.forEach { type ->
            val spec = com.example.ui.animations.getExerciseDemoSpec(
                type = type,
                targetWeightKg = 60f,
                targetSets = 4,
                targetReps = 12,
            )
            val videoSpec = com.example.ui.animations.getRealExerciseVideoSpec(type)
            assertTrue(videoSpec.spriteSheetRes != 0)
            assertTrue(videoSpec.frameSequence.size >= 4)
            assertEquals(4, spec.phases.size)
            assertTrue(spec.tempoLabel.isNotBlank())
            assertTrue(spec.breathingCue.isNotBlank())
            assertTrue(spec.warmupAdvice.isNotBlank())
        }
    }

    @Test
    fun `main activity launches and opens videos preview tab and modal`() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("hero_start_workout_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // Navigate to Videos tab
        composeRule.onNodeWithTag("tab_cartoons").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Vídeos com Thais Fit").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // Filter by Glúteos and open Elevação Pélvica com Barra preview sheet
        composeRule.onNodeWithText("Glúteos", useUnmergedTree = true).performClick()
        composeRule.waitForIdle()

        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("cartoon_exercise_card_1").performClick()
        repeat(60) {
            org.robolectric.shadows.ShadowLooper.shadowMainLooper().idle()
            composeRule.mainClock.advanceTimeBy(50L)
            if (composeRule.onAllNodesWithTag("cartoon_play_pause_button", useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty()
            ) {
                return@repeat
            }
        }
        val playNodes = composeRule.onAllNodesWithTag("cartoon_play_pause_button", useUnmergedTree = true).fetchSemanticsNodes()
        val tipNodes = composeRule.onAllNodesWithText("Dica de Execução", useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue(
            "Expected preview modal to open (playNodes=${playNodes.size}, tipNodes=${tipNodes.size})",
            playNodes.isNotEmpty() && tipNodes.isNotEmpty(),
        )
        composeRule.onNodeWithTag("series_demo_guide_card", useUnmergedTree = true).assertExists()

        // Pause video player and close sheet cleanly via close button
        composeRule.onNodeWithTag("cartoon_play_pause_button").performClick()
        composeRule.onNodeWithTag("close_video_preview_button").performClick()
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()

        // Navigate to Progress and Settings tabs
        composeRule.onNodeWithTag("tab_progress").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_workouts").performClick()
        composeRule.waitForIdle()

        // Open workout session and open in-workout video preview
        composeRule.onNodeWithTag("hero_start_workout_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("finish_workout_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        composeRule.mainClock.autoAdvance = false
        composeRule.onAllNodesWithTag("open_cartoon_demo_1").onFirst().performClick()
        repeat(60) {
            org.robolectric.shadows.ShadowLooper.shadowMainLooper().idle()
            composeRule.mainClock.advanceTimeBy(50L)
            if (composeRule.onAllNodesWithTag("cartoon_play_pause_button", useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty()
            ) {
                return@repeat
            }
        }
        assertTrue(composeRule.onAllNodesWithTag("cartoon_play_pause_button", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithTag("cartoon_play_pause_button").performClick()
        composeRule.onNodeWithTag("close_video_preview_button").performClick()
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
    }
}

