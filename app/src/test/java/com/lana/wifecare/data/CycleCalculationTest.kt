package com.lana.wifecare.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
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
}
