package com.lana.wifecare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lana.wifecare.data.AnniversaryItem
import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.GiftRecord
import com.lana.wifecare.data.WifeProfile
import com.lana.wifecare.data.repository.AnniversaryRepository
import com.lana.wifecare.data.repository.GiftRepository
import com.lana.wifecare.data.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class AnniversaryUiState(
    val anniversaries: List<AnniversaryItem> = emptyList(),
    val gifts: List<GiftRecord> = emptyList()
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
                giftRepo.observeGiftRecords()
            ) { profile, _, gifts ->
                AnniversaryUiState(
                    anniversaries = anniversaryRepo.syncWithProfile(profile),
                    gifts = gifts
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
                gifts = giftRepo.getGiftRecords()
            )
        }
    }

    fun addAnniversary(title: String, date: String, category: String, giftIdea: String, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = anniversaryRepo.addAnniversary(title, date, category, giftIdea, note)
            _uiState.value = _uiState.value.copy(anniversaries = updated)
        }
    }

    fun deleteAnniversary(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = anniversaryRepo.deleteAnniversary(id)
            _uiState.value = _uiState.value.copy(anniversaries = updated)
        }
    }

    fun addGiftRecord(occasion: String, giftName: String, year: String, reaction: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = giftRepo.addGiftRecord(occasion, giftName, year, reaction)
            _uiState.value = _uiState.value.copy(gifts = updated)
        }
    }

    fun calculateDaysUntil(dateStr: String): Long = anniversaryRepo.calculateDaysUntilNext(dateStr)
}
