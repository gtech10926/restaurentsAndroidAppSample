package com.gtech.samplefood.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.di.AppContainer
import com.gtech.samplefood.domain.model.FoodItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartSummary(val count: Int = 0, val subtotal: Int = 0)

/**
 * Activity-scoped state shared by every screen: cart badge, favourites,
 * unread notifications and quick "ADD" actions from food cards.
 */
class ShopViewModel(container: AppContainer) : ViewModel() {
    private val cart = container.cartRepository
    private val favourites = container.favouritesRepository

    val cartSummary: StateFlow<CartSummary> = cart.lines
        .map { lines -> CartSummary(lines.sumOf { it.quantity }, lines.sumOf { it.lineTotal }) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, CartSummary())

    val favouriteIds: StateFlow<Set<String>> = favourites.favouriteIds
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val unreadNotifications: StateFlow<Int> = container.notificationRepository.unreadCount
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    /** Adds the default configuration (first size, no add-ons, standard spice). */
    fun quickAdd(food: FoodItem) {
        if (!food.isAvailable) return
        viewModelScope.launch { cart.add(food, food.variants.firstOrNull(), emptyList(), food.spiceLevel, 1) }
    }

    fun toggleFavourite(foodId: String) {
        viewModelScope.launch { favourites.toggle(foodId) }
    }
}
