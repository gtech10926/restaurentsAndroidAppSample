package com.gtech.samplefood.domain.model

data class Restaurant(
    val name: String,
    val tagline: String,
    val address: String,
    val phone: String,
    val whatsapp: String,
    val email: String,
    val openingTime: String,
    val closingTime: String,
    val rating: Double,
    val ratingCount: Int,
    val deliveryEstimate: String,
    val pickupEstimate: String,
    val deliveryAvailable: Boolean,
    val pickupAvailable: Boolean,
    val minimumOrderValue: Int,
    val deliveryFee: Int,
    val freeDeliveryAbove: Int,
    val taxRatePercent: Int,
    val isOpen: Boolean,
)

data class Coupon(
    val code: String,
    val title: String,
    val description: String,
    val discountPercent: Int,
    val maxDiscount: Int,
    val minOrderValue: Int,
    val validUntil: String,
    val isActive: Boolean,
)

data class Customer(
    val name: String,
    val phone: String,
    val email: String,
    val memberSince: String,
)

data class Address(
    val id: Long = 0,
    val label: String,
    val recipientName: String,
    val phone: String,
    val line1: String,
    val line2: String,
    val landmark: String,
    val city: String,
    val pincode: String,
    val isDefault: Boolean = false,
) {
    val singleLine: String
        get() = listOf(line1, line2, landmark, city).filter { it.isNotBlank() }.joinToString(", ") +
            if (pincode.isNotBlank()) " – $pincode" else ""
}

enum class NotificationType { WELCOME, ORDER, OFFER, INFO }

data class AppNotification(
    val id: Long,
    val title: String,
    val body: String,
    val type: NotificationType,
    val createdAt: Long,
    val isRead: Boolean,
    val orderId: String? = null,
)
