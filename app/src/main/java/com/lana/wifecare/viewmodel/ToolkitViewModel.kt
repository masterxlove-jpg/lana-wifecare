package com.lana.wifecare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.DateIdea
import com.lana.wifecare.data.RomanticQuote
import com.lana.wifecare.data.ToolkitGenerator
import com.lana.wifecare.data.WifeProfile
import com.lana.wifecare.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class ToolkitUiState(
    val profile: WifeProfile = WifeProfile(),
    val quotes: List<RomanticQuote> = emptyList(),
    val dateIdeas: List<DateIdea> = emptyList()
)

class ToolkitViewModel(application: Application) : AndroidViewModel(application) {
    private val profileRepo = ProfileRepository(DataManager(application))

    private val _uiState = MutableStateFlow(ToolkitUiState())
    val uiState: StateFlow<ToolkitUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            profileRepo.observeProfile()
                .distinctUntilChanged()
                .collect { profile ->
                    _uiState.value = ToolkitUiState(
                        profile = profile,
                        quotes = ToolkitGenerator.getRomanticQuotes(profile),
                        dateIdeas = ToolkitGenerator.getDateIdeas(profile)
                    )
                }
        }
    }
}
