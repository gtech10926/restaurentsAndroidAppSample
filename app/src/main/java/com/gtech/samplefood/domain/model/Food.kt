package com.gtech.samplefood.domain.model

import androidx.annotation.DrawableRes

enum class FoodType { VEG, NON_VEG }

enum class SpiceLevel(val label: String) { MILD("Mild"), MEDIUM("Medium"), HOT("Hot") }

enum class FoodTag { POPULAR, BESTSELLER, TODAYS_SPECIAL, RECOMMENDED, CUSTOMER_FAVOURITE }

data class Variant(val id: String, val name: String, val priceDelta: Int = 0, val description: String = "")

data class AddOn(val id: String, val name: String, val price: Int)

data class Category(
    val id: String,
    val name: String,
    @DrawableRes val imageRes: Int,
    val displayOrder: Int,
)

data class FoodItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val categoryId: String,
    @DrawableRes val imageRes: Int,
    val type: FoodType,
    val rating: Double,
    val ratingCount: Int,
    val prepTimeMinutes: Int,
    val isAvailable: Boolean = true,
    val ingredients: List<String>,
    /** Default spice level, or null if spice does not apply (e.g. desserts). */
    val spiceLevel: SpiceLevel? = null,
    val portion: String,
    val variants: List<Variant> = emptyList(),
    val addOns: List<AddOn> = emptyList(),
    val tags: Set<FoodTag> = emptySet(),
    /** Number of demo orders, used for popularity sorting. */
    val popularity: Int,
) {
    val isVeg: Boolean get() = type == FoodType.VEG
    val hasCustomisation: Boolean get() = variants.size > 1 || addOns.isNotEmpty() || spiceLevel != null
}

data class Banner(
    val id: String,
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val couponCode: String?,
    @DrawableRes val imageRes: Int,
    val targetCategoryId: String? = null,
)
