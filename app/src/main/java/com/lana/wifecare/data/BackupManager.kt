package com.lana.wifecare.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser

data class LanaBackupPayload(
    val schemaVersion: Int = 2,
    val profile: WifeProfile = WifeProfile(),
    val cycleData: CycleData = CycleData(),
    val tasks: List<DailyCareTask> = emptyList(),
    val anniversaries: List<AnniversaryItem> = emptyList(),
    val wishlist: List<WishlistItem> = emptyList(),
    val gifts: List<GiftRecord> = emptyList(),
    val diaryEntries: List<DiaryEntry> = emptyList()
)

object BackupManager {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    const val SCHEMA_VERSION = 2

    fun exportJson(context: Context): String {
        val dm = DataManager(context)
        val payload = LanaBackupPayload(
            schemaVersion = SCHEMA_VERSION,
            profile = dm.getProfile(),
            cycleData = dm.getCycleData(),
            tasks = dm.getDailyTasks(),
            anniversaries = dm.getAnniversaries(),
            wishlist = dm.getWishlist(),
            gifts = dm.getGiftRecords(),
            diaryEntries = dm.getDiaryEntries()
        )
        return gson.toJson(payload)
    }

    fun validateJson(rawJson: String): LanaBackupPayload? {
        if (rawJson.isBlank()) return null
        return runCatching {
            val root = com.google.gson.JsonParser.parseString(rawJson).asJsonObject
            val required = listOf("schemaVersion", "profile", "cycleData", "tasks", "anniversaries", "wishlist", "gifts", "diaryEntries")
            if (required.any { !root.has(it) || root.get(it).isJsonNull }) return null
            if (!root.get("schemaVersion").isJsonPrimitive || !root.get("schemaVersion").asJsonPrimitive.isNumber) return null
            if (root.get("schemaVersion").asInt != SCHEMA_VERSION) return null
            val arrays = listOf("tasks", "anniversaries", "wishlist", "gifts", "diaryEntries")
            if (arrays.any { !root.get(it).isJsonArray }) return null
            if (!root.get("profile").isJsonObject || !root.get("cycleData").isJsonObject) return null

            gson.fromJson(root, LanaBackupPayload::class.java)?.takeIf {
                it.profile.drinkOrder != null && it.profile.sizes != null
            }
        }.getOrNull()
    }

    fun importJson(context: Context, rawJson: String): Boolean {
        val payload = validateJson(rawJson) ?: return false
        return runCatching {
            val dm = DataManager(context)
            dm.importBackup(
                payload.profile,
                payload.cycleData,
                payload.tasks,
                payload.anniversaries,
                payload.wishlist,
                payload.gifts,
                payload.diaryEntries
            )
            true
        }.getOrDefault(false)
    }

    fun clearAllData(context: Context) {
        val dm = DataManager(context)
        dm.clearAllRoomData()
        val prefs = PrefsProvider.getPreferences(context)
        prefs.edit()
            .remove("key_profile").remove("key_cycle").remove("key_tasks")
            .remove("key_anniversaries").remove("key_wishlist").remove("key_gifts")
            .remove("key_profile_backup_v1")
            .remove("key_anniversaries_backup_v1")
            .remove("key_cycle_backup_v1")
            .remove("key_tasks_backup_v1")
            .remove("key_wishlist_backup_v1")
            .remove("key_gifts_backup_v1")
            .remove(MigrationFromPrefs.MIGRATION_MARKER)
            .apply()
    }
}
