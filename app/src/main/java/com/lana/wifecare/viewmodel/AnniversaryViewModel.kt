package com.lana.wifecare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lana.wifecare.data.AnniversaryItem
import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.DiaryEntry
import com.lana.wifecare.data.GiftRecord
import com.lana.wifecare.data.WifeProfile
import com.lana.wifecare.data.repository.AnniversaryRepository
import com.lana.wifecare.data.repository.GiftRepository
import com.lana.wifecare.data.repository.ProfileRepository
import com.lana.wifecare.notification.ReminderScheduler
import com.lana.wifecare.widget.AnniversaryWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class AnniversaryUiState(
    val anniversaries: List<AnniversaryItem> = emptyList(),
    val gifts: List<GiftRecord> = emptyList(),
    val diaryEntries: List<DiaryEntry> = emptyList()
)

class AnniversaryViewModel(application: Application) : AndroidViewModel(application) {
    private val dataManager = DataManager(application)
    private val anniversaryRepo = AnniversaryRepository(dataManager)
    private val giftRepo = GiftRepository(dataManager)

    private val _uiState = MutableStateFlow(AnniversaryUiState())
    val uiState: StateFlow<AnniversaryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                ProfileRepository(dataManager).observeProfile(),
                anniversaryRepo.observeAnniversaries(),
                giftRepo.observeGiftRecords(),
                dataManager.observeDiaryEntries()
            ) { profile, _, gifts, diaryEntries ->
                AnniversaryUiState(
                    anniversaries = anniversaryRepo.syncWithProfile(profile),
                    gifts = gifts,
                    diaryEntries = diaryEntries
                )
            }.distinctUntilChanged().collect { state ->
                _uiState.value = state
            }
        }
    }

    fun load(profile: WifeProfile) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = AnniversaryUiState(
                anniversaries = anniversaryRepo.syncWithProfile(profile),
                gifts = giftRepo.getGiftRecords(),
                diaryEntries = dataManager.getDiaryEntries()
            )
        }
    }

    fun addAnniversary(title: String, date: String, category: String, giftIdea: String, note: String, reminderDaysBefore: Int = 7) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = anniversaryRepo.addAnniversary(title, date, category, giftIdea, note, reminderDaysBefore)
            _uiState.value = _uiState.value.copy(anniversaries = updated)
            ReminderScheduler.rescheduleAll(getApplication(), updated)
            AnniversaryWidgetProvider.updateAll(getApplication())
        }
    }

    fun deleteAnniversary(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = anniversaryRepo.deleteAnniversary(id)
            _uiState.value = _uiState.value.copy(anniversaries = updated)
            ReminderScheduler.rescheduleAll(getApplication(), updated)
            AnniversaryWidgetProvider.updateAll(getApplication())
        }
    }

    fun addGiftRecord(occasion: String, giftName: String, year: String, reaction: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = giftRepo.addGiftRecord(occasion, giftName, year, reaction)
            _uiState.value = _uiState.value.copy(gifts = updated)
        }
    }

    fun addDiaryEntry(title: String, entryDate: String, note: String, imageBase64: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = dataManager.addDiaryEntry(title, entryDate, note, imageBase64)
            _uiState.value = _uiState.value.copy(diaryEntries = updated)
        }
    }

    fun deleteDiaryEntry(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = dataManager.deleteDiaryEntry(id)
            _uiState.value = _uiState.value.copy(diaryEntries = updated)
        }
    }

    fun calculateDaysUntil(dateStr: String): Long = anniversaryRepo.calculateDaysUntilNext(dateStr)
}
