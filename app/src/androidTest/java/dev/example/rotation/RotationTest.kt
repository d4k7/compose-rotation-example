package dev.example.rotation

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RotationTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun ids() = ui.onAllNodes(hasText("#", substring = true))
        .fetchSemanticsNodes().map {
            it.config[SemanticsProperties.Text].single().text.substringBefore(' ').drop(1).toInt()
        }

    @Test fun pausedStreamSeparatesLostHistoryFromNewReadings() {
        ui.waitUntil(10_000) { ids().size >= 3 }
        ui.onNodeWithText("Pause").performClick()
        val before = ids()
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("No samples yet").assertExists()
        ui.onNodeWithText("Fixed").performClick()
        assertEquals(before, ids())
        ui.activityRule.scenario.recreate()
        assertEquals(before, ids())
    }

    @Test fun liveStreamContinuesExactlyOnceAcrossRecreations() {
        ui.onNodeWithText("Fixed").performClick()
        ui.waitUntil(10_000) { ids().size >= 3 }
        repeat(3) {
            val before = ids()
            ui.activityRule.scenario.recreate()
            ui.waitUntil(10_000) { ids().size > before.size }
            val after = ids()
            assertEquals(before, after.takeLast(before.size))
            assertEquals((after.first() downTo after.last()).toList(), after)
        }
    }
}
