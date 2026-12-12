package com.lana.wifecare.data.room

import com.lana.wifecare.data.AnniversaryItem
import com.lana.wifecare.data.CycleData
import com.lana.wifecare.data.DailyCareTask
import com.lana.wifecare.data.GiftRecord
import com.lana.wifecare.data.WishlistItem
import com.lana.wifecare.data.WifeProfile
import com.lana.wifecare.data.DiaryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LanaRepository(private val db: LanaDatabase) {
    fun observeProfile(): Flow<WifeProfile> = db.profileDao().observe().map { it?.toProfile() ?: WifeProfile() }
    fun getProfile(): WifeProfile = db.profileDao().get()?.toProfile() ?: WifeProfile()
    fun saveProfile(profile: WifeProfile) = db.profileDao().insert(profile.toEntity())

    fun observeAnniversaries(): Flow<List<AnniversaryItem>> = db.anniversaryDao().observe().map { list -> list.map { it.toItem() } }
    fun getAnniversaries(): List<AnniversaryItem> = db.anniversaryDao().getAll().map { it.toItem() }
    fun replaceAnniversaries(items: List<AnniversaryItem>) {
        db.runInTransaction {
            db.anniversaryDao().clear()
            db.anniversaryDao().insertAll(items.map { it.toEntity() })
        }
    }

    fun observeCycle(): Flow<CycleData> = db.cycleDao().observe().map { it?.toCycleData() ?: CycleData() }
    fun getCycle(): CycleData = db.cycleDao().get()?.toCycleData() ?: CycleData()
    fun saveCycle(cycle: CycleData) = db.cycleDao().insert(cycle.toEntity())

    fun observeTasks(): Flow<List<DailyCareTask>> = db.taskDao().observe().map { list -> list.map { it.toTask() } }
    fun getTasks(): List<DailyCareTask> = db.taskDao().getAll().map { it.toTask() }
    fun replaceTasks(items: List<DailyCareTask>) {
        db.runInTransaction { db.taskDao().clear(); db.taskDao().insertAll(items.map { it.toEntity() }) }
    }

    fun observeWishlist(): Flow<List<WishlistItem>> = db.wishlistDao().observe().map { list -> list.map { it.toItem() } }
    fun getWishlist(): List<WishlistItem> = db.wishlistDao().getAll().map { it.toItem() }
    fun replaceWishlist(items: List<WishlistItem>) {
        db.runInTransaction { db.wishlistDao().clear(); db.wishlistDao().insertAll(items.map { it.toEntity() }) }
    }

    fun observeGifts(): Flow<List<GiftRecord>> = db.giftLogDao().observe().map { list -> list.map { it.toRecord() } }
    fun getGifts(): List<GiftRecord> = db.giftLogDao().getAll().map { it.toRecord() }
    fun replaceGifts(items: List<GiftRecord>) {
        db.runInTransaction { db.giftLogDao().clear(); db.giftLogDao().insertAll(items.map { it.toEntity() }) }
    }

    fun observeDiary(): Flow<List<DiaryEntry>> = db.diaryDao().observe().map { list -> list.map { it.toEntry() } }
    fun getDiary(): List<DiaryEntry> = db.diaryDao().getAll().map { it.toEntry() }
    fun replaceDiary(items: List<DiaryEntry>) {
        db.runInTransaction {
            db.diaryDao().clear()
            items.forEach { db.diaryDao().insert(it.toEntity()) }
        }
    }
    fun deleteDiary(id: String) = db.diaryDao().delete(id)

    fun clearAll() {
        db.runInTransaction {
            db.profileDao().clear()
            db.anniversaryDao().clear()
            db.cycleDao().clear()
            db.taskDao().clear()
            db.wishlistDao().clear()
            db.giftLogDao().clear()
            db.diaryDao().clear()
        }
    }

    fun importBackup(profile: WifeProfile, cycle: CycleData, tasks: List<DailyCareTask>, anniversaries: List<AnniversaryItem>, wishlist: List<WishlistItem>, gifts: List<GiftRecord>, diary: List<DiaryEntry>) {
        db.runInTransaction {
            db.profileDao().insert(profile.toEntity())
            db.cycleDao().insert(cycle.toEntity())
            db.taskDao().clear(); db.taskDao().insertAll(tasks.map { it.toEntity() })
            db.anniversaryDao().clear(); db.anniversaryDao().insertAll(anniversaries.map { it.toEntity() })
            db.wishlistDao().clear(); db.wishlistDao().insertAll(wishlist.map { it.toEntity() })
            db.giftLogDao().clear(); db.giftLogDao().insertAll(gifts.map { it.toEntity() })
            db.diaryDao().clear(); diary.forEach { db.diaryDao().insert(it.toEntity()) }
        }
    }
}
