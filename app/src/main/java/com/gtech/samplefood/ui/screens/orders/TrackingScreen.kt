package com.gtech.samplefood.ui.screens.orders

import com.gtech.samplefood.config.BrandConfig
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.OrderStatus
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.ui.common.LocalSnackbar
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.AppCard
import com.gtech.samplefood.ui.components.AppTopBar
import com.gtech.samplefood.ui.components.CardTitle
import com.gtech.samplefood.ui.components.ConfirmDialog
import com.gtech.samplefood.ui.components.ContactRestaurantDialog
import com.gtech.samplefood.ui.components.DemoChip
import com.gtech.samplefood.ui.components.EmptyState
import com.gtech.samplefood.ui.components.OrderStatusChip
import com.gtech.samplefood.ui.components.PrimaryButton
import com.gtech.samplefood.ui.components.SecondaryButton
import com.gtech.samplefood.ui.components.BrandLogoMark
import com.gtech.samplefood.ui.components.WhatsAppPreviewDialog
import com.gtech.samplefood.ui.components.formatDateTime
import com.gtech.samplefood.ui.components.formatTime
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import com.gtech.samplefood.data.mock.MockData
import kotlinx.coroutines.launch

@Composable
fun TrackingScreen(onBack: () -> Unit, onReordered: () -> Unit) {
    val vm = appViewModel { c, s -> OrderDetailViewModel(c, s) }
    val load by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbar.current
    val scope = rememberCoroutineScope()
    var confirmCancel by remember { mutableStateOf(false) }
    var showContact by remember { mutableStateOf(false) }
    var showWhatsApp by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BrandColors.Background,
        contentWindowInsets = WindowInsets(0),
        topBar = { AppTopBar("Track Order", onBack = onBack, subtitle = vm.orderId) },
    ) { padding ->
        when (val l = load) {
            OrderLoad.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = BrandColors.Primary) }
            OrderLoad.NotFound -> EmptyState(Icons.Rounded.SearchOff, "Order not found", "We couldn't find this order.", Modifier.padding(padding), actionLabel = "Go back", onAction = onBack)
            is OrderLoad.Loaded -> {
                val order = l.order
                Column(
                    Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(Dimens.ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL),
                ) {
                    StatusHeader(order)
                    TimelineCard(order)
                    if (order.isActive) DemoControls(order, vm::advance)
                    RestaurantCard(onCall = { showContact = true }, onWhatsApp = { showWhatsApp = true })
                    OrderInfoCard(order)
                    OrderItemsCard(order, vm::imageFor)
                    if (order.canCancel) {
                        SecondaryButton("Cancel Order", { confirmCancel = true }, Modifier.fillMaxWidth(), icon = Icons.Rounded.Cancel)
                    }
                    if (!order.isActive) {
                        PrimaryButton("Reorder", {
                            vm.reorder { result ->
                                scope.launch { snackbar.showSnackbar(result.message()) }
                                if (result.added > 0) onReordered()
                            }
                        }, Modifier.fillMaxWidth(), icon = Icons.Rounded.Replay)
                    }
                }
            }
        }
    }

    if (confirmCancel) {
        ConfirmDialog(
            title = "Cancel this order?",
            message = "You can cancel until the restaurant accepts your order. Any demo payment will be marked as refunded.",
            confirmLabel = "Yes, cancel",
            dismissLabel = "Keep order",
            destructive = true,
            icon = Icons.Rounded.Cancel,
            onConfirm = {
                confirmCancel = false
                vm.cancel()
                scope.launch { snackbar.showSnackbar("Order cancelled") }
            },
            onDismiss = { confirmCancel = false },
        )
    }
    if (showContact) ContactRestaurantDialog(onDismiss = { showContact = false }, onWhatsApp = { showContact = false; showWhatsApp = true })
    if (showWhatsApp) WhatsAppPreviewDialog("Hi ${BrandConfig.APP_NAME}, I have a question about my order ${vm.orderId}.", onDismiss = { showWhatsApp = false })
}

@Composable
private fun StatusHeader(order: Order) {
    val bg = when {
        order.isCancelled -> BrandColors.Error
        order.isCompleted -> BrandColors.Success
        else -> BrandColors.Primary
    }
    val color by animateColorAsState(bg, label = "statusColor")
    Column(Modifier.fillMaxWidth().background(color, RoundedCornerShape(Dimens.RadiusL)).padding(Dimens.SpaceXL)) {
        Text(order.status.label(order.type), style = MaterialTheme.typography.headlineLarge, color = Color.White)
        Text(order.status.description(order.type), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
        if (order.isActive) {
            val steps = order.steps
            val progress = (steps.indexOf(order.status) + 1f) / steps.size
            Row(Modifier.padding(top = Dimens.SpaceL), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (order.type == OrderType.DELIVERY) "Estimated delivery" else "Estimated ready time", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    Text(formatTime(order.estimatedReadyAt), style = MaterialTheme.typography.headlineMedium, color = BrandColors.Accent)
                }
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
            Box(Modifier.padding(top = Dimens.SpaceS).fillMaxWidth().height(6.dp).background(Color.White.copy(alpha = 0.2f), CircleShape)) {
                Box(Modifier.fillMaxWidth(progress).height(6.dp).background(BrandColors.Accent, CircleShape))
            }
        }
    }
}

@Composable
private fun TimelineCard(order: Order) {
    AppCard(Modifier.fillMaxWidth()) {
        CardTitle("Order progress", icon = Icons.Rounded.Timeline)
        val steps = if (order.isCancelled) order.history.map { it.status } else order.steps
        val currentIndex = steps.indexOf(order.status)
        steps.forEachIndexed { index, status ->
            val event = order.history.lastOrNull { it.status == status }
            TimelineRow(
                title = status.label(order.type),
                subtitle = if (index <= currentIndex) status.description(order.type) else null,
                time = event?.let { formatTime(it.at) },
                done = index < currentIndex || (index == currentIndex && !order.isActive),
                current = index == currentIndex && order.isActive,
                cancelled = status == OrderStatus.CANCELLED,
                isLast = index == steps.lastIndex,
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(top = Dimens.SpaceM).background(BrandColors.Background, RoundedCornerShape(Dimens.RadiusS)).padding(Dimens.SpaceM),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Info, null, Modifier.size(16.dp), tint = BrandColors.TextMuted)
            Text(
                "Live GPS tracking is not available in this demo. Status updates are simulated on your device.",
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.TextMuted,
                modifier = Modifier.padding(start = Dimens.SpaceS),
            )
        }
    }
}

@Composable
private fun TimelineRow(title: String, subtitle: String?, time: String?, done: Boolean, current: Boolean, cancelled: Boolean, isLast: Boolean) {
    val pulse = rememberInfiniteTransition(label = "pulse").animateFloat(1f, 1.35f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "scale")
    val dotColor = when {
        cancelled -> BrandColors.Error
        done -> BrandColors.Primary
        current -> BrandColors.Accent
        else -> BrandColors.Outline
    }
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(Modifier.width(32.dp).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(28.dp)) {
                if (current) Box(Modifier.size(24.dp).graphicsLayer { scaleX = pulse.value; scaleY = pulse.value }.background(BrandColors.Accent.copy(alpha = 0.25f), CircleShape))
                Box(
                    Modifier.size(22.dp).background(if (done || current || cancelled) dotColor else Color.White, CircleShape).border(2.dp, dotColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        cancelled -> Icon(Icons.Rounded.Cancel, null, Modifier.size(14.dp), tint = Color.White)
                        done -> Icon(Icons.Rounded.Check, null, Modifier.size(14.dp), tint = Color.White)
                    }
                }
            }
            if (!isLast) Box(Modifier.width(2.dp).weight(1f).background(if (done) BrandColors.Primary else BrandColors.Divider))
        }
        Column(Modifier.weight(1f).padding(start = Dimens.SpaceM, bottom = if (isLast) 0.dp else Dimens.SpaceL, top = 3.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = if (done || current || cancelled) BrandColors.TextDark else BrandColors.TextMuted,
            )
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted) }
        }
        time?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted, modifier = Modifier.padding(top = 5.dp)) }
    }
}

@Composable
private fun DemoControls(order: Order, onAdvance: () -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Demo controls", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            DemoChip()
        }
        Text(
            if (order.autoProgress) "This order advances automatically every ~20 seconds. You can also move it forward manually."
            else "Use the button below to simulate the restaurant updating this order.",
            style = MaterialTheme.typography.bodySmall,
            color = BrandColors.TextMuted,
            modifier = Modifier.padding(vertical = Dimens.SpaceS),
        )
        order.nextStatus?.let { next ->
            SecondaryButton("Simulate: ${next.label(order.type)}", onAdvance, Modifier.fillMaxWidth(), icon = Icons.Rounded.FastForward)
        }
    }
}

@Composable
private fun RestaurantCard(onCall: () -> Unit, onWhatsApp: () -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandLogoMark(44.dp)
            Column(Modifier.weight(1f).padding(horizontal = Dimens.SpaceM)) {
                Text(MockData.restaurant.name, style = MaterialTheme.typography.titleSmall)
                Text(MockData.restaurant.address, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted, maxLines = 2)
            }
        }
        Row(Modifier.padding(top = Dimens.SpaceM), horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
            SecondaryButton("Call", onCall, Modifier.weight(1f), icon = Icons.Rounded.Call)
            SecondaryButton("WhatsApp", onWhatsApp, Modifier.weight(1f), icon = Icons.AutoMirrored.Rounded.Chat)
        }
    }
}

@Composable
private fun OrderInfoCard(order: Order) {
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Order details", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            OrderStatusChip(order)
        }
        Spacer(Modifier.height(Dimens.SpaceS))
        DetailLine("Order ID", order.id)
        DetailLine("Placed on", formatDateTime(order.placedAt))
        DetailLine("Order type", order.type.label)
        DetailLine("Payment", "${order.paymentMethod.label} • ${order.paymentStatus.label}")
        order.deliveryAddress?.let { DetailLine("Deliver to", it) }
        if (order.instructions.isNotBlank()) DetailLine("Instructions", order.instructions)
    }
}

