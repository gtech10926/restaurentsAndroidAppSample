package com.gtech.samplefood.ui.screens.orders

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.AppCard
import com.gtech.samplefood.ui.components.DemoNotice
import com.gtech.samplefood.ui.components.Hairline
import com.gtech.samplefood.ui.components.PrimaryButton
import com.gtech.samplefood.ui.components.SecondaryButton
import com.gtech.samplefood.ui.components.formatDateTime
import com.gtech.samplefood.ui.components.formatTime
import com.gtech.samplefood.ui.components.rupees
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.launch

@Composable
fun ConfirmationScreen(onTrack: (String) -> Unit, onHome: () -> Unit) {
    val vm = appViewModel { c, s -> OrderDetailViewModel(c, s) }
    val load by vm.state.collectAsStateWithLifecycle()
    BackHandler(onBack = onHome)

    val order = (load as? OrderLoad.Loaded)?.order
    if (order == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = BrandColors.Primary) }
        return
    }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(Dimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(Dimens.SpaceXL))
        SuccessCheck()
        Spacer(Modifier.height(Dimens.SpaceXL))
        Text("Order placed!", style = MaterialTheme.typography.displaySmall, color = BrandColors.Primary)
        Text(
            if (order.type == OrderType.DELIVERY) "Thank you! Your food is being prepared and will be at your door soon."
            else "Thank you! We'll let you know as soon as your order is ready for pickup.",
            style = MaterialTheme.typography.bodyMedium,
            color = BrandColors.TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Dimens.SpaceS, start = Dimens.SpaceL, end = Dimens.SpaceL),
        )
        Spacer(Modifier.height(Dimens.SpaceXXL))
        Column(Modifier.widthIn(max = Dimens.ContentMaxWidth), verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL)) {
            SummaryCard(order)
            OrderItemsCard(order, vm::imageFor, showBill = false)
            DemoNotice(Modifier.fillMaxWidth())
            PrimaryButton("Track Order", { onTrack(order.id) }, Modifier.fillMaxWidth(), icon = Icons.Rounded.MyLocation)
            SecondaryButton("Back to Home", onHome, Modifier.fillMaxWidth(), icon = Icons.Rounded.Home)
        }
    }
}

@Composable
private fun SummaryCard(order: Order) {
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ORDER ID", style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted)
                Text(order.id, style = MaterialTheme.typography.headlineMedium, color = BrandColors.Primary)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(if (order.type == OrderType.DELIVERY) "ARRIVING BY" else "READY BY", style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted)
                Text(formatTime(order.estimatedReadyAt), style = MaterialTheme.typography.headlineMedium, color = BrandColors.AccentDark)
            }
        }
        Hairline(Modifier.padding(vertical = Dimens.SpaceM))
        DetailLine("Placed on", formatDateTime(order.placedAt))
        DetailLine("Order type", order.type.label)
        DetailLine("Payment", "${order.paymentMethod.label} • ${order.paymentStatus.label}")
        DetailLine("Estimated time", "${order.etaMinutes} minutes")
        order.deliveryAddress?.let { DetailLine("Deliver to", it) }
        DetailLine("Amount", rupees(order.total), strong = true)
    }
}

@Composable
internal fun DetailLine(label: String, value: String, strong: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted, modifier = Modifier.weight(0.4f))
        Text(
            value,
            style = if (strong) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.6f),
        )
    }
}

/** Animated success badge: a ring pops in, then the tick draws itself. */
@Composable
private fun SuccessCheck() {
    val scale = remember { Animatable(0f) }
    val tick = remember { Animatable(0f) }
    val halo = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        launch { halo.animateTo(1.25f, tween(900, easing = FastOutSlowInEasing)) }
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        tick.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
    }
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
        Box(
            Modifier.size(120.dp).graphicsLayer { scaleX = halo.value; scaleY = halo.value; alpha = (1.3f - halo.value).coerceIn(0f, 0.6f) }
                .background(BrandColors.SuccessTint, RoundedCornerShape(percent = 50)),
        )
        Canvas(Modifier.size(104.dp).graphicsLayer { scaleX = scale.value; scaleY = scale.value }) {
            drawCircle(BrandColors.Primary)
            val path = Path().apply {
                moveTo(size.width * 0.28f, size.height * 0.52f)
                lineTo(size.width * 0.44f, size.height * 0.67f)
                lineTo(size.width * 0.73f, size.height * 0.37f)
            }
            val measure = PathMeasure().apply { setPath(path, false) }
            val partial = Path()
            measure.getSegment(0f, measure.length * tick.value, partial, true)
            drawPath(partial, BrandColors.Accent, style = Stroke(width = size.width * 0.085f, cap = StrokeCap.Round))
        }
    }
}
