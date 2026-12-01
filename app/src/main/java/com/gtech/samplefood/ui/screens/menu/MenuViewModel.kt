package com.gtech.samplefood.ui.screens.menu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.domain.model.Category
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.domain.repository.MenuRepository
import com.gtech.samplefood.domain.usecase.MenuFilter
import com.gtech.samplefood.domain.usecase.SortOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class DietFilter(val label: String) { ALL("All"), VEG("Veg"), NON_VEG("Non-veg") }

data class MenuFilters(
    val query: String = "",
    val categoryId: String? = null,
    val diet: DietFilter = DietFilter.ALL,
    val sort: SortOption = SortOption.RECOMMENDED,
) {
    val isFiltered get() = query.isNotBlank() || categoryId != null || diet != DietFilter.ALL || sort != SortOption.RECOMMENDED
}

sealed interface MenuRow {
    data class Header(val category: Category, val count: Int) : MenuRow
    data class Item(val food: FoodItem) : MenuRow
}

data class MenuUiState(
    val loading: Boolean = true,
    val filters: MenuFilters = MenuFilters(),
    val categories: List<Category> = emptyList(),
    val rows: List<MenuRow> = emptyList(),
    val resultCount: Int = 0,
)

class MenuViewModel(private val menu: MenuRepository, savedState: SavedStateHandle) : ViewModel() {

    val startInSearch: Boolean = savedState.get<Boolean>("search") ?: false
    private val filters = MutableStateFlow(
        MenuFilters(categoryId = savedState.get<String>("category")?.takeIf { it.isNotBlank() }),
    )

    val state: StateFlow<MenuUiState> = combine(menu.menu.onStart<List<FoodItem>?> { emit(null) }, filters) { foods, f ->
        if (foods == null) return@combine MenuUiState(loading = true, filters = f, categories = menu.categories)
        val results = filter(foods, f)
        MenuUiState(
            loading = false,
            filters = f,
            categories = menu.categories,
            rows = toRows(results, f),
            resultCount = results.size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuUiState(filters = filters.value, categories = menu.categories))

    fun setQuery(q: String) = filters.update { it.copy(query = q) }
    fun selectCategory(id: String?) = filters.update { it.copy(categoryId = id) }
    fun setDiet(d: DietFilter) = filters.update { it.copy(diet = if (it.diet == d) DietFilter.ALL else d) }
    fun setSort(s: SortOption) = filters.update { it.copy(sort = s) }
    fun clearFilters() = filters.update { MenuFilters() }

    private fun filter(foods: List<FoodItem>, f: MenuFilters): List<FoodItem> = MenuFilter.apply(
        foods = foods,
        query = f.query,
        categoryId = f.categoryId,
        vegOnly = when (f.diet) { DietFilter.ALL -> null; DietFilter.VEG -> true; DietFilter.NON_VEG -> false },
        sort = f.sort,
        categoryName = { id -> menu.category(id)?.name },
    )

    private fun toRows(results: List<FoodItem>, f: MenuFilters): List<MenuRow> {
        val grouped = f.categoryId == null && f.query.isBlank() && f.sort == SortOption.RECOMMENDED
        if (!grouped) return results.map { MenuRow.Item(it) }
        return menu.categories.flatMap { category ->
            val items = results.filter { it.categoryId == category.id }
            if (items.isEmpty()) emptyList() else listOf(MenuRow.Header(category, items.size)) + items.map { MenuRow.Item(it) }
        }
    }
}
