package com.gtech.samplefood.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.di.AppContainer
import com.gtech.samplefood.domain.model.Address
import com.gtech.samplefood.domain.model.Banner
import com.gtech.samplefood.domain.model.Category
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.domain.model.FoodTag
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.Restaurant
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val loading: Boolean = true,
    val customerName: String = "",
    val restaurant: Restaurant? = null,
    val address: Address? = null,
    val activeOrder: Order? = null,
    val banners: List<Banner> = emptyList(),
    val categories: List<Category> = emptyList(),
    val todaysSpecial: List<FoodItem> = emptyList(),
    val popular: List<FoodItem> = emptyList(),
    val bestSellers: List<FoodItem> = emptyList(),
    val recommended: List<FoodItem> = emptyList(),
    val customerFavourites: List<FoodItem> = emptyList(),
)

class HomeViewModel(container: AppContainer) : ViewModel() {
    private val menu = container.menuRepository

    val state: StateFlow<HomeUiState> = combine(
        menu.menu.onStart<List<FoodItem>?> { emit(null) },
        menu.restaurant,
        container.addressRepository.addresses,
        container.orderRepository.orders,
    ) { foods, restaurant, addresses, orders ->
        val base = HomeUiState(
            loading = foods == null,
            customerName = menu.customer.name.substringBefore(' '),
            restaurant = restaurant,
            address = addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull(),
            activeOrder = orders.firstOrNull { it.isActive },
            banners = menu.banners,
            categories = menu.categories,
        )
        if (foods == null) base else {
            fun tagged(tag: FoodTag) = foods.filter { tag in it.tags }.sortedByDescending { it.popularity }
            base.copy(
                todaysSpecial = tagged(FoodTag.TODAYS_SPECIAL),
                popular = tagged(FoodTag.POPULAR),
                bestSellers = tagged(FoodTag.BESTSELLER).take(4),
                recommended = tagged(FoodTag.RECOMMENDED),
                customerFavourites = tagged(FoodTag.CUSTOMER_FAVOURITE),
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
