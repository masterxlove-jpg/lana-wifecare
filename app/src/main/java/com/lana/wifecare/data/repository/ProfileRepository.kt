package com.lana.wifecare.data.repository

import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.WifeProfile
import kotlinx.coroutines.flow.Flow

class ProfileRepository(private val dataManager: DataManager) {
    fun getProfile(): WifeProfile = dataManager.getProfile()
    fun saveProfile(profile: WifeProfile) = dataManager.saveProfile(profile)
    fun calculateDaysTogether(startDateStr: String): Long = dataManager.calculateDaysTogether(startDateStr)
    fun observeProfile(): Flow<WifeProfile> = dataManager.observeProfile()
}
