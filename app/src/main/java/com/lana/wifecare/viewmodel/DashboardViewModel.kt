package com.lana.wifecare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lana.wifecare.data.AnniversaryItem
import com.lana.wifecare.data.CycleData
import com.lana.wifecare.data.CyclePhaseInfo
import com.lana.wifecare.data.DailyCareTask
import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.ToolkitGenerator
import com.lana.wifecare.data.WifeProfile
import com.lana.wifecare.data.repository.AnniversaryRepository
import com.lana.wifecare.data.repository.CycleRepository
import com.lana.wifecare.data.repository.ProfileRepository
import com.lana.wifecare.data.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class DashboardUiState(
    val cycleData: CycleData = CycleData(),
    val dayOfCycle: Int = 0,
    val cyclePhaseInfo: CyclePhaseInfo = ToolkitGenerator.getCyclePhaseInfo(1),
    val tasks: List<DailyCareTask> = emptyList(),
    val upcomingAnniversary: AnniversaryItem? = null,
    val daysUntilUpcoming: Long = 0L,
    val daysTogether: Long = 0L
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val dataManager = DataManager(application)
    private val cycleRepo = CycleRepository(dataManager)
    private val taskRepo = TaskRepository(dataManager)
    private val anniversaryRepo = AnniversaryRepository(dataManager)
    private val profileRepo = ProfileRepository(dataManager)

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                profileRepo.observeProfile(),
                cycleRepo.observeCycleData(),
                taskRepo.observeTasks(),
                anniversaryRepo.observeAnniversaries()
            ) { profile, cycleData, tasks, _ ->
                val anniversaries = anniversaryRepo.syncWithProfile(profile)
                val (dayOfCycle, phaseInfo) = cycleRepo.calculateCycleInfo(cycleData)
                val upcoming = anniversaries
                    .filter { it.date.isNotBlank() }
                    .minByOrNull { anniversaryRepo.calculateDaysUntilNext(it.date) }
                val daysUntil = upcoming?.let { anniversaryRepo.calculateDaysUntilNext(it.date) } ?: 0L
                DashboardUiState(
                    cycleData = cycleData,
                    dayOfCycle = dayOfCycle,
                    cyclePhaseInfo = phaseInfo,
                    tasks = tasks,
                    upcomingAnniversary = upcoming,
                    daysUntilUpcoming = daysUntil,
                    daysTogether = profileRepo.calculateDaysTogether(profile.datingStartDate)
                )
            }.distinctUntilChanged().collect { state ->
                _uiState.value = state
            }
        }
    }

    fun toggleTask(taskId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = taskRepo.toggleTask(taskId)
            _uiState.value = _uiState.value.copy(tasks = updated)
        }
    }

    fun addTask(title: String, category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = taskRepo.addTask(title, category)
            _uiState.value = _uiState.value.copy(tasks = updated)
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = taskRepo.deleteTask(taskId)
            _uiState.value = _uiState.value.copy(tasks = updated)
        }
    }
}
