package com.gtech.samplefood.ui.screens.favourites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.ui.components.countLabel
import com.gtech.samplefood.di.AppContainer
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.ui.common.LocalFoodActions
import com.gtech.samplefood.ui.common.LocalSnackbar
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.EmptyState
import com.gtech.samplefood.ui.components.FoodGridCard
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavouritesUiState(val loaded: Boolean = false, val foods: List<FoodItem> = emptyList())

class FavouritesViewModel(private val container: AppContainer) : ViewModel() {
    val state: StateFlow<FavouritesUiState> = combine(container.menuRepository.menu, container.favouritesRepository.favouriteIds) { foods, ids ->
        FavouritesUiState(true, foods.filter { it.id in ids })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavouritesUiState())

    fun addAllToCart(onDone: (Int) -> Unit) {
        viewModelScope.launch {
            val available = state.value.foods.filter { it.isAvailable }
            available.forEach { container.cartRepository.add(it, it.variants.firstOrNull(), emptyList(), it.spiceLevel, 1) }
            onDone(available.size)
        }
    }
}

@Composable
fun FavouritesScreen(onBrowse: () -> Unit) {
    val vm = appViewModel { c, _ -> FavouritesViewModel(c) }
    val state by vm.state.collectAsStateWithLifecycle()
    val actions = LocalFoodActions.current
    val snackbar = LocalSnackbar.current
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.statusBarsPadding().padding(start = Dimens.ScreenPadding, end = Dimens.SpaceS, top = Dimens.SpaceS), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Favourites", style = MaterialTheme.typography.headlineLarge, color = BrandColors.Primary)
                Text(
                    if (state.foods.isEmpty()) "Dishes you love, all in one place" else countLabel(state.foods.size, "saved dish", "saved dishes"),
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandColors.TextMuted,
                )
            }
            if (state.foods.any { it.isAvailable }) {
                TextButton(onClick = { vm.addAllToCart { n -> scope.launch { snackbar.showSnackbar("${countLabel(n, "favourite")} added to cart") } } }) {
                    Icon(Icons.Rounded.AddShoppingCart, null, tint = BrandColors.AccentDark)
                    Text(" Add all", color = BrandColors.AccentDark, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        if (state.loaded && state.foods.isEmpty()) {
            EmptyState(
                Icons.Rounded.FavoriteBorder,
                "No favourites yet",
                "Tap the heart on any dish to save it here for quick reordering.",
                Modifier.padding(top = 40.dp),
                actionLabel = "Explore Menu",
                onAction = onBrowse,
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(160.dp),
                contentPadding = PaddingValues(Dimens.ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
            ) {
                items(state.foods, key = { it.id }) { food ->
                    FoodGridCard(
                        food, isFavourite = true,
                        onClick = { actions.open(food) }, onAdd = { actions.add(food) }, onToggleFavourite = { actions.toggleFavourite(food) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}
