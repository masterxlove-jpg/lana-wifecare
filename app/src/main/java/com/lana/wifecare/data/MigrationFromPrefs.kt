package com.lana.wifecare.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.lana.wifecare.data.room.*
import com.lana.wifecare.data.room.LanaDatabase

class MigrationFromPrefs(private val context: Context, private val db: LanaDatabase) {
    companion object {
        const val MIGRATION_MARKER = "room_migration_completed_v1"
        private const val PROFILE_KEY = "key_profile"
        private const val CYCLE_KEY = "key_cycle"
        private const val TASKS_KEY = "key_tasks"
        private const val ANNIVERSARY_KEY = "key_anniversaries"
        private const val WISHLIST_KEY = "key_wishlist"
        private const val GIFTS_KEY = "key_gifts"
    }

    private val prefs: SharedPreferences = PrefsProvider.getPreferences(context)
    private val gson = Gson()

    fun migrate(): Boolean {
        if (prefs.getBoolean(MIGRATION_MARKER, false)) return true

        return try {
            val profile = parseProfile(prefs.getString(PROFILE_KEY, null))
            val cycle = parseCycle(prefs.getString(CYCLE_KEY, null))
            val tasks = parseList<DailyCareTask>(prefs.getString(TASKS_KEY, null), object : TypeToken<List<DailyCareTask>>() {}.type)
            val anniversaries = parseList<AnniversaryItem>(prefs.getString(ANNIVERSARY_KEY, null), object : TypeToken<List<AnniversaryItem>>() {}.type)
                .filterNot { item ->
                    item.source == AnniversarySource.PROFILE && item.date in setOf("2001-11-17", "2022-11-17", "2024-11-17")
                }
            val wishlist = parseList<WishlistItem>(prefs.getString(WISHLIST_KEY, null), object : TypeToken<List<WishlistItem>>() {}.type)
            val gifts = parseList<GiftRecord>(prefs.getString(GIFTS_KEY, null), object : TypeToken<List<GiftRecord>>() {}.type)

            db.runInTransaction {
                db.profileDao().insert(profile.toEntity())
                db.cycleDao().insert(cycle.toEntity())
                db.taskDao().clear(); db.taskDao().insertAll(tasks.map { it.toEntity() })
                db.anniversaryDao().clear(); db.anniversaryDao().insertAll(anniversaries.map { it.toEntity() })
                db.wishlistDao().clear(); db.wishlistDao().insertAll(wishlist.map { it.toEntity() })
                db.giftLogDao().clear(); db.giftLogDao().insertAll(gifts.map { it.toEntity() })
            }
            prefs.edit().putBoolean(MIGRATION_MARKER, true).apply()
            true
        } catch (_: Exception) {
            prefs.edit().remove(MIGRATION_MARKER).apply()
            false
        }
    }

    private fun parseProfile(raw: String?): WifeProfile {
        if (raw.isNullOrBlank()) return WifeProfile()
        return try {
            val profile = gson.fromJson(raw, WifeProfile::class.java) ?: WifeProfile()
            if (DataManager.isLegacySampleProfile(profile)) WifeProfile() else profile
        } catch (_: Exception) {
            WifeProfile()
        }
    }

    private fun parseCycle(raw: String?): CycleData {
        if (raw.isNullOrBlank()) return CycleData()
        return try {
            val cycle = gson.fromJson(raw, CycleData::class.java) ?: CycleData()
            if (cycle.lastPeriodDate == "2024-11-17" && cycle.cycleLengthDays == 28 && cycle.periodDurationDays == 5) CycleData() else cycle
        } catch (_: Exception) {
            CycleData()
        }
    }

    private fun <T> parseList(raw: String?, type: java.lang.reflect.Type): List<T> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            JsonParser.parseString(raw).takeIf { it.isJsonArray }?.let {
                gson.fromJson<List<T>>(raw, type) ?: emptyList()
            } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }
}
