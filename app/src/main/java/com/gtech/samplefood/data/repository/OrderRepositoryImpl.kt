package com.gtech.samplefood.data.repository

import com.gtech.samplefood.config.BrandConfig
import com.gtech.samplefood.data.local.OrderDao
import com.gtech.samplefood.data.local.toDomain
import com.gtech.samplefood.data.local.toEntity
import com.gtech.samplefood.data.local.toOrderItem
import com.gtech.samplefood.domain.model.CheckoutDraft
import com.gtech.samplefood.domain.model.NotificationType
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.OrderStatus
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.domain.model.PaymentStatus
import com.gtech.samplefood.domain.model.StatusEvent
import com.gtech.samplefood.domain.repository.NotificationRepository
import com.gtech.samplefood.domain.repository.OrderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Calendar

/**
 * Stores demo orders locally and simulates restaurant-side progress.
 * Nothing is sent to any server: status changes are generated on-device.
 */
class OrderRepositoryImpl(
    private val dao: OrderDao,
    private val notifications: NotificationRepository,
    private val scope: CoroutineScope,
    private val stepDelayMs: Long = DEFAULT_STEP_MS,
) : OrderRepository {

    private val mutex = Mutex()
    private val simulations = mutableMapOf<String, Job>()

    override val orders: Flow<List<Order>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun order(id: String): Flow<Order?> = dao.observe(id).map { it?.toDomain() }

    override suspend fun placeOrder(draft: CheckoutDraft, paid: Boolean): Order = mutex.withLock {
        val sequence = dao.maxSequence() + 1
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val now = System.currentTimeMillis()
        val prep = draft.lines.maxOfOrNull { it.food.prepTimeMinutes } ?: 15
        val order = Order(
            id = "${BrandConfig.ORDER_ID_PREFIX}-$year-$sequence",
            placedAt = now,
            status = OrderStatus.PLACED,
            type = draft.type,
            paymentMethod = draft.paymentMethod,
            paymentStatus = if (paid) PaymentStatus.PAID else PaymentStatus.PENDING,
            items = draft.lines.map { it.toOrderItem() },
            deliveryAddress = draft.address?.takeIf { draft.type == OrderType.DELIVERY }?.let { "${it.label} • ${it.singleLine}" },
            instructions = draft.instructions,
            subtotal = draft.breakdown.subtotal,
            discount = draft.breakdown.discount,
            tax = draft.breakdown.tax,
            deliveryFee = draft.breakdown.deliveryFee,
            total = draft.breakdown.total,
            couponCode = draft.breakdown.appliedCoupon?.takeIf { draft.breakdown.discount > 0 }?.code,
            etaMinutes = prep + if (draft.type == OrderType.DELIVERY) 20 else 5,
            history = listOf(StatusEvent(OrderStatus.PLACED, now)),
            autoProgress = true,
        )
        dao.upsert(order.toEntity(sequence))
        notifications.add("Order placed", "We have received order ${order.id}. You can track it live in the app.", NotificationType.ORDER, order.id)
        startSimulation(order.id)
        order
    }

    override suspend fun advance(orderId: String) {
        val order = dao.get(orderId)?.toDomain() ?: return
        order.nextStatus?.let { updateStatus(orderId, it) }
    }

    override suspend fun updateStatus(orderId: String, status: OrderStatus) {
        mutex.withLock {
            val entity = dao.get(orderId) ?: return
            val order = entity.toDomain()
            if (!order.isActive || order.status == status) return
            val updated = order.copy(
                status = status,
                history = order.history + StatusEvent(status, System.currentTimeMillis()),
                autoProgress = order.autoProgress && status != order.steps.last() && status != OrderStatus.CANCELLED,
                paymentStatus = when {
                    status == OrderStatus.CANCELLED && order.paymentStatus == PaymentStatus.PAID -> PaymentStatus.REFUNDED
                    else -> order.paymentStatus
                },
            )
            dao.upsert(updated.toEntity(entity.sequence))
            notifications.add(status.label(order.type), "Order ${order.id}: ${status.description(order.type)}", NotificationType.ORDER, order.id)
        }
    }

    override suspend fun cancel(orderId: String) {
        simulations.remove(orderId)?.cancel()
        updateStatus(orderId, OrderStatus.CANCELLED)
    }

    override fun resumeSimulations() {
        scope.launch {
            dao.autoProgressOrders().map { it.toDomain() }.filter { it.isActive }.forEach { startSimulation(it.id) }
        }
    }

    private fun startSimulation(orderId: String) {
        simulations[orderId]?.cancel()
        simulations[orderId] = scope.launch {
            while (true) {
                delay(stepDelayMs)
                val current = dao.get(orderId)?.toDomain() ?: break
                if (!current.isActive || !current.autoProgress) break
                advance(orderId)
            }
            simulations.remove(orderId)
        }
    }

    companion object {
        const val DEFAULT_STEP_MS = 20_000L
    }
}
