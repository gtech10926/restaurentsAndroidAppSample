package com.gtech.samplefood.ui.screens.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtech.samplefood.ui.components.countLabel
import com.gtech.samplefood.data.mock.MockData
import com.gtech.samplefood.domain.model.Category
import com.gtech.samplefood.domain.usecase.SortOption
import com.gtech.samplefood.ui.common.LocalFoodActions
import com.gtech.samplefood.ui.common.LocalShop
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.EmptyState
import com.gtech.samplefood.ui.components.FoodListCard
import com.gtech.samplefood.ui.components.FoodListCardSkeleton
import com.gtech.samplefood.ui.components.VegIndicator
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens

@Composable
fun MenuScreen(onCart: () -> Unit) {
    val vm = appViewModel { c, s -> MenuViewModel(c.menuRepository, s) }
    val state by vm.state.collectAsStateWithLifecycle()
    val cartCount by LocalShop.current.cartSummary.collectAsStateWithLifecycle()
    val actions = LocalFoodActions.current
    val gridState = rememberLazyGridState()
    val focus = LocalFocusManager.current

    LaunchedEffect(state.filters) { if (gridState.firstVisibleItemIndex > 0) gridState.scrollToItem(0) }

    Column(Modifier.fillMaxSize()) {
        MenuTopBar(cartCount.count, onCart)
        SearchBox(state.filters.query, vm.startInSearch, vm::setQuery) { focus.clearFocus() }
        CategoryTabs(state.categories, state.filters.categoryId, vm::selectCategory)
        FilterRow(state.filters, state.resultCount, state.loading, vm::setDiet, vm::setSort)

        when {
            state.loading -> Column(
                Modifier.padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceS),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
            ) { repeat(4) { FoodListCardSkeleton(Modifier.fillMaxWidth()) } }

            state.rows.isEmpty() -> EmptyState(
                Icons.Rounded.SearchOff,
                title = "No dishes found",
                message = if (state.filters.query.isNotBlank()) "We couldn't find anything for \"${state.filters.query}\". Try another dish or category." else "No dishes match these filters.",
                actionLabel = "Clear filters",
                onAction = vm::clearFilters,
                modifier = Modifier.padding(top = Dimens.SpaceXXL),
            )

            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 340.dp),
                state = gridState,
                contentPadding = PaddingValues(start = Dimens.ScreenPadding, end = Dimens.ScreenPadding, top = Dimens.SpaceS, bottom = Dimens.SpaceXXXL),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(
                    state.rows,
                    key = { row -> if (row is MenuRow.Header) "h_${row.category.id}" else "f_${(row as MenuRow.Item).food.id}" },
                    span = { row -> if (row is MenuRow.Header) GridItemSpan(maxLineSpan) else GridItemSpan(1) },
                ) { row ->
                    when (row) {
                        is MenuRow.Header -> Row(Modifier.padding(top = Dimens.SpaceM), verticalAlignment = Alignment.Bottom) {
                            Text(row.category.name, style = MaterialTheme.typography.headlineSmall)
                            Text("  ${countLabel(row.count, "item")}", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted, modifier = Modifier.padding(bottom = 3.dp))
                        }
                        is MenuRow.Item -> FoodListCard(
                            row.food, actions.isFavourite(row.food),
                            onClick = { actions.open(row.food) }, onAdd = { actions.add(row.food) },
                            onToggleFavourite = { actions.toggleFavourite(row.food) },
                            categoryName = state.categories.firstOrNull { it.id == row.food.categoryId }?.name
                                ?.takeIf { state.filters.categoryId == null && state.rows.none { it is MenuRow.Header } },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuTopBar(cartCount: Int, onCart: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = Dimens.ScreenPadding, end = Dimens.SpaceS, top = Dimens.SpaceS),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Our Menu", style = MaterialTheme.typography.headlineLarge, color = BrandColors.Primary)
            Text("${MockData.foods.size} dishes, cooked fresh to order", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
        }
        IconButton(onClick = onCart) {
            BadgedBox(badge = { if (cartCount > 0) Badge(containerColor = BrandColors.Accent, contentColor = BrandColors.TextDark) { Text("$cartCount") } }) {
                Icon(Icons.Rounded.ShoppingBag, "Cart, $cartCount items", tint = BrandColors.Primary)
            }
        }
    }
}

@Composable
private fun SearchBox(query: String, autoFocus: Boolean, onQuery: (String) -> Unit, onDone: () -> Unit) {
    val focusRequester = remember { FocusRequester() }
    var focusedOnce by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (autoFocus && !focusedOnce) { focusRequester.requestFocus(); focusedOnce = true }
    }
    Column(Modifier.padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceM)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            placeholder = { Text("Search dishes or ingredients", maxLines = 1) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = BrandColors.Primary) },
            trailingIcon = {
                if (query.isNotEmpty()) IconButton(onClick = { onQuery("") }) { Icon(Icons.Rounded.Close, "Clear search") }
            },
            singleLine = true,
            shape = RoundedCornerShape(Dimens.RadiusM),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onDone() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = BrandColors.Surface,
                unfocusedContainerColor = BrandColors.Surface,
                focusedBorderColor = BrandColors.Primary,
                unfocusedBorderColor = BrandColors.Divider,
            ),
        )
        if (autoFocus && query.isEmpty()) {
            LazyRow(Modifier.padding(top = Dimens.SpaceS), horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS)) {
                item { Text("Try:", style = MaterialTheme.typography.labelMedium, color = BrandColors.TextMuted, modifier = Modifier.padding(top = 8.dp)) }
                items(MockData.searchSuggestions) { suggestion ->
                    FilterChip(
                        selected = false, onClick = { onQuery(suggestion) },
                        label = { Text(suggestion, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(50),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTabs(categories: List<Category>, selected: String?, onSelect: (String?) -> Unit) {
    val all = listOf<Category?>(null) + categories
    LazyRow(contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding), horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS)) {
        items(all, key = { it?.id ?: "all" }) { category ->
            val isSelected = category?.id == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(category?.id) },
                label = { Text(category?.name ?: "All", style = MaterialTheme.typography.labelLarge) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = BrandColors.Surface,
                    selectedContainerColor = BrandColors.Primary,
                    selectedLabelColor = BrandColors.Surface,
                    labelColor = BrandColors.TextDark,
                ),
                border = FilterChipDefaults.filterChipBorder(true, isSelected, borderColor = BrandColors.Divider, selectedBorderColor = BrandColors.Primary),
                modifier = Modifier.height(40.dp),
            )
        }
    }
}

@Composable
private fun FilterRow(filters: MenuFilters, count: Int, loading: Boolean, onDiet: (DietFilter) -> Unit, onSort: (SortOption) -> Unit) {
    var sortOpen by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceS),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS),
    ) {
        DietChip(DietFilter.VEG, filters.diet == DietFilter.VEG) { onDiet(DietFilter.VEG) }
        DietChip(DietFilter.NON_VEG, filters.diet == DietFilter.NON_VEG) { onDiet(DietFilter.NON_VEG) }
        Box {
            FilterChip(
                selected = filters.sort != SortOption.RECOMMENDED,
                onClick = { sortOpen = true },
                label = { Text(if (filters.sort == SortOption.RECOMMENDED) "Sort" else filters.sort.label, style = MaterialTheme.typography.labelMedium, maxLines = 1) },
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Sort, null, Modifier.size(16.dp)) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(containerColor = BrandColors.Surface, selectedContainerColor = BrandColors.AccentTint),
            )
            DropdownMenu(sortOpen, onDismissRequest = { sortOpen = false }, containerColor = BrandColors.Surface) {
                SortOption.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label, style = MaterialTheme.typography.bodyMedium) },
                        trailingIcon = { if (option == filters.sort) Icon(Icons.Rounded.Check, null, tint = BrandColors.Primary) },
                        onClick = { onSort(option); sortOpen = false },
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        if (!loading) Text(countLabel(count, "dish", "dishes"), style = MaterialTheme.typography.labelMedium, color = BrandColors.TextMuted, maxLines = 1)
    }
}

@Composable
private fun DietChip(diet: DietFilter, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(diet.label, style = MaterialTheme.typography.labelMedium) },
        leadingIcon = { VegIndicator(diet == DietFilter.VEG, size = 13.dp) },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = BrandColors.Surface,
            selectedContainerColor = if (diet == DietFilter.VEG) BrandColors.SuccessTint else BrandColors.ErrorTint,
        ),
    )
}
