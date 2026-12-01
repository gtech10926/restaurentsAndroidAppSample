package com.gtech.samplefood.ui.screens.checkout

import com.gtech.samplefood.config.BrandConfig
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RemoveShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtech.samplefood.domain.model.Address
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.domain.model.PaymentMethod
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.AppCard
import com.gtech.samplefood.ui.components.AppTopBar
import com.gtech.samplefood.ui.components.BorderedSurface
import com.gtech.samplefood.ui.components.CardTitle
import com.gtech.samplefood.ui.components.DemoChip
import com.gtech.samplefood.ui.components.EmptyState
import com.gtech.samplefood.ui.components.PrimaryButton
import com.gtech.samplefood.ui.components.VegIndicator
import com.gtech.samplefood.ui.components.rupees
import com.gtech.samplefood.ui.screens.cart.BillCard
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens

@Composable
fun CheckoutScreen(
    onBack: () -> Unit,
    onAddAddress: () -> Unit,
    onEditAddress: (Long) -> Unit,
    onDemoPayment: () -> Unit,
    onOrderPlaced: (String) -> Unit,
    onEmptyCart: () -> Unit,
) {
    val vm = appViewModel { c, _ -> CheckoutViewModel(c) }
    val state by vm.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is CheckoutEvent.OrderPlaced -> onOrderPlaced(event.orderId)
                CheckoutEvent.GoToPayment -> onDemoPayment()
            }
        }
    }

    Scaffold(
        containerColor = BrandColors.Background,
        contentWindowInsets = WindowInsets(0),
        topBar = { AppTopBar("Checkout", onBack = onBack, subtitle = BrandConfig.APP_NAME) },
        bottomBar = {
            if (state.lines.isNotEmpty()) {
                CheckoutBottomBar(
                    total = state.breakdown.total,
                    method = state.form.paymentMethod,
                    error = state.form.error,
                    placing = state.form.placing,
                    onPlace = vm::placeOrder,
                )
            }
        },
    ) { padding ->
        if (state.loaded && state.lines.isEmpty() && !state.form.placing) {
            EmptyState(
                Icons.Rounded.RemoveShoppingCart, "Nothing to check out", "Add some dishes to your cart first.",
                Modifier.padding(padding).padding(top = 48.dp), actionLabel = "Back to Home", onAction = onEmptyCart,
            )
            return@Scaffold
        }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            state = listState,
            contentPadding = PaddingValues(Dimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL),
        ) {
            item(key = "type") { OrderTypeSection(state.form.orderType, state.restaurant?.deliveryEstimate.orEmpty(), state.restaurant?.pickupEstimate.orEmpty(), vm::setOrderType) }
            item(key = "where") {
                if (state.form.orderType == OrderType.DELIVERY) {
                    AddressSection(state.addresses, state.selectedAddress?.id, vm::selectAddress, onAddAddress, onEditAddress)
                } else {
                    PickupSection(state.restaurant?.address.orEmpty(), state.restaurant?.pickupEstimate.orEmpty())
                }
            }
            item(key = "instructions") {
                InstructionsSection(state.form, vm::toggleInstruction, vm::setOtherInstructions)
            }
            item(key = "summary") { OrderSummarySection(state) }
            item(key = "payment") { PaymentSection(state.form.paymentMethod, state.form.orderType, vm::setPayment) }
            item(key = "bill") {
                BillCard(state.breakdown, deliveryLabel = if (state.form.orderType == OrderType.PICKUP) "Delivery fee (pickup)" else "Delivery fee")
            }
        }
    }
}

@Composable
private fun OrderTypeSection(selected: OrderType, deliveryEta: String, pickupEta: String, onSelect: (OrderType) -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        CardTitle("How would you like your order?")
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
            TypeOption(Icons.Rounded.TwoWheeler, "Home Delivery", deliveryEta, selected == OrderType.DELIVERY, Modifier.weight(1f)) { onSelect(OrderType.DELIVERY) }
            TypeOption(Icons.Rounded.Storefront, "Pickup", "Ready in $pickupEta", selected == OrderType.PICKUP, Modifier.weight(1f)) { onSelect(OrderType.PICKUP) }
        }
    }
}

@Composable
private fun TypeOption(icon: ImageVector, title: String, subtitle: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    BorderedSurface(selected, onClick, modifier) {
        Column(Modifier.padding(Dimens.SpaceM)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = if (selected) BrandColors.Primary else BrandColors.TextMuted)
                Spacer(Modifier.weight(1f))
                RadioButton(selected, onClick, Modifier.size(24.dp), colors = RadioButtonDefaults.colors(selectedColor = BrandColors.Primary))
            }
            Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = Dimens.SpaceS))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
        }
    }
}

@Composable
private fun AddressSection(addresses: List<Address>, selectedId: Long?, onSelect: (Long) -> Unit, onAdd: () -> Unit, onEdit: (Long) -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        CardTitle("Delivery address", icon = Icons.Rounded.LocationOn)
        if (addresses.isEmpty()) {
            Text("No saved addresses yet.", style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextMuted)
        }
        addresses.forEach { address ->
            BorderedSurface(address.id == selectedId, onClick = { onSelect(address.id) }, modifier = Modifier.fillMaxWidth().padding(bottom = Dimens.SpaceS)) {
                Row(Modifier.padding(start = Dimens.SpaceXS, top = Dimens.SpaceS, bottom = Dimens.SpaceS), verticalAlignment = Alignment.Top) {
                    RadioButton(address.id == selectedId, { onSelect(address.id) }, colors = RadioButtonDefaults.colors(selectedColor = BrandColors.Primary))
                    Column(Modifier.weight(1f).padding(top = Dimens.SpaceM)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(addressIcon(address.label), null, Modifier.size(16.dp), tint = BrandColors.Primary)
                            Text(" ${address.label}", style = MaterialTheme.typography.titleSmall)
                            if (address.isDefault) Text("  DEFAULT", style = MaterialTheme.typography.labelSmall, color = BrandColors.AccentDark)
                        }
                        Text(address.singleLine, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted, modifier = Modifier.padding(top = 2.dp))
                        Text("${address.recipientName} • ${address.phone}", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
                    }
                    TextButton(onClick = { onEdit(address.id) }) { Text("Edit", color = BrandColors.AccentDark, style = MaterialTheme.typography.labelMedium) }
                }
            }
        }
        TextButton(onClick = onAdd) {
            Icon(Icons.Rounded.Add, null, tint = BrandColors.Primary)
            Text(" Add new address", color = BrandColors.Primary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

fun addressIcon(label: String): ImageVector = when (label.lowercase()) {
    "home" -> Icons.Rounded.Home
    "work", "office" -> Icons.Rounded.Business
    else -> Icons.Rounded.LocationOn
}

@Composable
private fun PickupSection(address: String, eta: String) {
    AppCard(Modifier.fillMaxWidth()) {
        CardTitle("Pickup from restaurant", icon = Icons.Rounded.Storefront)
        Text(BrandConfig.APP_NAME, style = MaterialTheme.typography.titleSmall)
        Text(address, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
        Text(
            "Your order will be ready in about $eta. Show your order ID at the counter.",
            style = MaterialTheme.typography.bodySmall,
            color = BrandColors.Primary,
            modifier = Modifier.padding(top = Dimens.SpaceS).background(BrandColors.PrimaryTint, RoundedCornerShape(Dimens.RadiusS)).padding(Dimens.SpaceS),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InstructionsSection(form: CheckoutForm, onToggle: (Instruction) -> Unit, onOther: (String) -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        CardTitle(if (form.orderType == OrderType.DELIVERY) "Delivery instructions" else "Note for the restaurant", icon = Icons.AutoMirrored.Rounded.Notes)
        if (form.orderType == OrderType.DELIVERY) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS)) {
                Instruction.entries.forEach { i ->
                    FilterChip(
                        selected = i in form.instructions,
                        onClick = { onToggle(i) },
                        label = { Text(i.label, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrandColors.PrimaryTint, selectedLabelColor = BrandColors.Primary),
                    )
                }
            }
        }
        OutlinedTextField(
            value = form.otherInstructions,
            onValueChange = onOther,
            placeholder = { Text(if (form.orderType == OrderType.DELIVERY) "Other instructions (e.g. ring the bell twice)" else "e.g. Less oil, pack sauces separately") },
            modifier = Modifier.fillMaxWidth().padding(top = Dimens.SpaceS),
            shape = RoundedCornerShape(Dimens.RadiusM),
            supportingText = { Text("${form.otherInstructions.length}/160") },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandColors.Primary, unfocusedBorderColor = BrandColors.Divider),
            maxLines = 3,
        )
    }
}

@Composable
private fun OrderSummarySection(state: CheckoutUiState) {
    AppCard(Modifier.fillMaxWidth()) {
        CardTitle("Order summary", icon = Icons.AutoMirrored.Rounded.ReceiptLong)
        state.lines.forEach { line ->
            Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                VegIndicator(line.food.isVeg, Modifier.padding(top = 3.dp), size = 12.dp)
                Column(Modifier.weight(1f).padding(horizontal = Dimens.SpaceS)) {
                    Text("${line.quantity} × ${line.food.name}", style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (line.customisationSummary.isNotBlank()) Text(line.customisationSummary, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
                }
                Text(rupees(line.lineTotal), style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun PaymentSection(selected: PaymentMethod, type: OrderType, onSelect: (PaymentMethod) -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        CardTitle("Payment method", icon = Icons.Rounded.Payments)
        PaymentOption(Icons.Rounded.Payments, if (type == OrderType.PICKUP) "Cash at Pickup" else "Cash on Delivery", "Pay when you receive your order", false, selected == PaymentMethod.COD) { onSelect(PaymentMethod.COD) }
        PaymentOption(Icons.Rounded.QrCode2, "UPI", "Simulated UPI payment — no real money moves", true, selected == PaymentMethod.UPI) { onSelect(PaymentMethod.UPI) }
        PaymentOption(Icons.Rounded.CreditCard, "Credit / Debit Card", "Simulated card payment — no card details needed", true, selected == PaymentMethod.CARD) { onSelect(PaymentMethod.CARD) }
    }
}

@Composable
private fun PaymentOption(icon: ImageVector, title: String, subtitle: String, demo: Boolean, selected: Boolean, onClick: () -> Unit) {
    BorderedSurface(selected, onClick, Modifier.fillMaxWidth().padding(bottom = Dimens.SpaceS)) {
        Row(Modifier.padding(Dimens.SpaceM), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(if (selected) Color.White else BrandColors.Background, RoundedCornerShape(Dimens.RadiusS)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = BrandColors.Primary)
            }
            Column(Modifier.weight(1f).padding(horizontal = Dimens.SpaceM)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    if (demo) { Spacer(Modifier.width(Dimens.SpaceS)); DemoChip() }
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
            }
            RadioButton(selected, onClick, colors = RadioButtonDefaults.colors(selectedColor = BrandColors.Primary))
        }
    }
}

@Composable
private fun CheckoutBottomBar(total: Int, method: PaymentMethod, error: String?, placing: Boolean, onPlace: () -> Unit) {
    Surface(color = Color.White, shadowElevation = 16.dp, shape = RoundedCornerShape(topStart = Dimens.RadiusL, topEnd = Dimens.RadiusL)) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(Dimens.SpaceL)) {
            AnimatedVisibility(error != null) {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = Dimens.SpaceM).background(BrandColors.ErrorTint, RoundedCornerShape(Dimens.RadiusS)).padding(Dimens.SpaceM),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.ErrorOutline, null, tint = BrandColors.Error, modifier = Modifier.size(20.dp))
                    Text(error.orEmpty(), style = MaterialTheme.typography.bodySmall, color = BrandColors.TextDark, modifier = Modifier.padding(start = Dimens.SpaceS))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(rupees(total), style = MaterialTheme.typography.titleLarge)
                    Text(method.shortLabel, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
                }
                PrimaryButton(
                    if (method == PaymentMethod.COD) "Place Order" else "Proceed to Pay",
                    onPlace,
                    loading = placing,
                    icon = if (method == PaymentMethod.COD) Icons.Rounded.DeliveryDining else null,
                )
            }
        }
    }
}
