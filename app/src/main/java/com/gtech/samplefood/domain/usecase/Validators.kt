package com.gtech.samplefood.domain.usecase

import com.gtech.samplefood.domain.model.CartLine
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.domain.model.Restaurant

object CheckoutValidator {
    /** Returns a user-facing error, or null when the order can be placed. */
    fun validate(
        lines: List<CartLine>,
        subtotal: Int,
        type: OrderType,
        hasAddress: Boolean,
        restaurant: Restaurant,
    ): String? = when {
        lines.isEmpty() -> "Your cart is empty"
        !restaurant.isOpen -> "The restaurant is closed right now. Ordering opens at ${restaurant.openingTime}."
        lines.any { !it.food.isAvailable } -> "Some items in your cart are no longer available"
        type == OrderType.DELIVERY && !restaurant.deliveryAvailable -> "Delivery is not available right now. Please choose pickup."
        type == OrderType.PICKUP && !restaurant.pickupAvailable -> "Pickup is not available right now."
        type == OrderType.DELIVERY && !hasAddress -> "Please add a delivery address"
        type == OrderType.DELIVERY && subtotal < restaurant.minimumOrderValue ->
            "Minimum order for delivery is ₹${restaurant.minimumOrderValue}. Add ₹${restaurant.minimumOrderValue - subtotal} more."
        else -> null
    }
}

object AddressValidator {
    private val mobile = Regex("^[6-9]\\d{9}$")
    private val pin = Regex("^\\d{6}$")

    /** Field key → error message. Empty when valid. */
    fun validate(label: String, name: String, phone: String, line1: String, city: String, pincode: String): Map<String, String> = buildMap {
        if (label.isBlank()) put("label", "Choose a label")
        if (name.trim().length < 2) put("name", "Enter the recipient's name")
        if (!mobile.matches(phone)) put("phone", "Enter a valid 10-digit mobile number")
        if (line1.trim().length < 3) put("line1", "Enter flat / house number and building")
        if (city.trim().length < 2) put("city", "Enter a city")
        if (!pin.matches(pincode)) put("pincode", "Enter a valid 6-digit PIN code")
    }
}
