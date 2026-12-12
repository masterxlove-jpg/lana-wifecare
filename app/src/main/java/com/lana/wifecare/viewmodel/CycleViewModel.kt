package com.lana.wifecare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lana.wifecare.data.CycleData
import com.lana.wifecare.data.CyclePhaseInfo
import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.ToolkitGenerator
import com.lana.wifecare.data.repository.CycleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class CycleUiState(
    val cycleData: CycleData = CycleData(),
    val dayOfCycle: Int = 0,
    val currentPhase: CyclePhaseInfo = ToolkitGenerator.getCyclePhaseInfo(1),
    val nextPeriodDate: String = "",
    val ovulationDate: String = ""
)

class CycleViewModel(application: Application) : AndroidViewModel(application) {
    private val cycleRepo = CycleRepository(DataManager(application))

    private val _uiState = MutableStateFlow(CycleUiState())
    val uiState: StateFlow<CycleUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            cycleRepo.observeCycleData()
                .distinctUntilChanged()
                .collect { data -> emitState(data) }
        }
    }

    fun saveCycleData(updated: CycleData) {
        viewModelScope.launch(Dispatchers.IO) {
            cycleRepo.saveCycleData(updated)
            emitState(updated)
        }
    }

    private fun emitState(data: CycleData) {
        val (dayOfCycle, phaseInfo) = cycleRepo.calculateCycleInfo(data)
        _uiState.value = CycleUiState(
            cycleData = data,
            dayOfCycle = dayOfCycle,
            currentPhase = phaseInfo,
            nextPeriodDate = cycleRepo.predictNextPeriodDate(data),
            ovulationDate = cycleRepo.predictOvulationDate(data)
        )
    }
}
