package com.gtech.samplefood

import com.gtech.samplefood.data.mock.MockData
import com.gtech.samplefood.domain.model.CartLine
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.domain.usecase.CouponResult
import com.gtech.samplefood.domain.usecase.CouponValidator
import com.gtech.samplefood.domain.usecase.PriceCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PricingTest {
    private val restaurant = MockData.restaurant
    private fun food(id: String) = MockData.foods.first { it.id == id }
    private fun coupon(code: String) = MockData.coupons.first { it.code == code }
    private fun line(id: String, qty: Int, variant: String? = null, addOns: List<String> = emptyList(), lineId: Long = 1): CartLine {
        val f = food(id)
        return CartLine(lineId, f, f.variants.firstOrNull { it.id == variant } ?: f.variants.firstOrNull(), f.addOns.filter { it.id in addOns }, f.spiceLevel, qty)
    }

    @Test fun unitPriceIncludesVariantAndAddOns() {
        // Paneer Tikka ₹249 + 8 pieces (+₹80) + extra cheese (₹40) + mint chutney (₹20)
        val l = line("paneer_tikka", 2, "p8", listOf("cheese", "chutney"))
        assertEquals(389, l.unitPrice)
        assertEquals(778, l.lineTotal)
    }

    @Test fun deliveryOrderBelowFreeThresholdPaysFeeAndTax() {
        val b = PriceCalculator.calculate(listOf(line("butter_chicken", 1)), null, OrderType.DELIVERY, restaurant)
        assertEquals(329, b.subtotal)
        assertEquals(0, b.discount)
        assertEquals(16, b.tax) // 5% of 329 = 16.45 → 16
        assertEquals(40, b.deliveryFee)
        assertEquals(329 + 16 + 40, b.total)
    }

    @Test fun pickupHasNoDeliveryFee() {
        val b = PriceCalculator.calculate(listOf(line("butter_chicken", 1)), null, OrderType.PICKUP, restaurant)
        assertEquals(0, b.deliveryFee)
        assertEquals(345, b.total)
    }

    @Test fun freeDeliveryAtOrAbove499() {
        val b = PriceCalculator.calculate(listOf(line("butter_chicken", 1, lineId = 1), line("dal_makhani", 1, lineId = 2)), null, OrderType.DELIVERY, restaurant)
        assertEquals(558, b.subtotal)
        assertEquals(0, b.deliveryFee)
    }

    @Test fun welcomeCouponGives20PercentCappedAt150() {
        val small = PriceCalculator.calculate(listOf(line("butter_chicken", 1)), coupon("WELCOME20"), OrderType.DELIVERY, restaurant)
        assertEquals(66, small.discount) // 20% of 329 = 65.8 → 66
        assertEquals(((329 - 66) * 0.05).let { Math.round(it).toInt() }, small.tax)

        val big = PriceCalculator.calculate(listOf(line("house_special_biryani", 4)), coupon("WELCOME20"), OrderType.DELIVERY, restaurant)
        assertEquals(1396, big.subtotal)
        assertEquals(150, big.discount)
        assertEquals(1396 - 150 + Math.round((1396 - 150) * 0.05).toInt(), big.total)
    }

    @Test fun couponBelowMinimumGivesNoDiscountAndMessage() {
        val b = PriceCalculator.calculate(listOf(line("gulab_jamun", 1)), coupon("WELCOME20"), OrderType.DELIVERY, restaurant)
        assertEquals(0, b.discount)
        assertEquals("Add ₹210 more to use WELCOME20", b.couponMessage)
    }

    @Test fun expiredCouponIsRejected() {
        val r = CouponValidator.validate(coupon("FESTIVE50"), 2000)
        assertTrue(r is CouponResult.Invalid)
        assertEquals("FESTIVE50 has expired", (r as CouponResult.Invalid).message)
    }

    @Test fun weekendAndFirstOrderCoupons() {
        assertEquals(CouponResult.Valid(coupon("WEEKEND10"), 40), CouponValidator.validate(coupon("WEEKEND10"), 400))
        assertEquals(CouponResult.Valid(coupon("WEEKEND10"), 100), CouponValidator.validate(coupon("WEEKEND10"), 5000))
        assertEquals(CouponResult.Valid(coupon("FIRSTORDER"), 120), CouponValidator.validate(coupon("FIRSTORDER"), 1000))
    }

    @Test fun emptyCartIsZero() {
        val b = PriceCalculator.calculate(emptyList(), coupon("WELCOME20"), OrderType.DELIVERY, restaurant)
        assertEquals(0, b.total)
        assertNull(b.appliedCoupon)
    }
}
