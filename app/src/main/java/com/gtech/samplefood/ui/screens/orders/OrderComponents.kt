package com.gtech.samplefood.ui.screens.orders

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.PaymentStatus
import com.gtech.samplefood.ui.components.AppCard
import com.gtech.samplefood.ui.components.CardTitle
import com.gtech.samplefood.ui.components.FoodImage
import com.gtech.samplefood.ui.components.Hairline
import com.gtech.samplefood.ui.components.PriceRow
import com.gtech.samplefood.ui.components.VegIndicator
import com.gtech.samplefood.ui.components.rupees
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens

@Composable
fun OrderItemsCard(order: Order, imageFor: (String) -> Int?, modifier: Modifier = Modifier, showBill: Boolean = true) {
    AppCard(modifier.fillMaxWidth()) {
        CardTitle("Items (${order.itemCount})", icon = Icons.AutoMirrored.Rounded.ReceiptLong)
        order.items.forEach { item ->
            Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                imageFor(item.foodId)?.let { FoodImage(it, null, Modifier.size(44.dp).clip(RoundedCornerShape(Dimens.RadiusS))) }
                Column(Modifier.weight(1f).padding(horizontal = Dimens.SpaceM)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VegIndicator(item.isVeg, size = 11.dp)
                        Text(" ${item.quantity} × ${item.name}", style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (item.customisation.isNotBlank()) Text(item.customisation, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
                }
                Text(rupees(item.lineTotal), style = MaterialTheme.typography.titleSmall)
            }
        }
        if (showBill) {
            Hairline(Modifier.padding(vertical = Dimens.SpaceS))
            PriceRow("Item total", rupees(order.subtotal))
            if (order.discount > 0) PriceRow("Discount (${order.couponCode})", "−" + rupees(order.discount), valueColor = BrandColors.Success)
            PriceRow("Taxes (GST 5%)", rupees(order.tax))
            PriceRow("Delivery fee", if (order.deliveryFee == 0) "FREE" else rupees(order.deliveryFee))
            Hairline(Modifier.padding(vertical = Dimens.SpaceS))
            PriceRow(
                if (order.paymentStatus == PaymentStatus.PAID) "Paid" else "Total",
                rupees(order.total),
                emphasise = true,
            )
        }
    }
}

fun Order.itemsSummary(): String = items.joinToString { "${it.quantity} × ${it.name}" }
