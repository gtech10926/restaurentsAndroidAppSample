package com.gtech.samplefood.data.repository

import com.gtech.samplefood.data.local.DemoPreferences
import com.gtech.samplefood.data.mock.MockData
import com.gtech.samplefood.domain.model.Category
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.domain.model.Restaurant
import com.gtech.samplefood.domain.repository.MenuRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Serves the central [MockData] menu. No network calls are made. */
class MenuRepositoryImpl(
    private val prefs: DemoPreferences,
    scope: CoroutineScope,
) : MenuRepository {

    @Volatile private var loadedOnce = false
    private val foodsById = MockData.foods.associateBy { it.id }

    override val menu: Flow<List<FoodItem>> = flow {
        if (!loadedOnce) {
            delay(SIMULATED_LOAD_MS) // lets the UI show loading skeletons like a real app
            loadedOnce = true
        }
        emit(MockData.foods)
    }

    override val categories: List<Category> = MockData.categories.sortedBy { it.displayOrder }
    override val banners = MockData.banners
    override val coupons = MockData.coupons
    override val customer = MockData.customer

    override val restaurant: StateFlow<Restaurant> = prefs.restaurantOpen
        .map { MockData.restaurant.copy(isOpen = it) }
        .stateIn(scope, SharingStarted.Eagerly, MockData.restaurant)

    override fun food(id: String) = foodsById[id]
    override fun category(id: String) = categories.firstOrNull { it.id == id }
    override fun coupon(code: String) = coupons.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }

    override suspend fun setRestaurantOpen(open: Boolean) = prefs.setRestaurantOpen(open)

    private companion object {
        const val SIMULATED_LOAD_MS = 800L
    }
}
