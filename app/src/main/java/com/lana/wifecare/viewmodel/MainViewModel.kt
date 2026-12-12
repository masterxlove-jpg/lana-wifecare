package com.lana.wifecare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.PrefsProvider
import com.lana.wifecare.data.WifeProfile
import com.lana.wifecare.data.repository.AnniversaryRepository
import com.lana.wifecare.data.repository.ProfileRepository
import com.lana.wifecare.notification.ReminderScheduler
import com.lana.wifecare.widget.AnniversaryWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PrefsProvider.getPreferences(application)
    private val dataManager = DataManager(application)
    private val profileRepo = ProfileRepository(dataManager)
    private val anniversaryRepo = AnniversaryRepository(dataManager)

    private val _profile = MutableStateFlow(WifeProfile())
    val profile: StateFlow<WifeProfile> = _profile.asStateFlow()

    private val _themeMode = MutableStateFlow(loadThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _isOnboardingDone = MutableStateFlow(prefs.getBoolean(KEY_ONBOARDING_DONE, false))
    val isOnboardingDone: StateFlow<Boolean> = _isOnboardingDone.asStateFlow()

    init {
        reloadAll()
    }

    fun reloadAll() {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = profileRepo.getProfile()
            val anniversaries = anniversaryRepo.syncWithProfile(loaded)
            _profile.value = loaded
            if (loaded.hasAnyUserData() && !_isOnboardingDone.value) {
                prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
                _isOnboardingDone.value = true
            }
            ReminderScheduler.rescheduleAll(getApplication(), anniversaries)
            AnniversaryWidgetProvider.updateAll(getApplication())
        }
    }

    fun updateProfile(updated: WifeProfile) {
        _profile.value = updated
        viewModelScope.launch(Dispatchers.IO) {
            profileRepo.saveProfile(updated)
            val anniversaries = anniversaryRepo.syncWithProfile(updated)
            ReminderScheduler.rescheduleAll(getApplication(), anniversaries)
            AnniversaryWidgetProvider.updateAll(getApplication())
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    fun completeOnboarding() {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
        _isOnboardingDone.value = true
    }

    private fun loadThemeMode(): ThemeMode {
        val raw = prefs.getString("pref_theme_mode", ThemeMode.SYSTEM.name)
        return ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
    }

    companion object {
        private const val KEY_ONBOARDING_DONE = "pref_onboarding_done"
    }
}
