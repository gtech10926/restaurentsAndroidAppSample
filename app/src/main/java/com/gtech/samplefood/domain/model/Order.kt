package com.gtech.samplefood.domain.model

enum class OrderType(val label: String) { DELIVERY("Home Delivery"), PICKUP("Pickup") }

enum class PaymentMethod(val label: String, val shortLabel: String) {
    COD("Cash on Delivery", "Cash"),
    UPI("UPI – Demo", "UPI (Demo)"),
    CARD("Credit / Debit Card – Demo", "Card (Demo)"),
}

enum class PaymentStatus(val label: String) { PENDING("Pay on delivery"), PAID("Paid (Demo)"), REFUNDED("Refunded (Demo)") }

enum class OrderStatus {
    PLACED, ACCEPTED, PREPARING, READY_FOR_PICKUP, PICKED_UP, OUT_FOR_DELIVERY, DELIVERED, CANCELLED;

    fun label(type: OrderType): String = when (this) {
        PLACED -> "Order Placed"
        ACCEPTED -> "Order Accepted"
        PREPARING -> "Preparing Food"
        READY_FOR_PICKUP -> "Ready for Pickup"
        PICKED_UP -> if (type == OrderType.PICKUP) "Picked Up" else "Picked Up by Rider"
        OUT_FOR_DELIVERY -> "Out for Delivery"
        DELIVERED -> "Delivered"
        CANCELLED -> "Cancelled"
    }

    fun description(type: OrderType): String = when (this) {
        PLACED -> "We have received your order."
        ACCEPTED -> "The restaurant has confirmed your order."
        PREPARING -> "Our chefs are cooking your food fresh."
        READY_FOR_PICKUP -> "Your order is packed and waiting at the counter."
        PICKED_UP -> if (type == OrderType.PICKUP) "You collected your order. Enjoy!" else "A delivery partner has collected your order."
        OUT_FOR_DELIVERY -> "Your food is on the way."
        DELIVERED -> "Your order was delivered. Enjoy your meal!"
        CANCELLED -> "This order was cancelled."
    }

    companion object {
        fun stepsFor(type: OrderType): List<OrderStatus> = when (type) {
            OrderType.DELIVERY -> listOf(PLACED, ACCEPTED, PREPARING, PICKED_UP, OUT_FOR_DELIVERY, DELIVERED)
            OrderType.PICKUP -> listOf(PLACED, ACCEPTED, PREPARING, READY_FOR_PICKUP, PICKED_UP)
        }
    }
}

data class OrderItem(
    val foodId: String,
    val name: String,
    val isVeg: Boolean,
    val customisation: String,
    val quantity: Int,
    val unitPrice: Int,
    val variantId: String? = null,
    val addOnIds: List<String> = emptyList(),
    val spiceLevel: String? = null,
) {
    val lineTotal: Int get() = unitPrice * quantity
}

data class StatusEvent(val status: OrderStatus, val at: Long)

data class Order(
    val id: String,
    val placedAt: Long,
    val status: OrderStatus,
    val type: OrderType,
    val paymentMethod: PaymentMethod,
    val paymentStatus: PaymentStatus,
    val items: List<OrderItem>,
    val deliveryAddress: String?,
    val instructions: String,
    val subtotal: Int,
    val discount: Int,
    val tax: Int,
    val deliveryFee: Int,
    val total: Int,
    val couponCode: String?,
    val etaMinutes: Int,
    val history: List<StatusEvent>,
    val autoProgress: Boolean,
) {
    val steps: List<OrderStatus> get() = OrderStatus.stepsFor(type)
    val isCancelled: Boolean get() = status == OrderStatus.CANCELLED
    val isCompleted: Boolean get() = !isCancelled && status == steps.last()
    val isActive: Boolean get() = !isCancelled && !isCompleted
    val canCancel: Boolean get() = status == OrderStatus.PLACED
    val itemCount: Int get() = items.sumOf { it.quantity }
    val nextStatus: OrderStatus?
        get() = if (!isActive) null else steps.getOrNull(steps.indexOf(status) + 1)
    val estimatedReadyAt: Long get() = placedAt + etaMinutes * 60_000L
}

/** Everything needed to create an order once payment (real-looking but simulated) succeeds. */
data class CheckoutDraft(
    val lines: List<CartLine>,
    val breakdown: PriceBreakdown,
    val type: OrderType,
    val address: Address?,
    val instructions: String,
    val paymentMethod: PaymentMethod,
)
