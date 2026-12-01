package com.gtech.samplefood.domain.usecase

import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.SpiceLevel
import com.gtech.samplefood.domain.repository.CartRepository
import com.gtech.samplefood.domain.repository.MenuRepository

data class ReorderResult(val added: Int, val unavailable: List<String>)

/** Adds every still-available item of a past order back to the cart with the same customisation. */
class ReorderUseCase(private val menu: MenuRepository, private val cart: CartRepository) {
    suspend operator fun invoke(order: Order): ReorderResult {
        var added = 0
        val unavailable = mutableListOf<String>()
        order.items.forEach { item ->
            val food = menu.food(item.foodId)
            if (food == null || !food.isAvailable) {
                unavailable += item.name
                return@forEach
            }
            cart.add(
                food = food,
                variant = food.variants.firstOrNull { it.id == item.variantId } ?: food.variants.firstOrNull(),
                addOns = food.addOns.filter { it.id in item.addOnIds },
                spice = item.spiceLevel?.let { runCatching { SpiceLevel.valueOf(it) }.getOrNull() } ?: food.spiceLevel,
                quantity = item.quantity,
            )
            added += item.quantity
        }
        return ReorderResult(added, unavailable)
    }
}
