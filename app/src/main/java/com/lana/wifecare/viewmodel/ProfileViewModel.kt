package com.lana.wifecare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lana.wifecare.data.DataManager
import com.lana.wifecare.data.WishlistItem
import com.lana.wifecare.data.repository.WishlistRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val wishlistRepo = WishlistRepository(DataManager(application))

    private val _wishlist = MutableStateFlow<List<WishlistItem>>(emptyList())
    val wishlist: StateFlow<List<WishlistItem>> = _wishlist.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            _wishlist.value = wishlistRepo.getWishlist()
        }
    }

    fun addWishlistItem(title: String, estimatedPrice: String, category: String, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _wishlist.value = wishlistRepo.addWishlistItem(title, estimatedPrice, category, note)
        }
    }

    fun toggleWishlistItem(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _wishlist.value = wishlistRepo.toggleWishlistItem(id)
        }
    }

    fun deleteWishlistItem(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _wishlist.value = wishlistRepo.deleteWishlistItem(id)
        }
    }
}
