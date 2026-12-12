package dev.example.rotation

import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryTest {
    @Test fun appendLeavesPreviousSnapshotAlone() {
        val before = listOf(Reading(1))
        assertEquals(listOf(Reading(1), Reading(2)), before.append(Reading(2)))
        assertEquals(listOf(Reading(1)), before)
    }

    @Test fun oldestReadingExpiresAtCapacity() {
        val result = (1..70).fold(emptyList<Reading>()) { rows, id -> rows.append(Reading(id)) }
        assertEquals((11..70).toList(), result.map { it.id })
    }
}
