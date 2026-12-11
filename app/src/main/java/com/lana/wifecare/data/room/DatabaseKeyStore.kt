package com.lana.wifecare.data.room

import android.content.Context
import android.util.Base64
import com.lana.wifecare.data.PrefsProvider
import java.security.SecureRandom

object DatabaseKeyStore {
    private const val KEY = "lana_room_sqlcipher_key_v1"

    fun getOrCreateKey(context: Context): ByteArray {
        val prefs = PrefsProvider.getPreferences(context)
        val encoded = prefs.getString(KEY, null)
        if (encoded != null) {
            return Base64.decode(encoded, Base64.NO_WRAP)
        }
        val key = ByteArray(32)
        SecureRandom().nextBytes(key)
        prefs.edit().putString(KEY, Base64.encodeToString(key, Base64.NO_WRAP)).commit()
        return key
    }
}
