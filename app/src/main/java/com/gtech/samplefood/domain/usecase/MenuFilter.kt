package com.gtech.samplefood.domain.usecase

import com.gtech.samplefood.domain.model.FoodItem

enum class SortOption(val label: String) {
    RECOMMENDED("Recommended"),
    POPULARITY("Popularity"),
    RATING("Rating"),
    PRICE_LOW("Price: low to high"),
    PRICE_HIGH("Price: high to low"),
}

/** Pure search / filter / sort logic for the menu. */
object MenuFilter {
    fun apply(
        foods: List<FoodItem>,
        query: String = "",
        categoryId: String? = null,
        /** null = all, true = veg only, false = non-veg only */
        vegOnly: Boolean? = null,
        sort: SortOption = SortOption.RECOMMENDED,
        categoryName: (String) -> String? = { null },
    ): List<FoodItem> {
        val q = query.trim().lowercase()
        val filtered = foods.filter { food ->
            (categoryId == null || food.categoryId == categoryId) &&
                (vegOnly == null || food.isVeg == vegOnly) &&
                (q.isEmpty() || matches(food, q, categoryName))
        }
        val sorted = when (sort) {
            SortOption.RECOMMENDED -> filtered
            SortOption.POPULARITY -> filtered.sortedByDescending { it.popularity }
            SortOption.RATING -> filtered.sortedByDescending { it.rating }
            SortOption.PRICE_LOW -> filtered.sortedBy { it.price }
            SortOption.PRICE_HIGH -> filtered.sortedByDescending { it.price }
        }
        // Available dishes first; sold-out dishes stay visible at the end.
        return sorted.sortedBy { !it.isAvailable }
    }

    private fun matches(food: FoodItem, q: String, categoryName: (String) -> String?): Boolean =
        food.name.lowercase().contains(q) ||
            food.description.lowercase().contains(q) ||
            categoryName(food.categoryId)?.lowercase()?.contains(q) == true ||
            food.ingredients.any { it.lowercase().contains(q) }
}
