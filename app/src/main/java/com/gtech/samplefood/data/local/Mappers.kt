package com.gtech.samplefood.data.local

import com.gtech.samplefood.domain.model.Address
import com.gtech.samplefood.domain.model.AppNotification
import com.gtech.samplefood.domain.model.NotificationType
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.OrderItem
import com.gtech.samplefood.domain.model.OrderStatus
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.domain.model.PaymentMethod
import com.gtech.samplefood.domain.model.PaymentStatus
import com.gtech.samplefood.domain.model.StatusEvent
import org.json.JSONArray
import org.json.JSONObject

fun AddressEntity.toDomain() = Address(id, label, recipientName, phone, line1, line2, landmark, city, pincode, isDefault)
fun Address.toEntity() = AddressEntity(id, label, recipientName, phone, line1, line2, landmark, city, pincode, isDefault)

fun NotificationEntity.toDomain() = AppNotification(
    id = id, title = title, body = body,
    type = runCatching { NotificationType.valueOf(type) }.getOrDefault(NotificationType.INFO),
    createdAt = createdAt, isRead = isRead, orderId = orderId,
)

fun encodeItems(items: List<OrderItem>): String = JSONArray().apply {
    items.forEach {
        put(
            JSONObject()
                .put("foodId", it.foodId).put("name", it.name).put("veg", it.isVeg)
                .put("custom", it.customisation).put("qty", it.quantity).put("price", it.unitPrice)
                .put("variant", it.variantId ?: JSONObject.NULL).put("addOns", it.addOnIds.joinToString(","))
                .put("spice", it.spiceLevel ?: JSONObject.NULL),
        )
    }
}.toString()

fun decodeItems(json: String): List<OrderItem> {
    val array = JSONArray(json)
    return (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        OrderItem(
            foodId = o.getString("foodId"), name = o.getString("name"), isVeg = o.getBoolean("veg"),
            customisation = o.optString("custom"), quantity = o.getInt("qty"), unitPrice = o.getInt("price"),
            variantId = o.optString("variant").takeIf { !o.isNull("variant") && it.isNotBlank() },
            addOnIds = o.optString("addOns").split(",").filter { it.isNotBlank() },
            spiceLevel = o.optString("spice").takeIf { !o.isNull("spice") && it.isNotBlank() },
        )
    }
}

fun encodeHistory(history: List<StatusEvent>): String = JSONArray().apply {
    history.forEach { put(JSONObject().put("s", it.status.name).put("t", it.at)) }
}.toString()

fun decodeHistory(json: String): List<StatusEvent> {
    val array = JSONArray(json)
    return (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        StatusEvent(OrderStatus.valueOf(o.getString("s")), o.getLong("t"))
    }
}

fun OrderEntity.toDomain() = Order(
    id = id, placedAt = placedAt,
    status = OrderStatus.valueOf(status),
    type = OrderType.valueOf(orderType),
    paymentMethod = PaymentMethod.valueOf(paymentMethod),
    paymentStatus = PaymentStatus.valueOf(paymentStatus),
    items = decodeItems(itemsJson),
    deliveryAddress = deliveryAddress, instructions = instructions,
    subtotal = subtotal, discount = discount, tax = tax, deliveryFee = deliveryFee, total = total,
    couponCode = couponCode, etaMinutes = etaMinutes,
    history = decodeHistory(historyJson), autoProgress = autoProgress,
)

fun Order.toEntity(sequence: Int) = OrderEntity(
    id = id, sequence = sequence, placedAt = placedAt, status = status.name, orderType = type.name,
    paymentMethod = paymentMethod.name, paymentStatus = paymentStatus.name, itemsJson = encodeItems(items),
    deliveryAddress = deliveryAddress, instructions = instructions, subtotal = subtotal, discount = discount,
    tax = tax, deliveryFee = deliveryFee, total = total, couponCode = couponCode, etaMinutes = etaMinutes,
    historyJson = encodeHistory(history), autoProgress = autoProgress,
)

fun com.gtech.samplefood.domain.model.CartLine.toOrderItem() = com.gtech.samplefood.domain.model.OrderItem(
    foodId = food.id, name = food.name, isVeg = food.isVeg, customisation = customisationSummary,
    quantity = quantity, unitPrice = unitPrice, variantId = variant?.id,
    addOnIds = addOns.map { it.id }, spiceLevel = spiceLevel?.name,
)
