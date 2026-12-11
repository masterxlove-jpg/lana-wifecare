package com.lana.wifecare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lana.wifecare.data.BackupManager
import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.PrefsProvider
import com.lana.wifecare.notification.ReminderScheduler
import com.lana.wifecare.security.PrivacyPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ThemeMode(val label: String) {
    SYSTEM("Theo hệ thống"),
    LIGHT("Giao diện Sáng"),
    DARK("Giao diện Tối")
}

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PrefsProvider.getPreferences(application)

    private val _notificationsEnabled = MutableStateFlow(ReminderScheduler.isEnabled(application))
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _themeMode = MutableStateFlow(loadThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _appLockEnabled = MutableStateFlow(PrivacyPreferences.isAppLockEnabled(application))
    val appLockEnabled: StateFlow<Boolean> = _appLockEnabled.asStateFlow()

    private val _lockTimeoutSeconds = MutableStateFlow(PrivacyPreferences.lockTimeoutSeconds(application))
    val lockTimeoutSeconds: StateFlow<Int> = _lockTimeoutSeconds.asStateFlow()

    private val _flagSecureEnabled = MutableStateFlow(PrivacyPreferences.isFlagSecureEnabled(application))
    val flagSecureEnabled: StateFlow<Boolean> = _flagSecureEnabled.asStateFlow()

    private fun loadThemeMode(): ThemeMode {
        val raw = prefs.getString("pref_theme_mode", ThemeMode.SYSTEM.name)
        return ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _notificationsEnabled.value = enabled
        viewModelScope.launch(Dispatchers.IO) {
            val dm = DataManager(getApplication())
            ReminderScheduler.setEnabled(getApplication(), enabled, dm.getAnniversaries())
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString("pref_theme_mode", mode.name).apply()
    }

    fun exportBackup(onResult: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val json = BackupManager.exportJson(getApplication())
            onResult(json)
        }
    }

    fun importBackup(json: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = BackupManager.importJson(getApplication(), json)
            onResult(ok)
        }
    }

    fun clearAllData(onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            BackupManager.clearAllData(getApplication())
            onDone()
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        _appLockEnabled.value = enabled
        prefs.edit().putBoolean(PrivacyPreferences.APP_LOCK_ENABLED, enabled).apply()
    }

    fun setLockTimeoutSeconds(seconds: Int) {
        val safeSeconds = seconds.coerceAtLeast(0)
        _lockTimeoutSeconds.value = safeSeconds
        prefs.edit().putInt(PrivacyPreferences.APP_LOCK_TIMEOUT_SECONDS, safeSeconds).apply()
    }

    fun setFlagSecureEnabled(enabled: Boolean) {
        _flagSecureEnabled.value = enabled
        prefs.edit().putBoolean(PrivacyPreferences.FLAG_SECURE_ENABLED, enabled).apply()
    }
}
