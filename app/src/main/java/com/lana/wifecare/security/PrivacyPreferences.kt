package com.lana.wifecare.security

import android.content.Context
import android.content.SharedPreferences
import com.lana.wifecare.data.PrefsProvider

object PrivacyPreferences {
    const val APP_LOCK_ENABLED = "privacy_app_lock_enabled"
    const val APP_LOCK_TIMEOUT_SECONDS = "privacy_app_lock_timeout_seconds"
    const val FLAG_SECURE_ENABLED = "privacy_flag_secure_enabled"

    fun preferences(context: Context): SharedPreferences = PrefsProvider.getPreferences(context)

    fun isAppLockEnabled(context: Context): Boolean =
        preferences(context).getBoolean(APP_LOCK_ENABLED, false)

    fun isFlagSecureEnabled(context: Context): Boolean =
        preferences(context).getBoolean(FLAG_SECURE_ENABLED, false)

    fun lockTimeoutSeconds(context: Context): Int =
        preferences(context).getInt(APP_LOCK_TIMEOUT_SECONDS, 30).coerceAtLeast(0)
}

object AppLockManager {
    fun shouldLock(enabled: Boolean, backgroundAtMillis: Long, resumedAtMillis: Long, timeoutSeconds: Int): Boolean {
        if (!enabled) return false
        if (backgroundAtMillis <= 0L) return true
        val timeoutMillis = timeoutSeconds.coerceAtLeast(0).toLong() * 1000L
        return resumedAtMillis - backgroundAtMillis >= timeoutMillis
    }
}
