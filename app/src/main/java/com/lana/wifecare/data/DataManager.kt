package com.lana.wifecare.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.lana.wifecare.data.room.LanaDatabase
import com.lana.wifecare.data.room.LanaRepository
import com.lana.wifecare.data.room.toEntity
import com.lana.wifecare.data.room.toProfile
import com.lana.wifecare.data.room.toItem
import com.lana.wifecare.data.room.toCycleData
import com.lana.wifecare.data.room.toTask
import com.lana.wifecare.data.room.toItem
import com.lana.wifecare.data.room.toRecord
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.Flow

class DataManager(context: Context) {
    companion object {
        private const val PREFS_VERSION = 1
        private const val PREFS_VERSION_KEY = "prefs_version"
        private const val PROFILE_KEY = "key_profile"
        private const val PROFILE_BACKUP_KEY = "key_profile_backup_v1"

        private fun legacySampleProfile(): WifeProfile {
            return WifeProfile(
                fullName = "Vợ yêu",
                nickname = "Em",
                birthday = "2001-11-17",
                weddingDate = "2024-11-17",
                datingStartDate = "2022-11-17",
                favoriteFoods = "Món ăn yêu thích của em",
                dislikesAndAllergies = "Không có thông tin cần thiết",
                favoriteLipsticks = "Son màu yêu thích",
                favoritePerfume = "Nước hoa yêu thích",
                drinkOrder = DrinkOrder(
                    drinkName = "Trà sữa Ô Long Nướng",
                    sugarLevel = "50% (Ít đường)",
                    iceLevel = "70% (Vừa đá)",
                    toppings = "Trân châu đen + Pudding trứng",
                    brand = "Phúc Long / Koi Thé / Mixue",
                    specialNote = "Luôn dặn quán bỏ thêm ống hút to"
                ),
                sizes = BodySizes(
                    shirtDressSize = "Size M (hoặc S form rộng)",
                    shoeSize = "Size 37 (23.5 cm)",
                    ringSize = "Size 11 (Chu vi ngón 51mm)",
                    pantsSize = "Size 27 (Vòng eo 66-68cm)",
                    heightWeight = "1m60 - 48kg"
                ),
                generalNotes = "Thông tin yêu thương của vợ sẽ được cập nhật ở đây."
            )
        }

        private fun legacyDatesMatch(dateSet: List<String>): Boolean {
            val parsed = dateSet.filter { it.isNotBlank() }
                .mapNotNull { runCatching { LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull() }
            if (parsed.size < 3) return false

            val monthDaySet = parsed.map { it.dayOfMonth to it.monthValue }.toSet()
            return monthDaySet.size == 1
        }

        private fun legacySampleCycleData(): CycleData {
            return CycleData(
                lastPeriodDate = "2024-11-17",
                cycleLengthDays = 28,
                periodDurationDays = 5,
                currentMood = "",
                notes = ""
            )
        }

        private fun isLegacySampleCycleData(data: CycleData): Boolean {
            val sample = legacySampleCycleData()
            return data.lastPeriodDate == sample.lastPeriodDate &&
                data.cycleLengthDays == sample.cycleLengthDays &&
                data.periodDurationDays == sample.periodDurationDays
        }

        fun isLegacySampleProfile(profile: WifeProfile): Boolean {
            val sample = legacySampleProfile()
            val textsMatch = profile.fullName.trim().equals(sample.fullName, ignoreCase = true) &&
                profile.nickname.trim().equals(sample.nickname, ignoreCase = true) &&
                profile.favoriteFoods.trim().equals(sample.favoriteFoods, ignoreCase = true) &&
                profile.generalNotes.trim().equals(sample.generalNotes, ignoreCase = true) &&
                profile.drinkOrder == sample.drinkOrder &&
                profile.sizes == sample.sizes

            return textsMatch && legacyDatesMatch(
                listOf(
                    profile.birthday,
                    profile.weddingDate,
                    profile.datingStartDate
                )
            )
        }

        private fun generatedProfileAnniversaryKeywords(profile: WifeProfile): Set<String> {
            val names = listOf(profile.fullName, profile.nickname, "Vợ yêu", "Em")
                .map { it.trim().lowercase() }
                .filter { it.isNotBlank() }
                .toSet()
            val keywords = mutableSetOf(
                "kỷ niệm ngày cưới",
                "ngày cưới",
                "sinh nhật",
                "ngày sinh nhật",
                "sinh nhật vợ yêu",
                "ngày chính thức yêu nhau",
                "ngày yêu nhau",
                "yêu nhau"
            )
            names.forEach { name ->
                keywords += "sinh nhật $name"
                keywords += "ngày sinh nhật $name"
            }
            return keywords
        }

        private fun isGeneratedProfileAnniversary(item: AnniversaryItem, profile: WifeProfile): Boolean {
            val generatedDates = profileAnniversaryItems(profile).map { it.date }.toSet()
            val normalized = item.title.trim().lowercase()
            val category = item.category.trim().lowercase()
            val generatedKeywords = generatedProfileAnniversaryKeywords(profile)
            val titleMatchesGenerated = normalized in generatedKeywords
            val categoryMatchesGenerated = category == "cưới" || category == "sinh nhật" || category == "tình yêu"
            val dateMatchesGeneratedProfile = item.date.isNotBlank() &&
                item.date in generatedDates &&
                categoryMatchesGenerated &&
                normalized in generatedKeywords
            return (titleMatchesGenerated && categoryMatchesGenerated) || dateMatchesGeneratedProfile
        }

        private fun profileAnniversaryItems(profile: WifeProfile): List<AnniversaryItem> {
            val items = mutableListOf<AnniversaryItem>()
            if (profile.weddingDate.isNotBlank()) {
                items += AnniversaryItem(
                    title = "Kỷ niệm Ngày Cưới",
                    date = profile.weddingDate,
                    category = "Cưới",
                    giftIdea = "Bữa tối lãng mạn tại nhà hàng view đẹp + Bó hoa hồng nhung",
                    note = "Ngày thiêng liêng nhất đời mình. Chuẩn bị quà trước ít nhất 1 tuần!",
                    source = AnniversarySource.PROFILE
                )
            }
            if (profile.birthday.isNotBlank()) {
                items += AnniversaryItem(
                    title = "Sinh nhật Vợ Yêu",
                    date = profile.birthday,
                    category = "Sinh nhật",
                    giftIdea = "Món đồ trong Wishlist vợ từng thích + Bánh kem yến mạch",
                    note = "Dành trọn vẹn cả ngày cho nàng, cấm bận việc đột xuất!",
                    source = AnniversarySource.PROFILE
                )
            }
            if (profile.datingStartDate.isNotBlank()) {
                items += AnniversaryItem(
                    title = "Ngày Chính Thức Yêu Nhau",
                    date = profile.datingStartDate,
                    category = "Tình yêu",
                    giftIdea = "Tái hiện lại buổi hẹn hò đầu tiên tại quán cà phê cũ",
                    note = "Nhớ cảm giác rung động lần đầu nắm tay em.",
                    source = AnniversarySource.PROFILE
                )
            }
            return items
        }

        fun mergeAnniversariesWithProfile(
            profile: WifeProfile,
            existingItems: List<AnniversaryItem>
        ): List<AnniversaryItem> {
            val profileGenerated = profileAnniversaryItems(profile)
            val generatedDates = profileGenerated.map { it.date }.toSet()

            val filtered = existingItems.filterNot { item ->
                val generatedByProfile = isGeneratedProfileAnniversary(item, profile)
                val generatedByDate = item.date.isNotBlank() && item.date in generatedDates && generatedByProfile
                item.source == AnniversarySource.PROFILE || generatedByProfile || generatedByDate
            }

            val merged = mutableListOf<AnniversaryItem>()
            merged.addAll(profileGenerated)
            merged.addAll(filtered)
            return merged.distinctBy { "${it.title}|${it.date}|${it.category}|${it.source}" }
        }
    }

    private val prefs: SharedPreferences = PrefsProvider.getPreferences(context)
    private val gson = Gson()
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val database = LanaDatabase.getInstance(context)
    private val repository = LanaRepository(database)

    init {
        migratePrefsIfNeeded()
        MigrationFromPrefs(context, database).migrate()
    }

    private fun migratePrefsIfNeeded() {
        val currentVersion = prefs.getInt(PREFS_VERSION_KEY, 0)
        if (currentVersion >= PREFS_VERSION) return

        val profileJson = prefs.getString(PROFILE_KEY, null)
        if (!profileJson.isNullOrBlank() && prefs.getString(PROFILE_BACKUP_KEY, null) == null) {
            prefs.edit().putString(PROFILE_BACKUP_KEY, profileJson).apply()
        }
        prefs.edit().putInt(PREFS_VERSION_KEY, PREFS_VERSION).apply()
    }

    private fun backupJsonWithKey(key: String, rawJson: String) {
        if (rawJson.isBlank()) return
        val backupKey = "${key}_backup_v1"
        if (prefs.getString(backupKey, null) == null) {
            prefs.edit().putString(backupKey, rawJson).apply()
        }
    }

    private fun backupProfileJson(rawJson: String) {
        if (rawJson.isBlank()) return
        if (prefs.getString(PROFILE_BACKUP_KEY, null) == null) {
            prefs.edit().putString(PROFILE_BACKUP_KEY, rawJson).apply()
        }
    }

    private fun parseStoredAnniversaries(rawJson: String): List<AnniversaryItem> {
        return try {
            val array = JsonParser.parseString(rawJson).asJsonArray
            array.map { element ->
                val obj = element.asJsonObject
                val source = obj.get("source")?.asString?.lowercase()
                AnniversaryItem(
                    id = obj.get("id")?.asString ?: java.util.UUID.randomUUID().toString(),
                    title = obj.get("title")?.asString.orEmpty(),
                    date = obj.get("date")?.asString.orEmpty(),
                    category = obj.get("category")?.asString.orEmpty(),
                    reminderDaysBefore = obj.get("reminderDaysBefore")?.asInt ?: 7,
                    giftIdea = obj.get("giftIdea")?.asString.orEmpty(),
                    note = obj.get("note")?.asString.orEmpty(),
                    source = when (source) {
                        "profile" -> AnniversarySource.PROFILE
                        else -> AnniversarySource.CUSTOM
                    }
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun isLegacyGeneratedAnniversary(item: AnniversaryItem): Boolean {
        val sample = legacySampleProfile()
        val legacyDates = setOf(sample.birthday, sample.weddingDate, sample.datingStartDate)
        val normalizedTitle = item.title.trim().lowercase()
        val normalizedCategory = item.category.trim().lowercase()
        val matchesGeneratedTitles = normalizedTitle in setOf(
            "kỷ niệm ngày cưới",
            "sinh nhật vợ yêu",
            "ngày chính thức yêu nhau",
            "kỷ niệm ngày cưới ",
            "ngày cưới",
            "sinh nhật"
        )
        val matchesGeneratedCategories = normalizedCategory in setOf("cưới", "sinh nhật", "tình yêu")
        return (matchesGeneratedTitles || matchesGeneratedCategories) && item.date in legacyDates
    }

    private fun clearLegacyData() {
        val anniversaryJson = prefs.getString("key_anniversaries", null)
        if (!anniversaryJson.isNullOrBlank()) {
            backupJsonWithKey("key_anniversaries", anniversaryJson)
            val items = parseStoredAnniversaries(anniversaryJson)
                .filterNot { item ->
                    item.date.isNotBlank() &&
                        item.title.trim().lowercase() in setOf(
                            "kỷ niệm ngày cưới",
                            "sinh nhật vợ yêu",
                            "ngày chính thức yêu nhau",
                            "ngày cưới",
                            "sinh nhật"
                        ) &&
                        item.date in setOf("2001-11-17", "2022-11-17", "2024-11-17")
                }
            prefs.edit().putString("key_anniversaries", gson.toJson(items)).apply()
        }

        val cycleJson = prefs.getString("key_cycle", null)
        if (!cycleJson.isNullOrBlank()) {
            backupJsonWithKey("key_cycle", cycleJson)
            val cycle = gson.fromJson(cycleJson, CycleData::class.java)
            if (cycle != null && isLegacySampleCycleData(cycle)) {
                prefs.edit().remove("key_cycle").apply()
            }
        }

        val profileJson = prefs.getString(PROFILE_KEY, null)
        if (!profileJson.isNullOrBlank()) {
            backupProfileJson(profileJson)
            prefs.edit().remove(PROFILE_KEY).apply()
        }
    }

    private fun recoverPartialProfile(rawJson: String): WifeProfile {
        return try {
            val obj = JsonParser.parseString(rawJson).asJsonObject
            val stringValue: (String) -> String = { key ->
                val element = obj.get(key)
                if (element == null || element.isJsonNull) "" else element.asString.trim()
            }
            val drinkObj = obj.get("drinkOrder")?.takeIf { it.isJsonObject }?.asJsonObject
            val sizesObj = obj.get("sizes")?.takeIf { it.isJsonObject }?.asJsonObject

            WifeProfile(
                fullName = stringValue("fullName"),
                nickname = stringValue("nickname"),
                birthday = stringValue("birthday"),
                weddingDate = stringValue("weddingDate"),
                datingStartDate = stringValue("datingStartDate"),
                avatarEmoji = stringValue("avatarEmoji").ifBlank { "👸" },
                favoriteFoods = stringValue("favoriteFoods"),
                dislikesAndAllergies = stringValue("dislikesAndAllergies"),
                favoriteLipsticks = stringValue("favoriteLipsticks"),
                favoritePerfume = stringValue("favoritePerfume"),
                generalNotes = stringValue("generalNotes"),
                drinkOrder = drinkObj?.let { drinkObject ->
                    DrinkOrder(
                        drinkName = drinkObject.get("drinkName")?.takeUnless { it.isJsonNull }?.asString?.trim().orEmpty(),
                        sugarLevel = drinkObject.get("sugarLevel")?.takeUnless { it.isJsonNull }?.asString?.trim().orEmpty(),
                        iceLevel = drinkObject.get("iceLevel")?.takeUnless { it.isJsonNull }?.asString?.trim().orEmpty(),
                        toppings = drinkObject.get("toppings")?.takeUnless { it.isJsonNull }?.asString?.trim().orEmpty(),
                        brand = drinkObject.get("brand")?.takeUnless { it.isJsonNull }?.asString?.trim().orEmpty(),
                        specialNote = drinkObject.get("specialNote")?.takeUnless { it.isJsonNull }?.asString?.trim().orEmpty()
                    )
                } ?: DrinkOrder(),
                sizes = sizesObj?.let { sizesObject ->
                    BodySizes(
                        shirtDressSize = sizesObject.get("shirtDressSize")?.takeUnless { it.isJsonNull }?.asString?.trim().orEmpty(),
                        shoeSize = sizesObject.get("shoeSize")?.takeUnless { it.isJsonNull }?.asString?.trim().orEmpty(),
                        ringSize = sizesObject.get("ringSize")?.takeUnless { it.isJsonNull }?.asString?.trim().orEmpty(),
                        pantsSize = sizesObject.get("pantsSize")?.takeUnless { it.isJsonNull }?.asString?.trim().orEmpty(),
                        heightWeight = sizesObject.get("heightWeight")?.takeUnless { it.isJsonNull }?.asString?.trim().orEmpty()
                    )
                } ?: BodySizes()
            )
        } catch (e: Exception) {
            WifeProfile()
        }
    }

    // Wife Profile
    fun getProfile(): WifeProfile {
        var profile = try { repository.getProfile() } catch (_: Exception) {
            val json = prefs.getString(PROFILE_KEY, null)
            if (json.isNullOrBlank()) WifeProfile() else try { gson.fromJson(json, WifeProfile::class.java) ?: WifeProfile() } catch (_: Exception) { recoverPartialProfile(json) }
        }
        if (!profile.hasAnyUserData()) {
            val json = prefs.getString(PROFILE_KEY, null)
            if (!json.isNullOrBlank()) {
                val legacyProfile = try { gson.fromJson(json, WifeProfile::class.java) ?: WifeProfile() } catch (_: Exception) { WifeProfile() }
                if (legacyProfile.hasAnyUserData()) {
                    repository.saveProfile(legacyProfile)
                    profile = legacyProfile
                }
            }
        }
        val normalized = profile.copy(
            fullName = profile.fullName.trim(), nickname = profile.nickname.trim(),
            birthday = profile.birthday?.trim().orEmpty(), weddingDate = profile.weddingDate?.trim().orEmpty(),
            datingStartDate = profile.datingStartDate?.trim().orEmpty(), favoriteFoods = profile.favoriteFoods?.trim().orEmpty(),
            dislikesAndAllergies = profile.dislikesAndAllergies?.trim().orEmpty(), favoriteLipsticks = profile.favoriteLipsticks?.trim().orEmpty(),
            favoritePerfume = profile.favoritePerfume?.trim().orEmpty(), generalNotes = profile.generalNotes?.trim().orEmpty(),
            drinkOrder = profile.drinkOrder.copy(
                drinkName = profile.drinkOrder.drinkName.trim(), sugarLevel = profile.drinkOrder.sugarLevel.trim(),
                iceLevel = profile.drinkOrder.iceLevel.trim(), toppings = profile.drinkOrder.toppings.trim(),
                brand = profile.drinkOrder.brand.trim(), specialNote = profile.drinkOrder.specialNote.trim()
            ),
            sizes = profile.sizes.copy(
                shirtDressSize = profile.sizes.shirtDressSize.trim(), shoeSize = profile.sizes.shoeSize.trim(),
                ringSize = profile.sizes.ringSize.trim(), pantsSize = profile.sizes.pantsSize.trim(),
                heightWeight = profile.sizes.heightWeight.trim()
            )
        )
        if (isLegacySampleProfile(normalized)) {
            clearLegacyData()
            repository.saveProfile(WifeProfile())
            return WifeProfile()
        }
        return normalized
    }

    fun saveProfile(profile: WifeProfile) {
        repository.saveProfile(profile)
    }

    // Cycle Data
    fun getCycleData(): CycleData {
        val json = prefs.getString("key_cycle", null)
        if (!json.isNullOrBlank()) {
            val legacyCycle = try { gson.fromJson(json, CycleData::class.java) } catch (_: Exception) { null }
            if (legacyCycle != null && legacyCycle.lastPeriodDate.isNotBlank()) return legacyCycle
        }
        return repository.getCycle()
    }
    fun saveCycleData(cycleData: CycleData) = repository.saveCycle(cycleData)

    // Daily Tasks
    fun getDailyTasks(): List<DailyCareTask> = try { repository.getTasks() } catch (_: Exception) { parseLegacyTasks() }
    fun saveDailyTasks(tasks: List<DailyCareTask>) = repository.replaceTasks(tasks)
    fun toggleTask(taskId: String): List<DailyCareTask> {
        val list = getDailyTasks().map { if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it }
        saveDailyTasks(list)
        return list
    }
    fun addTask(title: String, category: String): List<DailyCareTask> {
        val list = getDailyTasks().toMutableList()
        list.add(DailyCareTask(title = title, category = category))
        saveDailyTasks(list)
        return list
    }
    fun deleteTask(taskId: String): List<DailyCareTask> {
        val list = getDailyTasks().filter { it.id != taskId }
        saveDailyTasks(list)
        return list
    }

    // Anniversaries
    fun getAnniversaries(): List<AnniversaryItem> {
        var storedItems = try { repository.getAnniversaries() } catch (_: Exception) { emptyList() }
        if (storedItems.isEmpty()) {
            val json = prefs.getString("key_anniversaries", null)
            storedItems = if (json.isNullOrBlank()) emptyList() else try {
                val type = object : TypeToken<List<AnniversaryItem>>() {}.type
                gson.fromJson<List<AnniversaryItem>>(json, type) ?: emptyList()
            } catch (_: Exception) { emptyList() }
        }
        val merged = mergeAnniversariesWithProfile(getProfile(), storedItems)
        if (merged != storedItems) {
            try { repository.replaceAnniversaries(merged) } catch (_: Exception) { prefs.edit().putString("key_anniversaries", gson.toJson(merged)).apply() }
        }
        return merged
    }

    fun saveAnniversaries(items: List<AnniversaryItem>) = repository.replaceAnniversaries(items)

    fun syncAnniversariesWithProfile(profile: WifeProfile): List<AnniversaryItem> {
        var storedItems = try { repository.getAnniversaries() } catch (_: Exception) { emptyList() }
        if (storedItems.isEmpty()) {
            val json = prefs.getString("key_anniversaries", null)
            storedItems = if (json.isNullOrBlank()) emptyList() else try {
                val type = object : TypeToken<List<AnniversaryItem>>() {}.type
                gson.fromJson<List<AnniversaryItem>>(json, type) ?: emptyList()
            } catch (_: Exception) { emptyList() }
        }
        val merged = mergeAnniversariesWithProfile(profile, storedItems)
        repository.replaceAnniversaries(merged)
        return merged
    }

    fun addAnniversary(title: String, date: String, category: String, giftIdea: String, note: String, reminderDaysBefore: Int = 7): List<AnniversaryItem> {
        if (title.isBlank() || date.isBlank()) return getAnniversaries()
        val list = getAnniversaries().toMutableList()
        list.add(AnniversaryItem(title = title.trim(), date = date.trim(), category = category.trim().ifBlank { "Kỷ niệm" }, reminderDaysBefore = reminderDaysBefore.coerceIn(0, 365), giftIdea = giftIdea.trim(), note = note.trim(), source = AnniversarySource.CUSTOM))
        saveAnniversaries(list)
        return list
    }

    fun deleteAnniversary(id: String): List<AnniversaryItem> {
        val list = getAnniversaries().filter { it.id != id }
        saveAnniversaries(list)
        return list
    }

    // Wishlist
    fun getWishlist(): List<WishlistItem> {
        val roomItems = repository.getWishlist()
        if (roomItems.isNotEmpty()) return roomItems
        val json = prefs.getString("key_wishlist", null)
        if (json.isNullOrBlank()) return roomItems
        return try {
            val type = object : TypeToken<List<WishlistItem>>() {}.type
            gson.fromJson<List<WishlistItem>>(json, type) ?: roomItems
        } catch (_: Exception) { roomItems }
    }
    fun saveWishlist(items: List<WishlistItem>) = repository.replaceWishlist(items)
    fun addWishlistItem(title: String, estimatedPrice: String, category: String, note: String): List<WishlistItem> {
        val list = getWishlist().toMutableList()
        list.add(WishlistItem(title = title, estimatedPrice = estimatedPrice, category = category, note = note))
        saveWishlist(list)
        return list
    }
    fun toggleWishlistItem(id: String): List<WishlistItem> {
        val list = getWishlist().map { if (it.id == id) it.copy(isPurchased = !it.isPurchased) else it }
        saveWishlist(list)
        return list
    }
    fun deleteWishlistItem(id: String): List<WishlistItem> {
        val list = getWishlist().filter { it.id != id }
        saveWishlist(list)
        return list
    }

    // Gift History
    fun getGiftRecords(): List<GiftRecord> {
        val roomItems = repository.getGifts()
        if (roomItems.isNotEmpty()) return roomItems
        val json = prefs.getString("key_gifts", null)
        if (json.isNullOrBlank()) return roomItems
        return try {
            val type = object : TypeToken<List<GiftRecord>>() {}.type
            gson.fromJson<List<GiftRecord>>(json, type) ?: roomItems
        } catch (_: Exception) { roomItems }
    }
    fun saveGiftRecords(records: List<GiftRecord>) = repository.replaceGifts(records)
    fun addGiftRecord(occasion: String, giftName: String, year: String, reaction: String): List<GiftRecord> {
        val list = getGiftRecords().toMutableList()
        list.add(GiftRecord(occasion = occasion, giftName = giftName, year = year, reaction = reaction))
        saveGiftRecords(list)
        return list
    }

    // Diary Entries
    fun getDiaryEntries(): List<DiaryEntry> = repository.getDiary()
    fun saveDiaryEntries(entries: List<DiaryEntry>) = repository.replaceDiary(entries)
    fun addDiaryEntry(title: String, entryDate: String, note: String, imageBase64: String): List<DiaryEntry> {
        if (title.isBlank()) return getDiaryEntries()
        val entries = getDiaryEntries().toMutableList()
        entries.add(DiaryEntry(title = title.trim(), entryDate = entryDate.trim(), note = note.trim(), imageBase64 = imageBase64))
        saveDiaryEntries(entries)
        return entries
    }
    fun deleteDiaryEntry(id: String): List<DiaryEntry> {
        repository.deleteDiary(id)
        return getDiaryEntries()
    }
    fun observeDiaryEntries(): Flow<List<DiaryEntry>> = repository.observeDiary()

    fun clearAllRoomData() = repository.clearAll()

    // Import transaction/clear Room
    fun importBackup(profile: WifeProfile, cycle: CycleData, tasks: List<DailyCareTask>, anniversaries: List<AnniversaryItem>, wishlist: List<WishlistItem>, gifts: List<GiftRecord>, diary: List<DiaryEntry>) {
        repository.importBackup(profile, cycle, tasks, anniversaries, wishlist, gifts, diary)
    }

    // Helper Calculations
    data class ProfileDisplaySummary(
        val nickname: String,
        val displayName: String,
        val daysTogether: Long,
        val upcomingAnniversaryTitle: String?,
        val daysUntilUpcoming: Long
    )

    fun buildProfileDisplaySummary(profile: WifeProfile, anniversaries: List<AnniversaryItem>): ProfileDisplaySummary {
        val nickname = profile.nickname.ifBlank { "vợ yêu" }
        val upcoming = anniversaries
            .filter { it.date.isNotBlank() }
            .minByOrNull { calculateDaysUntilNextAnniversary(it.date) }
        val daysUntil = upcoming?.let { calculateDaysUntilNextAnniversary(it.date) } ?: 0L
        return ProfileDisplaySummary(
            nickname = nickname,
            displayName = profile.displayName(),
            daysTogether = calculateDaysTogether(profile.datingStartDate),
            upcomingAnniversaryTitle = upcoming?.title,
            daysUntilUpcoming = daysUntil
        )
    }

    fun calculateDaysTogether(startDateStr: String): Long {
        return try {
            val startDate = LocalDate.parse(startDateStr, dateFormatter)
            val today = LocalDate.now()
            ChronoUnit.DAYS.between(startDate, today)
        } catch (e: Exception) {
            0L
        }
    }

    fun calculateDaysUntilNextAnniversary(dateStr: String): Long {
        return try {
            val originalDate = LocalDate.parse(dateStr, dateFormatter)
            val today = LocalDate.now()

            var nextOccurrence = if (originalDate.monthValue == 2 && originalDate.dayOfMonth == 29 && !today.isLeapYear) {
                LocalDate.of(today.year, 2, 28)
            } else {
                originalDate.withYear(today.year)
            }

            if (nextOccurrence.isBefore(today)) {
                nextOccurrence = nextOccurrence.plusYears(1)
            }
            ChronoUnit.DAYS.between(today, nextOccurrence)
        } catch (e: Exception) {
            0L
        }
    }

    fun calculateCycleInfo(cycleData: CycleData): Pair<Int, CyclePhaseInfo> {
        if (!cycleData.isComplete()) {
            return 0 to CyclePhaseInfo(
                type = CyclePhaseType.LUTEAL_PMS,
                title = "Chưa có dữ liệu chu kỳ",
                emoji = "📝",
                durationText = "Cập nhật chu kỳ để thấy giai đoạn hiện tại",
                wifeState = "Chưa có đủ dữ liệu để phân tích tâm lý và kỳ kinh.",
                husbandAdvice = "Hãy cập nhật ngày hành kinh gần nhất và độ dài chu kỳ của vợ để Lana hỗ trợ đúng hơn.",
                carePriority = "Cần nhập dữ liệu trước",
                recommendedFoods = "Thông tin dinh dưỡng sẽ xuất hiện sau khi hồ sơ chu kỳ được cập nhật."
            )
        }

        val lastDate = runCatching { LocalDate.parse(cycleData.lastPeriodDate, dateFormatter) }.getOrNull()
            ?: return 0 to CyclePhaseInfo(
                type = CyclePhaseType.LUTEAL_PMS,
                title = "Ngày chu kỳ không hợp lệ",
                emoji = "📝",
                durationText = "Vui lòng cập nhật lại ngày bắt đầu kỳ gần nhất",
                wifeState = "Định dạng ngày chu kỳ chưa đúng (yyyy-MM-dd).",
                husbandAdvice = "Hãy chỉnh sửa lại ngày hành kinh gần nhất của vợ để Lana tính toán chính xác.",
                carePriority = "Cần cập nhật lại ngày",
                recommendedFoods = "Thông tin dinh dưỡng sẽ xuất hiện sau khi ngày chu kỳ hợp lệ."
            )
        val today = LocalDate.now()
        val diff = ChronoUnit.DAYS.between(lastDate, today).toInt()
        val normalized = ((diff % cycleData.cycleLengthDays) + cycleData.cycleLengthDays) % cycleData.cycleLengthDays
        val dayOfCycle = if (normalized == 0) cycleData.cycleLengthDays else normalized
        val phaseInfo = ToolkitGenerator.getCyclePhaseInfo(dayOfCycle)
        return Pair(dayOfCycle, phaseInfo)
    }

    fun predictNextPeriodDate(cycleData: CycleData): String {
        if (!cycleData.isComplete()) return ""
        return try {
            val lastDate = LocalDate.parse(cycleData.lastPeriodDate, dateFormatter)
            val nextDate = lastDate.plusDays(cycleData.cycleLengthDays.toLong())
            nextDate.format(dateFormatter)
        } catch (e: Exception) {
            ""
        }
    }

    fun predictOvulationDate(cycleData: CycleData): String {
        if (!cycleData.isComplete()) return ""
        return try {
            val lastDate = LocalDate.parse(cycleData.lastPeriodDate, dateFormatter)
            val ovulationDate = lastDate.plusDays((cycleData.cycleLengthDays - 14).toLong())
            ovulationDate.format(dateFormatter)
        } catch (e: Exception) {
            ""
        }
    }

    private fun parseLegacyTasks(): List<DailyCareTask> {
        val json = prefs.getString("key_tasks", null) ?: return emptyList()
        return try {
            val listType = object : TypeToken<List<DailyCareTask>>() {}.type
            gson.fromJson<List<DailyCareTask>>(json, listType) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Observers
    fun observeProfile(): Flow<WifeProfile> = repository.observeProfile()
    fun observeAnniversaries(): Flow<List<AnniversaryItem>> = repository.observeAnniversaries()
    fun observeCycleData(): Flow<CycleData> = repository.observeCycle()
    fun observeDailyTasks(): Flow<List<DailyCareTask>> = repository.observeTasks()
    fun observeWishlist(): Flow<List<WishlistItem>> = repository.observeWishlist()
    fun observeGiftRecords(): Flow<List<GiftRecord>> = repository.observeGifts()
}

