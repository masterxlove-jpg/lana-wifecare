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
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class WishlistUiState(
    val items: List<WishlistItem> = emptyList()
)

class WishlistViewModel(application: Application) : AndroidViewModel(application) {
    private val wishlistRepo = WishlistRepository(DataManager(application))

    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState: StateFlow<WishlistUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            wishlistRepo.observeWishlist()
                .distinctUntilChanged()
                .collect { items -> _uiState.value = WishlistUiState(items) }
        }
    }

    fun addWishlistItem(title: String, estimatedPrice: String, category: String, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            wishlistRepo.addWishlistItem(title, estimatedPrice, category, note)
        }
    }

    fun toggleWishlistItem(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            wishlistRepo.toggleWishlistItem(id)
        }
    }

    fun deleteWishlistItem(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            wishlistRepo.deleteWishlistItem(id)
        }
    }
}
