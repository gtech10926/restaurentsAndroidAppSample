package com.gtech.samplefood.domain.model

data class CartLine(
    val id: Long,
    val food: FoodItem,
    val variant: Variant?,
    val addOns: List<AddOn>,
    val spiceLevel: SpiceLevel?,
    val quantity: Int,
) {
    val unitPrice: Int get() = unitPriceOf(food, variant, addOns)
    val lineTotal: Int get() = unitPrice * quantity
    val customisationSummary: String
        get() = buildList {
            variant?.takeIf { food.variants.size > 1 }?.let { add(it.name) }
            addAll(addOns.map { it.name })
            spiceLevel?.let { add("${it.label} spice") }
        }.joinToString(" • ")

    companion object {
        fun unitPriceOf(food: FoodItem, variant: Variant?, addOns: List<AddOn>): Int =
            food.price + (variant?.priceDelta ?: 0) + addOns.sumOf { it.price }
    }
}

data class PriceBreakdown(
    val itemCount: Int,
    val subtotal: Int,
    val discount: Int,
    val tax: Int,
    val deliveryFee: Int,
    val total: Int,
    val appliedCoupon: Coupon?,
    /** Present when a coupon is applied but not currently usable (e.g. below minimum order). */
    val couponMessage: String?,
) {
    val savedOnDelivery: Boolean get() = deliveryFee == 0
    companion object {
        val Empty = PriceBreakdown(0, 0, 0, 0, 0, 0, null, null)
    }
}
