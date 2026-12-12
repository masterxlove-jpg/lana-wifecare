package com.lana.wifecare.data.repository

import com.lana.wifecare.data.CycleData
import com.lana.wifecare.data.CyclePhaseInfo
import com.lana.wifecare.data.DataManager
import kotlinx.coroutines.flow.Flow

class CycleRepository(private val dataManager: DataManager) {
    fun getCycleData(): CycleData = dataManager.getCycleData()
    fun saveCycleData(cycleData: CycleData) = dataManager.saveCycleData(cycleData)
    fun calculateCycleInfo(cycleData: CycleData): Pair<Int, CyclePhaseInfo> = dataManager.calculateCycleInfo(cycleData)
    fun predictNextPeriodDate(cycleData: CycleData): String = dataManager.predictNextPeriodDate(cycleData)
    fun predictOvulationDate(cycleData: CycleData): String = dataManager.predictOvulationDate(cycleData)
    fun observeCycleData(): Flow<CycleData> = dataManager.observeCycleData()
}
