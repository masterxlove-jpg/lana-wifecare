package com.lana.wifecare.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "",
    val nickname: String = "",
    val birthday: String = "",
    val weddingDate: String = "",
    val datingStartDate: String = "",
    val avatarEmoji: String = "👸",
    val favoriteFoods: String = "",
    val dislikesAndAllergies: String = "",
    val favoriteLipsticks: String = "",
    val favoritePerfume: String = "",
    val drinkName: String = "",
    val sugarLevel: String = "",
    val iceLevel: String = "",
    val toppings: String = "",
    val brand: String = "",
    val specialNote: String = "",
    val shirtDressSize: String = "",
    val shoeSize: String = "",
    val ringSize: String = "",
    val pantsSize: String = "",
    val heightWeight: String = "",
    val generalNotes: String = ""
)

@Entity(tableName = "anniversaries")
data class AnniversaryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val date: String,
    val category: String,
    val reminderDaysBefore: Int = 7,
    val giftIdea: String = "",
    val note: String = "",
    val source: String
)

@Entity(tableName = "cycle_entries")
data class CycleEntryEntity(
    @PrimaryKey val id: Int = 1,
    val lastPeriodDate: String = "",
    val cycleLengthDays: Int = 0,
    val periodDurationDays: Int = 0,
    val currentMood: String = "",
    val notes: String = ""
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val isCompleted: Boolean,
    val points: Int
)

@Entity(tableName = "wishlist_items")
data class WishlistEntity(
    @PrimaryKey val id: String,
    val title: String,
    val estimatedPrice: String = "",
    val category: String = "Thời trang",
    val note: String = "",
    val isPurchased: Boolean = false
)

@Entity(tableName = "gift_logs")
data class GiftLogEntity(
    @PrimaryKey val id: String,
    val occasion: String,
    val giftName: String,
    val year: String,
    val reaction: String
)

@Entity(tableName = "diary_entries")
data class DiaryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val entryDate: String,
    val note: String = "",
    val imageBase64: String = "",
    val createdAtMillis: Long
)
