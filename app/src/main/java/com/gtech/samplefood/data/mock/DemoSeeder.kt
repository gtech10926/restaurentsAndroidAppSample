package com.gtech.samplefood.data.mock

import com.gtech.samplefood.config.BrandConfig
import com.gtech.samplefood.data.local.AppDatabase
import com.gtech.samplefood.data.local.DemoPreferences
import com.gtech.samplefood.data.local.NotificationEntity
import com.gtech.samplefood.data.local.toEntity
import com.gtech.samplefood.data.local.toOrderItem
import com.gtech.samplefood.domain.model.CartLine
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.OrderStatus
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.domain.model.PaymentMethod
import com.gtech.samplefood.domain.model.PaymentStatus
import com.gtech.samplefood.domain.model.StatusEvent
import com.gtech.samplefood.domain.usecase.PriceCalculator

/** Inserts the preloaded sample orders, addresses and notifications on first launch. */
class DemoSeeder(
    private val database: AppDatabase,
    private val prefs: DemoPreferences,
) {
    private data class Pick(val foodId: String, val qty: Int, val variantId: String? = null, val addOnIds: List<String> = emptyList())

    suspend fun seedIfNeeded() {
        if (!prefs.isSeeded()) seed()
    }

    suspend fun seed() {
        val now = System.currentTimeMillis()
        MockData.seedAddresses.forEach { database.addressDao().upsert(it.toEntity()) }
        MockData.seedNotifications.forEach {
            database.notificationDao().insert(
                NotificationEntity(
                    title = it.title, body = it.body, type = it.type.name,
                    createdAt = now - it.hoursAgo * HOUR, isRead = it.read, orderId = null,
                ),
            )
        }
        val home = MockData.seedAddresses.first()
        val work = MockData.seedAddresses[1]
        val orders = listOf(
            order(1001, now - 18 * DAY, OrderType.DELIVERY, PaymentMethod.UPI, OrderStatus.DELIVERED, "WELCOME20", home.label + " • " + home.singleLine,
                listOf(Pick("butter_chicken", 1), Pick("garlic_naan", 2), Pick("mango_lassi", 1))),
            order(1002, now - 12 * DAY, OrderType.PICKUP, PaymentMethod.COD, OrderStatus.PICKED_UP, null, null,
                listOf(Pick("chicken_biryani", 2, "regular", listOf("raita")), Pick("gulab_jamun", 1))),
            order(1003, now - 9 * DAY, OrderType.DELIVERY, PaymentMethod.CARD, OrderStatus.CANCELLED, null, work.label + " • " + work.singleLine,
                listOf(Pick("paneer_tikka", 1), Pick("dal_makhani", 1), Pick("butter_naan", 3))),
            order(1004, now - 6 * DAY, OrderType.DELIVERY, PaymentMethod.COD, OrderStatus.DELIVERED, null, home.label + " • " + home.singleLine,
                listOf(Pick("masala_dosa", 2, "butter"), Pick("idli_sambar", 1), Pick("cold_coffee", 2))),
            order(1005, now - 3 * DAY, OrderType.DELIVERY, PaymentMethod.UPI, OrderStatus.DELIVERED, "WEEKEND10", home.label + " • " + home.singleLine,
                listOf(Pick("house_special_biryani", 1, "large", listOf("raita")), Pick("chilli_paneer", 1), Pick("rasmalai", 1))),
            order(1006, now - 22 * MINUTE, OrderType.DELIVERY, PaymentMethod.COD, OrderStatus.PREPARING, null, home.label + " • " + home.singleLine,
                listOf(Pick("paneer_butter_masala", 1), Pick("laccha_paratha", 2), Pick("sweet_lassi", 1))),
        )
        database.orderDao().insertAll(orders.map { (seq, order) -> order.toEntity(seq) })
        prefs.setSeeded(true)
    }

    private fun order(
        sequence: Int, placedAt: Long, type: OrderType, payment: PaymentMethod, status: OrderStatus,
        couponCode: String?, address: String?, picks: List<Pick>,
    ): Pair<Int, Order> {
        val lines = picks.mapIndexed { index, pick ->
            val food = requireNotNull(MockData.foods.firstOrNull { it.id == pick.foodId }) { "Unknown seed food ${pick.foodId}" }
            CartLine(
                id = index.toLong(), food = food,
                variant = food.variants.firstOrNull { it.id == pick.variantId } ?: food.variants.firstOrNull(),
                addOns = food.addOns.filter { it.id in pick.addOnIds }, spiceLevel = food.spiceLevel, quantity = pick.qty,
            )
        }
        val coupon = couponCode?.let { code -> MockData.coupons.first { it.code == code } }
        val breakdown = PriceCalculator.calculate(lines, coupon, type, MockData.restaurant)
        val steps = OrderStatus.stepsFor(type)
        val history = if (status == OrderStatus.CANCELLED) {
            listOf(StatusEvent(OrderStatus.PLACED, placedAt), StatusEvent(OrderStatus.CANCELLED, placedAt + 4 * MINUTE))
        } else {
            steps.take(steps.indexOf(status) + 1).mapIndexed { i, s -> StatusEvent(s, placedAt + i * 8 * MINUTE) }
        }
        val paymentStatus = when {
            payment == PaymentMethod.COD -> if (status == steps.last()) PaymentStatus.PAID else PaymentStatus.PENDING
            status == OrderStatus.CANCELLED -> PaymentStatus.REFUNDED
            else -> PaymentStatus.PAID
        }
        return sequence to Order(
            id = "${BrandConfig.ORDER_ID_PREFIX}-2026-$sequence", placedAt = placedAt, status = status, type = type,
            paymentMethod = payment, paymentStatus = paymentStatus,
            items = lines.map { it.toOrderItem() },
            deliveryAddress = address, instructions = if (type == OrderType.DELIVERY) "Leave at door" else "",
            subtotal = breakdown.subtotal, discount = breakdown.discount, tax = breakdown.tax,
            deliveryFee = breakdown.deliveryFee, total = breakdown.total,
            couponCode = couponCode.takeIf { breakdown.discount > 0 },
            etaMinutes = 40, history = history, autoProgress = false,
        )
    }

    private companion object {
        const val MINUTE = 60_000L
        const val HOUR = 60 * MINUTE
        const val DAY = 24 * HOUR
    }
}
