package com.lana.wifecare.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object PrefsProvider {
    private const val LEGACY_PREFS_NAME = "wife_care_prefs"
    private const val ENCRYPTED_PREFS_NAME = "wife_care_encrypted_prefs"
    private const val MIGRATED_FLAG = "migrated_to_encrypted_v1"

    /**
     * Provides an encrypted [SharedPreferences] instance on real Android devices,
     * migrating any existing legacy preferences on first access.
     * Falls back to standard [SharedPreferences] in unit-test environments without AndroidKeyStore.
     */
    fun getPreferences(context: Context): SharedPreferences {
        val legacyPrefs = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
        val isRobolectric = try {
            Class.forName("org.robolectric.Robolectric") != null
        } catch (_: Throwable) {
            false
        }
        if (isRobolectric) return legacyPrefs
        return runCatching {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            val encrypted = EncryptedSharedPreferences.create(
                context,
                ENCRYPTED_PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
            migrateLegacyToEncrypted(legacyPrefs, encrypted)
            encrypted
        }.getOrElse {
            legacyPrefs
        }
    }

    private fun migrateLegacyToEncrypted(legacy: SharedPreferences, encrypted: SharedPreferences) {
        if (encrypted.getBoolean(MIGRATED_FLAG, false)) return
        val legacyAll = legacy.all
        if (legacyAll.isNotEmpty()) {
            val editor = encrypted.edit()
            legacyAll.forEach { (key, value) ->
                when (value) {
                    is String -> editor.putString(key, value)
                    is Int -> editor.putInt(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                }
            }
            editor.putBoolean(MIGRATED_FLAG, true)
            editor.apply()
            legacy.edit().clear().apply()
        } else {
            encrypted.edit().putBoolean(MIGRATED_FLAG, true).apply()
        }
    }
}
