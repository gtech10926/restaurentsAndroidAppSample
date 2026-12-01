package com.gtech.samplefood.domain.usecase

import com.gtech.samplefood.domain.model.CartLine
import com.gtech.samplefood.domain.model.Coupon
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.domain.model.PriceBreakdown
import com.gtech.samplefood.domain.model.Restaurant
import kotlin.math.roundToInt

/**
 * Pure pricing logic shared by cart, checkout and order creation.
 * Order: subtotal → coupon discount → GST on discounted amount → delivery fee.
 */
object PriceCalculator {

    fun calculate(
        lines: List<CartLine>,
        coupon: Coupon?,
        orderType: OrderType,
        restaurant: Restaurant,
    ): PriceBreakdown {
        val subtotal = lines.sumOf { it.lineTotal }
        val itemCount = lines.sumOf { it.quantity }
        if (subtotal == 0) return PriceBreakdown.Empty

        val couponCheck = coupon?.let { CouponValidator.validate(it, subtotal) }
        val discount = if (couponCheck is CouponResult.Valid) couponCheck.discount else 0
        val couponMessage = (couponCheck as? CouponResult.Invalid)?.message

        val taxable = subtotal - discount
        val tax = (taxable * restaurant.taxRatePercent / 100.0).roundToInt()
        val deliveryFee = when {
            orderType == OrderType.PICKUP -> 0
            subtotal >= restaurant.freeDeliveryAbove -> 0
            else -> restaurant.deliveryFee
        }
        return PriceBreakdown(
            itemCount = itemCount,
            subtotal = subtotal,
            discount = discount,
            tax = tax,
            deliveryFee = deliveryFee,
            total = taxable + tax + deliveryFee,
            appliedCoupon = coupon,
            couponMessage = couponMessage,
        )
    }
}

sealed interface CouponResult {
    data class Valid(val coupon: Coupon, val discount: Int) : CouponResult
    data class Invalid(val message: String) : CouponResult
}

object CouponValidator {
    fun validate(coupon: Coupon, subtotal: Int): CouponResult = when {
        !coupon.isActive -> CouponResult.Invalid("${coupon.code} has expired")
        subtotal < coupon.minOrderValue ->
            CouponResult.Invalid("Add ₹${coupon.minOrderValue - subtotal} more to use ${coupon.code}")
        else -> {
            val raw = (subtotal * coupon.discountPercent / 100.0).roundToInt()
            CouponResult.Valid(coupon, minOf(raw, coupon.maxDiscount))
        }
    }
}
