package com.lana.wifecare.data

import java.time.LocalDate
import java.util.UUID

enum class AnniversarySource {
    PROFILE,
    CUSTOM
}

data class DrinkOrder(
    val drinkName: String = "",
    val sugarLevel: String = "",
    val iceLevel: String = "",
    val toppings: String = "",
    val brand: String = "",
    val specialNote: String = ""
) {
    fun toOrderSummary(): String {
        return "Order: $drinkName | Đường: $sugarLevel | Đá: $iceLevel | Topping: $toppings (${brand})"
    }
}

data class BodySizes(
    val shirtDressSize: String = "",
    val shoeSize: String = "",
    val ringSize: String = "",
    val pantsSize: String = "",
    val heightWeight: String = ""
)

data class WifeProfile(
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
    val drinkOrder: DrinkOrder = DrinkOrder(),
    val sizes: BodySizes = BodySizes(),
    val generalNotes: String = ""
) {
    fun hasAnyUserData(): Boolean {
        return fullName.isNotBlank() || nickname.isNotBlank() || birthday.isNotBlank() || weddingDate.isNotBlank() || datingStartDate.isNotBlank() ||
            favoriteFoods.isNotBlank() || dislikesAndAllergies.isNotBlank() || favoriteLipsticks.isNotBlank() || favoritePerfume.isNotBlank() ||
            generalNotes.isNotBlank() || drinkOrder.drinkName.isNotBlank() || drinkOrder.sugarLevel.isNotBlank() || drinkOrder.iceLevel.isNotBlank() ||
            drinkOrder.toppings.isNotBlank() || drinkOrder.brand.isNotBlank() || drinkOrder.specialNote.isNotBlank() || sizes.shirtDressSize.isNotBlank() ||
            sizes.shoeSize.isNotBlank() || sizes.ringSize.isNotBlank() || sizes.pantsSize.isNotBlank() || sizes.heightWeight.isNotBlank()
    }
}

fun WifeProfile.isProfileComplete(): Boolean {
    val hasIdentity = fullName.isNotBlank() || nickname.isNotBlank()
    return hasIdentity && birthday.isNotBlank()
}

fun WifeProfile.displayName(): String = when {
    fullName.isNotBlank() -> fullName
    nickname.isNotBlank() -> nickname
    else -> "vợ yêu"
}

enum class CyclePhaseType {
    MENSTRUAL,
    FOLLICULAR,
    OVULATION,
    LUTEAL_PMS
}

data class CyclePhaseInfo(
    val type: CyclePhaseType,
    val title: String,
    val emoji: String,
    val durationText: String,
    val wifeState: String,
    val husbandAdvice: String,
    val carePriority: String,
    val recommendedFoods: String
)

data class CycleData(
    val lastPeriodDate: String = "",
    val cycleLengthDays: Int = 0,
    val periodDurationDays: Int = 0,
    val currentMood: String = "",
    val notes: String = ""
) {
    fun isComplete(): Boolean = lastPeriodDate.isNotBlank() && cycleLengthDays > 0 && periodDurationDays > 0

    fun progressFor(dayOfCycle: Int): Float {
        if (cycleLengthDays <= 0) return 0f
        val safeDay = dayOfCycle.coerceIn(0, cycleLengthDays)
        val progress = safeDay.toFloat() / cycleLengthDays.toFloat()
        return if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
    }
}

data class DailyCareTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String,
    val isCompleted: Boolean = false,
    val points: Int = 20
)

data class AnniversaryItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val date: String,
    val category: String,
    val reminderDaysBefore: Int = 7,
    val giftIdea: String = "",
    val note: String = "",
    val source: AnniversarySource = AnniversarySource.CUSTOM
)

data class WishlistItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val estimatedPrice: String = "",
    val category: String = "Thời trang",
    val note: String = "",
    val isPurchased: Boolean = false
)

data class GiftRecord(
    val id: String = UUID.randomUUID().toString(),
    val occasion: String,
    val giftName: String,
    val year: String,
    val reaction: String = "Vợ cười tít mắt, rất hạnh phúc"
)

data class RomanticQuote(
    val id: String = UUID.randomUUID().toString(),
    val category: String,
    val message: String
)

data class DateIdea(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val category: String,
    val budget: String = "Vừa phải"
)

data class DiaryEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val entryDate: String,
    val note: String = "",
    val imageBase64: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

