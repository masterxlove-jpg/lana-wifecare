package com.lana.wifecare.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class CycleCalculationTest {
    private fun createDataManager(): DataManager {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return DataManager(context)
    }

    @Test
    fun calculateCycleInfo_returnsPlaceholderWhenIncomplete() {
        val dm = createDataManager()
        val (day, info) = dm.calculateCycleInfo(CycleData())
        assertEquals(0, day)
        assertEquals("Chưa có dữ liệu chu kỳ", info.title)
    }

    @Test
    fun calculateCycleInfo_handlesInvalidDateWithoutCrashing() {
        val dm = createDataManager()
        val (day, info) = dm.calculateCycleInfo(
            CycleData(lastPeriodDate = "invalid-date", cycleLengthDays = 28, periodDurationDays = 5)
        )
        assertEquals(0, day)
        assertEquals("Ngày chu kỳ không hợp lệ", info.title)
    }

    @Test
    fun calculateCycleInfo_computesCorrectPhaseForMenstrualDay() {
        val dm = createDataManager()
        val twoDaysAgo = LocalDate.now().minusDays(2).toString()
        val (day, info) = dm.calculateCycleInfo(
            CycleData(lastPeriodDate = twoDaysAgo, cycleLengthDays = 28, periodDurationDays = 5)
        )
        assertEquals(2, day)
        assertEquals(CyclePhaseType.MENSTRUAL, info.type)
    }

    @Test
    fun calculateCycleInfo_zeroLengthCycleProgress() {
        val dm = createDataManager()
        val today = LocalDate.now().toString()
        val (day, info) = dm.calculateCycleInfo(
            CycleData(lastPeriodDate = today, cycleLengthDays = 0, periodDurationDays = 5)
        )
        assertEquals(0, day)
        assertEquals("Chưa có dữ liệu chu kỳ", info.title)
    }

    @Test
    fun calculateCycleInfo_clampedCycleProgress() {
        val dm = createDataManager()
        val lastPeriodDate = LocalDate.now().minusDays(10).toString()
        val (day, info) = dm.calculateCycleInfo(
            CycleData(lastPeriodDate = lastPeriodDate, cycleLengthDays = 28, periodDurationDays = 5)
        )
        assertEquals(10, day)
        assertEquals(CyclePhaseType.FOLLICULAR, info.type)
    }

    @Test
    fun calculateCycleInfo_validCycleProgress() {
        val dm = createDataManager()
        val lastPeriodDate = LocalDate.now().minusDays(15).toString()
        val (day, info) = dm.calculateCycleInfo(
            CycleData(lastPeriodDate = lastPeriodDate, cycleLengthDays = 28, periodDurationDays = 5)
        )
        assertEquals(15, day)
        assertEquals(CyclePhaseType.OVULATION, info.type)
    }

    @Test
    fun cycleProgress_isZeroForIncompleteCycleData() {
        val progress = CycleData().progressFor(0)
        assertEquals(0f, progress, 0f)
        assertTrue(progress.isFinite())
    }

    @Test
    fun cycleProgress_isClampedToValidRange() {
        val cycle = CycleData(
            lastPeriodDate = "2026-12-01",
            cycleLengthDays = 28,
            periodDurationDays = 5
        )

        assertEquals(0f, cycle.progressFor(-5), 0f)
        assertEquals(0.5f, cycle.progressFor(14), 0f)
        assertEquals(1f, cycle.progressFor(100), 0f)
        assertTrue(cycle.progressFor(14).isFinite())
    }
}
