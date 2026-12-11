package com.lana.wifecare.notification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ReminderSchedulerTest {
    @Test
    fun leapDay_usesFebruary28OutsideLeapYear() {
        val original = LocalDate.of(2000, 2, 29)

        assertEquals(LocalDate.of(2025, 2, 28), ReminderScheduler.nextOccurrence(original, LocalDate.of(2025, 2, 27)))
        assertEquals(LocalDate.of(2028, 2, 29), ReminderScheduler.nextOccurrence(original, LocalDate.of(2027, 3, 1)))
    }

    @Test
    fun december31_movesToNextYearAfterPassing() {
        val original = LocalDate.of(2020, 12, 31)

        assertEquals(LocalDate.of(2026, 12, 31), ReminderScheduler.nextOccurrence(original, LocalDate.of(2026, 12, 31)))
    }

    @Test
    fun reminderBeforeThreeDays_usesTriggerDate() {
        val plan = ReminderScheduler.buildReminderPlan("2026-12-31", 3, LocalDate.of(2026, 12, 20))

        assertEquals(LocalDate.of(2026, 12, 31), plan?.targetDate)
        assertEquals(LocalDate.of(2026, 12, 28), plan?.triggerDate)
    }

    @Test
    fun pastAnniversary_movesToNextYear() {
        val next = ReminderScheduler.nextOccurrence(LocalDate.of(2024, 10, 1), LocalDate.of(2026, 10, 2))

        assertEquals(LocalDate.of(2027, 10, 1), next)
    }

    @Test
    fun invalidDate_returnsNoPlan() {
        assertNull(ReminderScheduler.buildReminderPlan("31/12/2026", 3, LocalDate.of(2026, 12, 20)))
    }
}
