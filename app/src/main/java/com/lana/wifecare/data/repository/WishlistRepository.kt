package com.lana.wifecare.data.repository

import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.GiftRecord
import com.lana.wifecare.data.WishlistItem
import kotlinx.coroutines.flow.Flow

class WishlistRepository(private val dataManager: DataManager) {
    fun getWishlist(): List<WishlistItem> = dataManager.getWishlist()
    fun addWishlistItem(title: String, estimatedPrice: String, category: String, note: String): List<WishlistItem> =
        dataManager.addWishlistItem(title, estimatedPrice, category, note)
    fun toggleWishlistItem(id: String): List<WishlistItem> = dataManager.toggleWishlistItem(id)
    fun deleteWishlistItem(id: String): List<WishlistItem> = dataManager.deleteWishlistItem(id)
    fun observeWishlist(): Flow<List<WishlistItem>> = dataManager.observeWishlist()
}

class GiftRepository(private val dataManager: DataManager) {
    fun getGiftRecords(): List<GiftRecord> = dataManager.getGiftRecords()
    fun addGiftRecord(occasion: String, giftName: String, year: String, reaction: String): List<GiftRecord> =
        dataManager.addGiftRecord(occasion, giftName, year, reaction)
    fun observeGiftRecords(): Flow<List<GiftRecord>> = dataManager.observeGiftRecords()
}
