package com.lana.wifecare.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.lana.wifecare.data.room.LanaDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DataManagerProfileSyncTest {
    private fun newDataManager(): DataManager {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("wife_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        return DataManager(context)
    }

    @Test
    fun syncAnniversariesWithProfile_usesLatestWeddingDate() {
        val existing = listOf(
            AnniversaryItem(
                title = "Kỷ niệm Ngày Cưới",
                date = "2023-11-20",
                category = "Cưới",
                giftIdea = "Old idea",
                note = "Old note"
            ),
            AnniversaryItem(
                title = "Sinh nhật Vợ Yêu",
                date = "1997-08-20",
                category = "Sinh nhật",
                giftIdea = "Gift",
                note = "Note"
            )
        )

        val updatedProfile = WifeProfile(
            birthday = "1997-08-20",
            weddingDate = "2026-06-15",
            datingStartDate = "2019-05-12"
        )
        val synced = DataManager.mergeAnniversariesWithProfile(updatedProfile, existing)

        assertEquals(3, synced.size)
        assertTrue(synced.any { it.category == "Cưới" && it.date == "2026-06-15" })
        assertEquals(1, synced.count { it.category == "Cưới" })
    }

    @Test
    fun getProfile_keepsRealProfileWhenOnlySampleFieldsOverlap() {
        val dm = newDataManager()
        val prefs = ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("wife_care_prefs", Context.MODE_PRIVATE)

        val realProfile = WifeProfile(
            fullName = "Lan Anh",
            nickname = "Em",
            birthday = "1997-08-20",
            weddingDate = "2026-06-15",
            datingStartDate = "2019-05-12",
            favoriteFoods = "Món ăn yêu thích của em",
            generalNotes = "Thông tin yêu thương của vợ sẽ được cập nhật ở đây."
        )
        prefs.edit().putString("key_profile", com.google.gson.Gson().toJson(realProfile)).commit()

        val profile = dm.getProfile()

        assertEquals("Lan Anh", profile.fullName)
        assertTrue(profile.isProfileComplete())
        assertFalse(profile.fullName.equals("Vợ yêu", ignoreCase = true))
    }

    @Test
    fun getProfile_keepsUserProfileWhenSampleNameButDatesAreUpdated() {
        val dm = newDataManager()
        val prefs = ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("wife_care_prefs", Context.MODE_PRIVATE)

        val realProfile = WifeProfile(
            fullName = "Vợ yêu",
            nickname = "Em",
            birthday = "1997-08-20",
            weddingDate = "2026-06-15",
            datingStartDate = "2019-05-12",
            favoriteFoods = "Món ăn yêu thích của em",
            generalNotes = "Thông tin yêu thương của vợ sẽ được cập nhật ở đây."
        )
        prefs.edit().putString("key_profile", com.google.gson.Gson().toJson(realProfile)).commit()

        val profile = dm.getProfile()

        assertEquals("1997-08-20", profile.birthday)
        assertEquals("2026-06-15", profile.weddingDate)
        assertEquals("2019-05-12", profile.datingStartDate)
        assertFalse(DataManager.isLegacySampleProfile(profile))
    }

    @Test
    fun getProfile_keepsValidProfileWithNicknameEm() {
        val dm = newDataManager()
        val prefs = ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("wife_care_prefs", Context.MODE_PRIVATE)

        val validProfile = WifeProfile(
            fullName = "Lan",
            nickname = "Em",
            birthday = "1998-02-15",
            weddingDate = "2021-12-30",
            datingStartDate = "2019-05-12"
        )
        prefs.edit().putString("key_profile", com.google.gson.Gson().toJson(validProfile)).commit()

        val profile = dm.getProfile()

        assertEquals("Lan", profile.fullName)
        assertEquals("Em", profile.nickname)
        assertTrue(profile.isProfileComplete())
        assertFalse(DataManager.isLegacySampleProfile(profile))
    }

    @Test
    fun getProfile_migratesLegacySampleAcrossDifferentYears() {
        val dm = newDataManager()
        val prefs = ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("wife_care_prefs", Context.MODE_PRIVATE)

        val legacyPayloads = listOf(
            """
            {
              "fullName":"Vợ yêu",
              "nickname":"Em",
              "birthday":"2001-11-17",
              "weddingDate":"2023-11-17",
              "datingStartDate":"2022-11-17",
              "favoriteFoods":"Món ăn yêu thích của em",
              "dislikesAndAllergies":"Không có thông tin cần thiết",
              "favoritePerfume":"Nước hoa yêu thích",
              "drinkOrder":{"drinkName":"Trà sữa Ô Long Nướng","sugarLevel":"50% (Ít đường)","iceLevel":"70% (Vừa đá)","toppings":"Trân châu đen + Pudding trứng","brand":"Phúc Long / Koi Thé / Mixue","specialNote":"Luôn dặn quán bỏ thêm ống hút to"},
              "sizes":{"shirtDressSize":"Size M (hoặc S form rộng)","shoeSize":"Size 37 (23.5 cm)","ringSize":"Size 11 (Chu vi ngón 51mm)","pantsSize":"Size 27 (Vòng eo 66-68cm)","heightWeight":"1m60 - 48kg"},
              "generalNotes":"Thông tin yêu thương của vợ sẽ được cập nhật ở đây."
            }
            """.trimIndent(),
            """
            {
              "fullName":"Vợ yêu",
              "nickname":"Em",
              "birthday":"2001-11-17",
              "weddingDate":"2024-11-17",
              "datingStartDate":"2022-11-17",
              "favoriteFoods":"Món ăn yêu thích của em",
              "dislikesAndAllergies":"Không có thông tin cần thiết",
              "favoritePerfume":"Nước hoa yêu thích",
              "drinkOrder":{"drinkName":"Trà sữa Ô Long Nướng","sugarLevel":"50% (Ít đường)","iceLevel":"70% (Vừa đá)","toppings":"Trân châu đen + Pudding trứng","brand":"Phúc Long / Koi Thé / Mixue","specialNote":"Luôn dặn quán bỏ thêm ống hút to"},
              "sizes":{"shirtDressSize":"Size M (hoặc S form rộng)","shoeSize":"Size 37 (23.5 cm)","ringSize":"Size 11 (Chu vi ngón 51mm)","pantsSize":"Size 27 (Vòng eo 66-68cm)","heightWeight":"1m60 - 48kg"},
              "generalNotes":"Thông tin yêu thương của vợ sẽ được cập nhật ở đây."
            }
            """.trimIndent(),
            """
            {
              "fullName":"Vợ yêu",
              "nickname":"Em",
              "birthday":"2001-11-17",
              "weddingDate":"2026-11-17",
              "datingStartDate":"2022-11-17",
              "favoriteFoods":"Món ăn yêu thích của em",
              "dislikesAndAllergies":"Không có thông tin cần thiết",
              "favoritePerfume":"Nước hoa yêu thích",
              "drinkOrder":{"drinkName":"Trà sữa Ô Long Nướng","sugarLevel":"50% (Ít đường)","iceLevel":"70% (Vừa đá)","toppings":"Trân châu đen + Pudding trứng","brand":"Phúc Long / Koi Thé / Mixue","specialNote":"Luôn dặn quán bỏ thêm ống hút to"},
              "sizes":{"shirtDressSize":"Size M (hoặc S form rộng)","shoeSize":"Size 37 (23.5 cm)","ringSize":"Size 11 (Chu vi ngón 51mm)","pantsSize":"Size 27 (Vòng eo 66-68cm)","heightWeight":"1m60 - 48kg"},
              "generalNotes":"Thông tin yêu thương của vợ sẽ được cập nhật ở đây."
            }
            """.trimIndent()
        )

        legacyPayloads.forEach { payload ->
            prefs.edit().putString("key_profile", payload).commit()
            val profile = dm.getProfile()
            assertTrue(profile.fullName.isBlank())
            assertTrue(profile.nickname.isBlank())
            assertFalse(profile.isProfileComplete())
        }
    }

    @Test
    fun getProfile_keepsProfileWhenSampleTextButDifferentMonthDay() {
        val dm = newDataManager()
        val prefs = ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("wife_care_prefs", Context.MODE_PRIVATE)

        val realProfile = WifeProfile(
            fullName = "Vợ yêu",
            nickname = "Em",
            birthday = "1997-08-20",
            weddingDate = "2026-06-15",
            datingStartDate = "2019-05-12",
            favoriteFoods = "Món ăn yêu thích của em",
            generalNotes = "Thông tin yêu thương của vợ sẽ được cập nhật ở đây."
        )
        prefs.edit().putString("key_profile", com.google.gson.Gson().toJson(realProfile)).commit()

        val profile = dm.getProfile()

        assertEquals("1997-08-20", profile.birthday)
        assertEquals("2026-06-15", profile.weddingDate)
        assertEquals("2019-05-12", profile.datingStartDate)
        assertFalse(DataManager.isLegacySampleProfile(profile))
    }

    @Test
    fun syncAnniversariesWithProfile_treatsNullSourceGeneratedItemsAsProfileGenerated() {
        val dm = newDataManager()
        val profile = WifeProfile(
            fullName = "Lan",
            nickname = "Em",
            birthday = "1997-08-20",
            weddingDate = "2026-06-15",
            datingStartDate = "2019-05-12"
        )

        val legacyItems = listOf(
            AnniversaryItem(title = "Kỷ niệm Ngày Cưới", date = "2026-06-15", category = "Cưới", giftIdea = "old", note = "old"),
            AnniversaryItem(title = "Sinh nhật Vợ Yêu", date = "1997-08-20", category = "Sinh nhật", giftIdea = "old", note = "old"),
            AnniversaryItem(title = "Ngày Chính Thức Yêu Nhau", date = "2019-05-12", category = "Tình yêu", giftIdea = "old", note = "old"),
            AnniversaryItem(title = "Ngày đi du lịch đầu tiên", date = "2024-04-20", category = "Cá nhân", giftIdea = "custom", note = "custom", source = AnniversarySource.CUSTOM)
        )

        dm.saveAnniversaries(legacyItems)

        val once = dm.syncAnniversariesWithProfile(profile)
        val twice = dm.syncAnniversariesWithProfile(profile)

        assertEquals(4, once.size)
        assertEquals(4, twice.size)
        assertEquals(1, once.count { it.category == "Cá nhân" && it.source == AnniversarySource.CUSTOM })
        assertEquals(3, once.count { it.source == AnniversarySource.PROFILE })
        assertTrue(once.any { it.title == "Kỷ niệm Ngày Cưới" && it.date == "2026-06-15" })
        assertTrue(once.any { it.title == "Sinh nhật Vợ Yêu" && it.date == "1997-08-20" })
        assertTrue(once.any { it.title == "Ngày Chính Thức Yêu Nhau" && it.date == "2019-05-12" })
    }

    @Test
    fun syncAnniversariesWithProfile_removesGeneratedItemsByTitleAndCategoryEvenWhenDateChanges() {
        val dm = newDataManager()
        val profile = WifeProfile(
            fullName = "Lan",
            nickname = "Em",
            birthday = "1997-08-20",
            weddingDate = "2026-06-15",
            datingStartDate = "2019-05-12"
        )

        val existing = listOf(
            AnniversaryItem(title = "Sinh nhật Lan", date = "2024-08-19", category = "Sinh nhật", giftIdea = "old", note = "old"),
            AnniversaryItem(title = "Kỷ niệm Ngày Cưới", date = "2025-06-15", category = "Cưới", giftIdea = "old", note = "old"),
            AnniversaryItem(title = "Ngày Chính Thức Yêu Nhau", date = "2020-05-11", category = "Tình yêu", giftIdea = "old", note = "old"),
            AnniversaryItem(title = "Ngày đi du lịch đầu tiên", date = "2026-06-15", category = "Cưới", giftIdea = "custom", note = "custom", source = AnniversarySource.CUSTOM)
        )

        dm.saveAnniversaries(existing)
        val synced = dm.syncAnniversariesWithProfile(profile)

        assertEquals(4, synced.size)
        assertEquals(3, synced.count { it.source == AnniversarySource.PROFILE })
        assertEquals(1, synced.count { it.title == "Ngày đi du lịch đầu tiên" && it.source == AnniversarySource.CUSTOM })
        assertFalse(synced.any { it.title == "Sinh nhật Lan" && it.date == "2024-08-19" })
    }

    @Test
    fun syncAnniversariesWithProfile_keepsCustomEntryWhenDifferentTitleSameDateCategory() {
        val dm = newDataManager()
        val profile = WifeProfile(
            fullName = "Lan",
            nickname = "Em",
            birthday = "1997-08-20",
            weddingDate = "2026-06-15",
            datingStartDate = "2019-05-12"
        )

        val existing = listOf(
            AnniversaryItem(title = "Ngày cưới lỡ hẹn", date = "2026-06-15", category = "Cưới", giftIdea = "custom", note = "custom", source = AnniversarySource.CUSTOM),
            AnniversaryItem(title = "Sinh nhật nhà mình", date = "1997-08-20", category = "Sinh nhật", giftIdea = "custom", note = "custom", source = AnniversarySource.CUSTOM)
        )

        dm.saveAnniversaries(existing)
        val synced = dm.syncAnniversariesWithProfile(profile)

        assertEquals(5, synced.size)
        assertEquals(1, synced.count { it.title == "Ngày cưới lỡ hẹn" && it.source == AnniversarySource.CUSTOM })
        assertEquals(1, synced.count { it.title == "Sinh nhật nhà mình" && it.source == AnniversarySource.CUSTOM })
    }

    @Test
    fun getProfile_keepsUserWishlistGiftAndCycleWhenLegacyProfileIsCleared() {
        val dm = newDataManager()
        val prefs = ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("wife_care_prefs", Context.MODE_PRIVATE)

        val legacyJson = """
            {
              "fullName":"Vợ yêu",
              "nickname":"Em",
              "birthday":"2001-11-17",
              "weddingDate":"2024-11-17",
              "datingStartDate":"2022-11-17",
              "favoriteFoods":"Món ăn yêu thích của em",
              "dislikesAndAllergies":"Không có thông tin cần thiết",
              "favoritePerfume":"Nước hoa yêu thích",
              "drinkOrder":{"drinkName":"Trà sữa Ô Long Nướng","sugarLevel":"50% (Ít đường)","iceLevel":"70% (Vừa đá)","toppings":"Trân châu đen + Pudding trứng","brand":"Phúc Long / Koi Thé / Mixue","specialNote":"Luôn dặn quán bỏ thêm ống hút to"},
              "sizes":{"shirtDressSize":"Size M (hoặc S form rộng)","shoeSize":"Size 37 (23.5 cm)","ringSize":"Size 11 (Chu vi ngón 51mm)","pantsSize":"Size 27 (Vòng eo 66-68cm)","heightWeight":"1m60 - 48kg"},
              "generalNotes":"Thông tin yêu thương của vợ sẽ được cập nhật ở đây."
            }
        """.trimIndent()

        val userWishlist = listOf(WishlistItem(id = "wish-1", title = "Bộ son yêu thích", estimatedPrice = "900k", category = "Mỹ phẩm", note = "Màu hồng"))
        val userGifts = listOf(GiftRecord(id = "gift-1", occasion = "8/3", giftName = "Bó hoa", year = "2026", reaction = "Vợ rất thích"))
        val userCycle = CycleData(lastPeriodDate = "2026-01-10", cycleLengthDays = 30, periodDurationDays = 5, currentMood = "Vui", notes = "user note")

        prefs.edit()
            .putString("key_profile", legacyJson)
            .putString("key_wishlist", com.google.gson.Gson().toJson(userWishlist))
            .putString("key_gifts", com.google.gson.Gson().toJson(userGifts))
            .putString("key_cycle", com.google.gson.Gson().toJson(userCycle))
            .commit()

        val profile = dm.getProfile()

        assertTrue(profile.fullName.isBlank())
        assertTrue(profile.nickname.isBlank())
        assertTrue(dm.getWishlist().any { it.title == "Bộ son yêu thích" })
        assertTrue(dm.getGiftRecords().any { it.giftName == "Bó hoa" })
        assertEquals("2026-01-10", dm.getCycleData().lastPeriodDate)
        assertNotNull(prefs.getString("key_profile_backup_v1", null))
    }

    @Test
    fun migratePrefsIfNeeded_doesNotOverwriteExistingBackup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("wife_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val firstProfile = WifeProfile(fullName = "Lan", nickname = "Em", birthday = "1998-02-15")
        prefs.edit().putString("key_profile", com.google.gson.Gson().toJson(firstProfile)).commit()

        DataManager(context)
        val firstBackup = prefs.getString("key_profile_backup_v1", null)
        assertNotNull(firstBackup)

        prefs.edit().putString("key_profile", com.google.gson.Gson().toJson(WifeProfile(fullName = "New", nickname = "User", birthday = "2000-01-01"))).commit()
        DataManager(context)
        val secondBackup = prefs.getString("key_profile_backup_v1", null)

        assertNotNull(firstBackup)
        assertEquals(firstBackup, secondBackup)
        assertEquals(1, prefs.getInt("prefs_version", 0))
    }

    @Test
    fun getProfile_keepsRealProfileWhenJsonMissingSomeFields() {
        val dm = newDataManager()
        val prefs = ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("wife_care_prefs", Context.MODE_PRIVATE)

        val partialJson = """
            {
              "fullName": "Lan",
              "nickname": "Em",
              "birthday": "1998-02-15",
              "weddingDate": null,
              "datingStartDate": "2019-05-12",
              "favoriteFoods": "Cơm rang",
              "drinkOrder": {"drinkName": "Trà sữa"}
            }
        """.trimIndent()

        prefs.edit().putString("key_profile", partialJson).commit()

        val profile = dm.getProfile()

        assertEquals("Lan", profile.fullName)
        assertEquals("1998-02-15", profile.birthday)
        assertTrue(profile.isProfileComplete())
        assertFalse(DataManager.isLegacySampleProfile(profile))
    }

    @Test
    fun profileOnlyBirthdayGeneratesOnlyBirthdayAnniversary() {
        val profile = WifeProfile(fullName = "Lan", nickname = "Em", birthday = "1998-02-15")
        val merged = DataManager.mergeAnniversariesWithProfile(profile, emptyList())

        assertEquals(1, merged.size)
        assertEquals("Sinh nhật Vợ Yêu", merged.first().title)
        assertEquals("1998-02-15", merged.first().date)
    }

    @Test
    fun profileOnlyWeddingDateGeneratesOnlyWeddingAnniversary() {
        val profile = WifeProfile(fullName = "Lan", nickname = "Em", weddingDate = "2021-12-30")
        val merged = DataManager.mergeAnniversariesWithProfile(profile, emptyList())

        assertEquals(1, merged.size)
        assertEquals("Kỷ niệm Ngày Cưới", merged.first().title)
        assertEquals("2021-12-30", merged.first().date)
    }

    @Test
    fun buildProfileDisplaySummary_updatesForNicknameBirthdayAndDatingChanges() {
        val dm = newDataManager()
        val profile = WifeProfile(fullName = "Lan", nickname = "Em", birthday = "1998-02-15", datingStartDate = "2019-05-12")
        val initial = dm.buildProfileDisplaySummary(profile, DataManager.mergeAnniversariesWithProfile(profile, emptyList()))

        assertEquals("Em", initial.nickname)
        assertEquals("Lan", initial.displayName)

        val updated = profile.copy(nickname = "Gấu", birthday = "1999-02-15", datingStartDate = "2020-05-12")
        val next = dm.buildProfileDisplaySummary(updated, DataManager.mergeAnniversariesWithProfile(updated, emptyList()))

        assertEquals("Gấu", next.nickname)
        assertEquals("Lan", next.displayName)
    }

    @Test
    fun calculateDaysUntilNextAnniversary_handlesLeapDayAndPassedDates() {
        val dm = newDataManager()

        val leapDayResult = dm.calculateDaysUntilNextAnniversary("2024-02-29")
        val passedResult = dm.calculateDaysUntilNextAnniversary(java.time.LocalDate.now().minusDays(30).toString())

        assertTrue(leapDayResult >= 0L)
        assertTrue(passedResult > 0L)
    }

    @Test
    fun calculateCycleInfo_returnsEmptyStateWhenDataMissing() {
        val dm = newDataManager()
        val (dayOfCycle, phaseInfo) = dm.calculateCycleInfo(CycleData())

        assertEquals(0, dayOfCycle)
        assertEquals("Chưa có dữ liệu chu kỳ", phaseInfo.title)
    }

    @Test
    fun getProfile_migratesLegacyFixedDateSampleProfileToEmptyProfile() {
        val dm = newDataManager()
        val prefs = ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("wife_care_prefs", Context.MODE_PRIVATE)
        val legacyJson = """
            {
              "fullName":"Vợ yêu",
              "nickname":"Em",
              "birthday":"2001-11-17",
              "weddingDate":"2024-11-17",
              "datingStartDate":"2022-11-17",
              "favoriteFoods":"Món ăn yêu thích của em",
              "dislikesAndAllergies":"Không có thông tin cần thiết",
              "favoritePerfume":"Nước hoa yêu thích",
              "drinkOrder":{"drinkName":"Trà sữa Ô Long Nướng","sugarLevel":"50% (Ít đường)","iceLevel":"70% (Vừa đá)","toppings":"Trân châu đen + Pudding trứng","brand":"Phúc Long / Koi Thé / Mixue","specialNote":"Luôn dặn quán bỏ thêm ống hút to"},
              "sizes":{"shirtDressSize":"Size M (hoặc S form rộng)","shoeSize":"Size 37 (23.5 cm)","ringSize":"Size 11 (Chu vi ngón 51mm)","pantsSize":"Size 27 (Vòng eo 66-68cm)","heightWeight":"1m60 - 48kg"},
              "generalNotes":"Thông tin yêu thương của vợ sẽ được cập nhật ở đây."
            }
        """.trimIndent()

        val oldAnniversaries = listOf(
            AnniversaryItem(title = "Kỷ niệm Ngày Cưới", date = "2024-11-17", category = "Cưới", source = AnniversarySource.PROFILE),
            AnniversaryItem(title = "Sinh nhật Vợ Yêu", date = "2001-11-17", category = "Sinh nhật", source = AnniversarySource.PROFILE),
            AnniversaryItem(title = "Ngày đi du lịch đầu tiên", date = "2024-04-20", category = "Cá nhân", source = AnniversarySource.CUSTOM)
        )
        prefs.edit()
            .putString("key_profile", legacyJson)
            .putString("key_anniversaries", com.google.gson.Gson().toJson(oldAnniversaries))
            .putString("key_cycle", com.google.gson.Gson().toJson(CycleData(lastPeriodDate = "2024-11-17", cycleLengthDays = 28, periodDurationDays = 5)))
            .commit()

        val profile = dm.getProfile()
        val anniversaries = dm.getAnniversaries()

        assertTrue(profile.fullName.isBlank())
        assertTrue(profile.nickname.isBlank())
        assertFalse(profile.isProfileComplete())
        assertTrue(anniversaries.any { it.title == "Ngày đi du lịch đầu tiên" && it.source == AnniversarySource.CUSTOM })

        val backup = prefs.getString("key_profile_backup_v1", null)
        assertNotNull(backup)
        assertTrue(backup!!.contains("\"fullName\":\"Vợ yêu\""))
        assertNotNull(prefs.getString("key_anniversaries_backup_v1", null))
        assertNotNull(prefs.getString("key_cycle_backup_v1", null))
    }

    @Test
    fun getProfile_invalidJson_doesNotCrashAndKeepsSafeProfile() {
        val dm = newDataManager()
        val prefs = ApplicationProvider.getApplicationContext<Context>()
            .getSharedPreferences("wife_care_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("key_profile", "{not valid json").commit()

        val profile = dm.getProfile()

        assertTrue(profile.fullName.isBlank())
        assertFalse(profile.isProfileComplete())
        assertTrue(profile.birthday.isBlank())
    }

    @Test
    fun syncAnniversariesWithProfile_keepsCustomEntriesAndIsIdempotent() {
        val dm = newDataManager()
        val profile = WifeProfile(
            fullName = "Lan",
            nickname = "Em",
            birthday = "1998-02-15",
            weddingDate = "2021-12-30",
            datingStartDate = "2019-05-12"
        )
        val custom = AnniversaryItem(
            title = "Ngày đi du lịch đầu tiên",
            date = "2024-04-20",
            category = "Cá nhân",
            giftIdea = "Lịch trình",
            note = "Mốc đặc biệt",
            source = AnniversarySource.CUSTOM
        )

        dm.saveAnniversaries(listOf(custom))

        val once = dm.syncAnniversariesWithProfile(profile)
        val twice = dm.syncAnniversariesWithProfile(profile)

        assertEquals(4, once.size)
        assertEquals(4, twice.size)
        assertTrue(once.any { it.title == "Ngày đi du lịch đầu tiên" && it.source == AnniversarySource.CUSTOM })
        assertTrue(twice.any { it.title == "Ngày đi du lịch đầu tiên" && it.source == AnniversarySource.CUSTOM })
    }
}
