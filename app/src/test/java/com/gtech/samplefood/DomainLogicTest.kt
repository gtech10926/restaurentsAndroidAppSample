package com.gtech.samplefood

import com.gtech.samplefood.data.mock.MockData
import com.gtech.samplefood.domain.model.CartLine
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.OrderStatus
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.domain.model.PaymentMethod
import com.gtech.samplefood.domain.model.PaymentStatus
import com.gtech.samplefood.domain.model.StatusEvent
import com.gtech.samplefood.domain.usecase.AddressValidator
import com.gtech.samplefood.domain.usecase.CheckoutValidator
import com.gtech.samplefood.domain.usecase.MenuFilter
import com.gtech.samplefood.domain.usecase.SortOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainLogicTest {
    private val foods = MockData.foods
    private fun categoryName(id: String) = MockData.categories.firstOrNull { it.id == id }?.name

    @Test fun mockDataMeetsDemoRequirements() {
        assertTrue("at least 25 dishes", foods.size >= 25)
        assertEquals("unique ids", foods.size, foods.map { it.id }.toSet().size)
        assertEquals("unique images", foods.size, foods.map { it.imageRes }.toSet().size)
        assertTrue("every dish in a known category", foods.all { f -> MockData.categories.any { it.id == f.categoryId } })
        assertTrue("every category has dishes", MockData.categories.all { c -> foods.any { it.categoryId == c.id } })
        listOf("WELCOME20", "WEEKEND10", "FIRSTORDER").forEach { code -> assertTrue(MockData.coupons.any { it.code == code && it.isActive }) }
    }

    @Test fun searchMatchesNameCategoryAndIngredient() {
        assertTrue(MenuFilter.apply(foods, "biryani", categoryName = ::categoryName).all { it.categoryId == "biryani" || "biryani" in it.name.lowercase() })
        assertTrue(MenuFilter.apply(foods, "dessert", categoryName = ::categoryName).map { it.id }.contains("rasmalai"))
        assertTrue(MenuFilter.apply(foods, "saffron", categoryName = ::categoryName).any { it.id == "rasmalai" })
        assertTrue(MenuFilter.apply(foods, "zzz-nothing").isEmpty())
    }

    @Test fun vegAndCategoryFilters() {
        val nonVeg = MenuFilter.apply(foods, vegOnly = false)
        assertTrue(nonVeg.isNotEmpty() && nonVeg.none { it.isVeg })
        val vegStarters = MenuFilter.apply(foods, categoryId = "starters", vegOnly = true)
        assertEquals(setOf("paneer_tikka", "veg_spring_roll", "hara_bhara_kebab"), vegStarters.map { it.id }.toSet())
    }

    @Test fun sortingAndSoldOutLast() {
        val byPrice = MenuFilter.apply(foods, sort = SortOption.PRICE_LOW)
        val available = byPrice.filter { it.isAvailable }
        assertEquals(available.sortedBy { it.price }, available)
        assertFalse(byPrice.last().isAvailable) // brownie is sold out in the demo data
        val byHigh = MenuFilter.apply(foods, sort = SortOption.PRICE_HIGH).filter { it.isAvailable }
        assertEquals("house_special_biryani", byHigh.first().id)
    }

    private fun line(id: String, qty: Int): CartLine {
        val f = foods.first { it.id == id }
        return CartLine(1, f, f.variants.firstOrNull(), emptyList(), f.spiceLevel, qty)
    }

    @Test fun checkoutValidation() {
        val r = MockData.restaurant
        assertEquals("Your cart is empty", CheckoutValidator.validate(emptyList(), 0, OrderType.DELIVERY, true, r))
        assertEquals("Please add a delivery address", CheckoutValidator.validate(listOf(line("dal_makhani", 1)), 229, OrderType.DELIVERY, false, r))
        assertNull(CheckoutValidator.validate(listOf(line("dal_makhani", 1)), 229, OrderType.DELIVERY, true, r))
        // Below delivery minimum but fine for pickup
        assertTrue(CheckoutValidator.validate(listOf(line("butter_naan", 1)), 55, OrderType.DELIVERY, true, r)!!.startsWith("Minimum order"))
        assertNull(CheckoutValidator.validate(listOf(line("butter_naan", 1)), 55, OrderType.PICKUP, false, r))
        assertTrue(CheckoutValidator.validate(listOf(line("dal_makhani", 1)), 229, OrderType.PICKUP, false, r.copy(isOpen = false))!!.contains("closed"))
        assertEquals("Some items in your cart are no longer available", CheckoutValidator.validate(listOf(line("brownie", 1)), 149, OrderType.PICKUP, false, r))
    }

    @Test fun addressValidation() {
        assertTrue(AddressValidator.validate("Home", "Aarav", "9876543210", "Flat 1, Tower A", "Demo City", "110021").isEmpty())
        val errors = AddressValidator.validate("", "A", "12345", "", "", "11")
        assertEquals(setOf("label", "name", "phone", "line1", "city", "pincode"), errors.keys)
    }

    @Test fun orderStatusFlowForDeliveryAndPickup() {
        fun order(type: OrderType, status: OrderStatus) = Order(
            "SK-2026-1", 0, status, type, PaymentMethod.COD, PaymentStatus.PENDING, emptyList(), null, "",
            0, 0, 0, 0, 0, null, 30, listOf(StatusEvent(OrderStatus.PLACED, 0)), true,
        )
        val placed = order(OrderType.DELIVERY, OrderStatus.PLACED)
        assertTrue(placed.isActive && placed.canCancel)
        assertEquals(OrderStatus.ACCEPTED, placed.nextStatus)
        assertEquals(OrderStatus.OUT_FOR_DELIVERY, order(OrderType.DELIVERY, OrderStatus.PICKED_UP).nextStatus)
        assertTrue(order(OrderType.DELIVERY, OrderStatus.DELIVERED).isCompleted)
        assertEquals(OrderStatus.READY_FOR_PICKUP, order(OrderType.PICKUP, OrderStatus.PREPARING).nextStatus)
        assertTrue(order(OrderType.PICKUP, OrderStatus.PICKED_UP).isCompleted)
        assertFalse(order(OrderType.DELIVERY, OrderStatus.ACCEPTED).canCancel)
        val cancelled = order(OrderType.DELIVERY, OrderStatus.CANCELLED)
        assertFalse(cancelled.isActive || cancelled.isCompleted)
        assertNull(cancelled.nextStatus)
    }
}
