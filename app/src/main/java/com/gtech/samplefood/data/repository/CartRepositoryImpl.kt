package com.gtech.samplefood.data.repository

import com.gtech.samplefood.data.local.CartDao
import com.gtech.samplefood.data.local.CartItemEntity
import com.gtech.samplefood.data.local.DemoPreferences
import com.gtech.samplefood.domain.model.AddOn
import com.gtech.samplefood.domain.model.CartLine
import com.gtech.samplefood.domain.model.Coupon
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.domain.model.SpiceLevel
import com.gtech.samplefood.domain.model.Variant
import com.gtech.samplefood.domain.repository.CartRepository
import com.gtech.samplefood.domain.repository.MenuRepository
import com.gtech.samplefood.domain.usecase.CouponResult
import com.gtech.samplefood.domain.usecase.CouponValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CartRepositoryImpl(
    private val dao: CartDao,
    private val menu: MenuRepository,
    private val prefs: DemoPreferences,
) : CartRepository {

    override val lines: Flow<List<CartLine>> = dao.observeAll().map { entities ->
        entities.mapNotNull { it.toLine() }
    }

    override val appliedCoupon: Flow<Coupon?> = prefs.appliedCoupon.map { code -> code?.let(menu::coupon) }

    override suspend fun add(food: FoodItem, variant: Variant?, addOns: List<AddOn>, spice: SpiceLevel?, quantity: Int) {
        val addOnKey = addOns.map { it.id }.sorted().joinToString(",")
        val existing = dao.findMatching(food.id, variant?.id, addOnKey, spice?.name)
        if (existing != null) {
            dao.updateQuantity(existing.id, (existing.quantity + quantity).coerceAtMost(MAX_QTY))
        } else {
            dao.insert(
                CartItemEntity(
                    foodId = food.id, variantId = variant?.id, addOnIds = addOnKey,
                    spiceLevel = spice?.name, quantity = quantity.coerceIn(1, MAX_QTY), addedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    override suspend fun updateQuantity(lineId: Long, quantity: Int) {
        if (quantity <= 0) dao.delete(lineId) else dao.updateQuantity(lineId, quantity.coerceAtMost(MAX_QTY))
    }

    override suspend fun remove(lineId: Long) = dao.delete(lineId)

    override suspend fun clear() {
        dao.clear()
        prefs.setAppliedCoupon(null)
    }

    override suspend fun applyCoupon(code: String, subtotal: Int): CouponResult {
        if (code.isBlank()) return CouponResult.Invalid("Enter a coupon code")
        val coupon = menu.coupon(code) ?: return CouponResult.Invalid("\"${code.trim().uppercase()}\" is not a valid coupon")
        val result = CouponValidator.validate(coupon, subtotal)
        if (result is CouponResult.Valid) prefs.setAppliedCoupon(coupon.code)
        return result
    }

    override suspend fun removeCoupon() = prefs.setAppliedCoupon(null)

    private fun CartItemEntity.toLine(): CartLine? {
        val food = menu.food(foodId) ?: return null
        val ids = addOnIds.split(",").filter { it.isNotBlank() }.toSet()
        return CartLine(
            id = id,
            food = food,
            variant = food.variants.firstOrNull { it.id == variantId },
            addOns = food.addOns.filter { it.id in ids },
            spiceLevel = spiceLevel?.let { runCatching { SpiceLevel.valueOf(it) }.getOrNull() },
            quantity = quantity,
        )
    }

    companion object {
        const val MAX_QTY = 20
    }
}
