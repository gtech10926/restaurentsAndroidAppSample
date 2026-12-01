package com.gtech.samplefood.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val foodId: String,
    val variantId: String?,
    /** Comma separated add-on ids, sorted so identical selections merge. */
    val addOnIds: String,
    val spiceLevel: String?,
    val quantity: Int,
    val addedAt: Long,
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val sequence: Int,
    val placedAt: Long,
    val status: String,
    val orderType: String,
    val paymentMethod: String,
    val paymentStatus: String,
    val itemsJson: String,
    val deliveryAddress: String?,
    val instructions: String,
    val subtotal: Int,
    val discount: Int,
    val tax: Int,
    val deliveryFee: Int,
    val total: Int,
    val couponCode: String?,
    val etaMinutes: Int,
    val historyJson: String,
    val autoProgress: Boolean,
)

@Entity(tableName = "favourites")
data class FavouriteEntity(
    @PrimaryKey val foodId: String,
    val addedAt: Long,
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val recipientName: String,
    val phone: String,
    val line1: String,
    val line2: String,
    val landmark: String,
    val city: String,
    val pincode: String,
    val isDefault: Boolean,
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val type: String,
    val createdAt: Long,
    val isRead: Boolean,
    val orderId: String?,
)
