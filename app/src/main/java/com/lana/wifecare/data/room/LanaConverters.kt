package com.lana.wifecare.data.room

import com.lana.wifecare.data.AnniversaryItem
import com.lana.wifecare.data.AnniversarySource
import com.lana.wifecare.data.BodySizes
import com.lana.wifecare.data.CycleData
import com.lana.wifecare.data.DailyCareTask
import com.lana.wifecare.data.DrinkOrder
import com.lana.wifecare.data.GiftRecord
import com.lana.wifecare.data.WishlistItem
import com.lana.wifecare.data.WifeProfile
import com.lana.wifecare.data.DiaryEntry

fun WifeProfile.toEntity(): ProfileEntity = ProfileEntity(
    fullName = fullName ?: "",
    nickname = nickname ?: "",
    birthday = birthday ?: "",
    weddingDate = weddingDate ?: "",
    datingStartDate = datingStartDate ?: "",
    avatarEmoji = avatarEmoji ?: "👸",
    favoriteFoods = favoriteFoods ?: "",
    dislikesAndAllergies = dislikesAndAllergies ?: "",
    favoriteLipsticks = favoriteLipsticks ?: "",
    favoritePerfume = favoritePerfume ?: "",
    drinkName = drinkOrder?.drinkName ?: "",
    sugarLevel = drinkOrder?.sugarLevel ?: "",
    iceLevel = drinkOrder?.iceLevel ?: "",
    toppings = drinkOrder?.toppings ?: "",
    brand = drinkOrder?.brand ?: "",
    specialNote = drinkOrder?.specialNote ?: "",
    shirtDressSize = sizes?.shirtDressSize ?: "",
    shoeSize = sizes?.shoeSize ?: "",
    ringSize = sizes?.ringSize ?: "",
    pantsSize = sizes?.pantsSize ?: "",
    heightWeight = sizes?.heightWeight ?: "",
    generalNotes = generalNotes ?: ""
)

fun ProfileEntity.toProfile(): WifeProfile = WifeProfile(
    fullName = fullName,
    nickname = nickname,
    birthday = birthday,
    weddingDate = weddingDate,
    datingStartDate = datingStartDate,
    avatarEmoji = avatarEmoji.ifBlank { "👸" },
    favoriteFoods = favoriteFoods,
    dislikesAndAllergies = dislikesAndAllergies,
    favoriteLipsticks = favoriteLipsticks,
    favoritePerfume = favoritePerfume,
    drinkOrder = DrinkOrder(drinkName, sugarLevel, iceLevel, toppings, brand, specialNote),
    sizes = BodySizes(shirtDressSize, shoeSize, ringSize, pantsSize, heightWeight),
    generalNotes = generalNotes
)

fun AnniversaryItem.toEntity(): AnniversaryEntity = AnniversaryEntity(
    id = id,
    title = title,
    date = date,
    category = category,
    reminderDaysBefore = reminderDaysBefore,
    giftIdea = giftIdea,
    note = note,
    source = source.name
)

fun AnniversaryEntity.toItem(): AnniversaryItem = AnniversaryItem(
    id = id,
    title = title,
    date = date,
    category = category,
    reminderDaysBefore = reminderDaysBefore,
    giftIdea = giftIdea,
    note = note,
    source = if (source == AnniversarySource.PROFILE.name) AnniversarySource.PROFILE else AnniversarySource.CUSTOM
)

fun CycleData.toEntity(): CycleEntryEntity = CycleEntryEntity(
    lastPeriodDate = lastPeriodDate,
    cycleLengthDays = cycleLengthDays,
    periodDurationDays = periodDurationDays,
    currentMood = currentMood,
    notes = notes
)

fun CycleEntryEntity.toCycleData(): CycleData = CycleData(lastPeriodDate, cycleLengthDays, periodDurationDays, currentMood, notes)
fun DailyCareTask.toEntity(): TaskEntity = TaskEntity(id, title, category, isCompleted, points)
fun TaskEntity.toTask(): DailyCareTask = DailyCareTask(id, title, category, isCompleted, points)
fun WishlistItem.toEntity(): WishlistEntity = WishlistEntity(id, title, estimatedPrice, category, note, isPurchased)
fun WishlistEntity.toItem(): WishlistItem = WishlistItem(id, title, estimatedPrice, category, note, isPurchased)
fun GiftRecord.toEntity(): GiftLogEntity = GiftLogEntity(id, occasion, giftName, year, reaction)
fun GiftLogEntity.toRecord(): GiftRecord = GiftRecord(id, occasion, giftName, year, reaction)
fun DiaryEntry.toEntity(): DiaryEntity = DiaryEntity(id, title, entryDate, note, imageBase64, createdAtMillis)
fun DiaryEntity.toEntry(): DiaryEntry = DiaryEntry(id, title, entryDate, note, imageBase64, createdAtMillis)
