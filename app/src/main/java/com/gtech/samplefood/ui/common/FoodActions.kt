package com.gtech.samplefood.ui.common

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.compositionLocalOf
import com.gtech.samplefood.domain.model.FoodItem

/** Callbacks every food card needs, provided once at the root. */
data class FoodActions(
    val favouriteIds: Set<String> = emptySet(),
    val open: (FoodItem) -> Unit = {},
    val add: (FoodItem) -> Unit = {},
    val toggleFavourite: (FoodItem) -> Unit = {},
) {
    fun isFavourite(food: FoodItem) = food.id in favouriteIds
}

val LocalFoodActions = compositionLocalOf { FoodActions() }
val LocalSnackbar = staticCompositionLocalOf { SnackbarHostState() }

/** The single activity-scoped [ShopViewModel], provided at the root. */
val LocalShop = staticCompositionLocalOf<ShopViewModel> { error("ShopViewModel not provided") }
