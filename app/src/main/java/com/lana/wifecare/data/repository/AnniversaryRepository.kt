package com.lana.wifecare.data.repository

import com.lana.wifecare.data.AnniversaryItem
import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.WifeProfile
import kotlinx.coroutines.flow.Flow

class AnniversaryRepository(private val dataManager: DataManager) {
    fun syncWithProfile(profile: WifeProfile): List<AnniversaryItem> = dataManager.syncAnniversariesWithProfile(profile)
    fun addAnniversary(title: String, date: String, category: String, giftIdea: String, note: String): List<AnniversaryItem> =
        dataManager.addAnniversary(title, date, category, giftIdea, note)
    fun deleteAnniversary(id: String): List<AnniversaryItem> = dataManager.deleteAnniversary(id)
    fun calculateDaysUntilNext(dateStr: String): Long = dataManager.calculateDaysUntilNextAnniversary(dateStr)
    fun observeAnniversaries(): Flow<List<AnniversaryItem>> = dataManager.observeAnniversaries()
}
