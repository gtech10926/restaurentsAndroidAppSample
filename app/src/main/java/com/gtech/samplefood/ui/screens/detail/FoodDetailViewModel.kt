package com.gtech.samplefood.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.di.AppContainer
import com.gtech.samplefood.domain.model.AddOn
import com.gtech.samplefood.domain.model.CartLine
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.domain.model.SpiceLevel
import com.gtech.samplefood.domain.model.Variant
import com.gtech.samplefood.data.repository.CartRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FoodSelection(
    val variant: Variant?,
    val addOns: Set<AddOn>,
    val spice: SpiceLevel?,
    val quantity: Int = 1,
)

data class FoodDetailUiState(
    val food: FoodItem? = null,
    val categoryName: String = "",
    val selection: FoodSelection = FoodSelection(null, emptySet(), null),
    val isFavourite: Boolean = false,
    val related: List<FoodItem> = emptyList(),
) {
    val unitPrice: Int get() = food?.let { CartLine.unitPriceOf(it, selection.variant, selection.addOns.toList()) } ?: 0
    val total: Int get() = unitPrice * selection.quantity
}

class FoodDetailViewModel(container: AppContainer, savedState: SavedStateHandle) : ViewModel() {
    private val menu = container.menuRepository
    private val cart = container.cartRepository
    private val favourites = container.favouritesRepository

    private val food: FoodItem? = menu.food(savedState.get<String>("foodId").orEmpty())
    private val selection = MutableStateFlow(
        FoodSelection(food?.variants?.firstOrNull(), emptySet(), food?.spiceLevel),
    )

    val state: StateFlow<FoodDetailUiState> = combine(selection, favourites.favouriteIds) { sel, favs ->
        FoodDetailUiState(
            food = food,
            categoryName = food?.let { menu.category(it.categoryId)?.name }.orEmpty(),
            selection = sel,
            isFavourite = food?.id in favs,
            related = food?.let { f -> com.gtech.samplefood.data.mock.MockData.foods.filter { it.categoryId == f.categoryId && it.id != f.id && it.isAvailable } }.orEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FoodDetailUiState(food = food, selection = selection.value))

    fun selectVariant(v: Variant) = selection.update { it.copy(variant = v) }
    fun toggleAddOn(a: AddOn) = selection.update { s -> s.copy(addOns = if (a in s.addOns) s.addOns - a else s.addOns + a) }
    fun selectSpice(level: SpiceLevel) = selection.update { it.copy(spice = level) }
    fun increment() = selection.update { it.copy(quantity = (it.quantity + 1).coerceAtMost(CartRepositoryImpl.MAX_QTY)) }
    fun decrement() = selection.update { it.copy(quantity = (it.quantity - 1).coerceAtLeast(1)) }
    fun toggleFavourite() { food?.let { viewModelScope.launch { favourites.toggle(it.id) } } }

    fun addToCart(onAdded: (String) -> Unit) {
        val f = food ?: return
        if (!f.isAvailable) return
        val s = selection.value
        viewModelScope.launch {
            cart.add(f, s.variant, s.addOns.toList(), s.spice, s.quantity)
            onAdded("${s.quantity} × ${f.name} added to cart")
        }
    }
}
