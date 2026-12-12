package com.lana.wifecare.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles WHERE id = 1")
    fun observe(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles WHERE id = 1")
    fun get(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: ProfileEntity)

    @Query("DELETE FROM profiles")
    fun clear()
}

@Dao
interface AnniversaryDao {
    @Query("SELECT * FROM anniversaries")
    fun observe(): Flow<List<AnniversaryEntity>>

    @Query("SELECT * FROM anniversaries")
    fun getAll(): List<AnniversaryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(items: List<AnniversaryEntity>)

    @Query("DELETE FROM anniversaries")
    fun clear()

    @Query("DELETE FROM anniversaries WHERE source = 'PROFILE'")
    fun clearProfileItems()
}

@Dao
interface CycleDao {
    @Query("SELECT * FROM cycle_entries WHERE id = 1")
    fun observe(): Flow<CycleEntryEntity?>

    @Query("SELECT * FROM cycle_entries WHERE id = 1")
    fun get(): CycleEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: CycleEntryEntity)

    @Query("DELETE FROM cycle_entries")
    fun clear()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks")
    fun observe(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks")
    fun getAll(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(items: List<TaskEntity>)

    @Query("DELETE FROM tasks")
    fun clear()
}

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist_items")
    fun observe(): Flow<List<WishlistEntity>>

    @Query("SELECT * FROM wishlist_items")
    fun getAll(): List<WishlistEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(items: List<WishlistEntity>)

    @Query("DELETE FROM wishlist_items")
    fun clear()
}

@Dao
interface GiftLogDao {
    @Query("SELECT * FROM gift_logs")
    fun observe(): Flow<List<GiftLogEntity>>

    @Query("SELECT * FROM gift_logs")
    fun getAll(): List<GiftLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(items: List<GiftLogEntity>)

    @Query("DELETE FROM gift_logs")
    fun clear()
}

@Dao
interface DiaryDao {
    @Query("SELECT * FROM diary_entries ORDER BY createdAtMillis DESC")
    fun observe(): Flow<List<DiaryEntity>>

    @Query("SELECT * FROM diary_entries ORDER BY createdAtMillis DESC")
    fun getAll(): List<DiaryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: DiaryEntity)

    @Query("DELETE FROM diary_entries WHERE id = :id")
    fun delete(id: String)

    @Query("DELETE FROM diary_entries")
    fun clear()
}
