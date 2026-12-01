package com.gtech.samplefood.ui.screens.cart

import com.gtech.samplefood.config.BrandConfig
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RemoveShoppingCart
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtech.samplefood.ui.components.countLabel
import com.gtech.samplefood.domain.model.CartLine
import com.gtech.samplefood.domain.model.Coupon
import com.gtech.samplefood.domain.model.PriceBreakdown
import com.gtech.samplefood.ui.common.LocalSnackbar
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.AppCard
import com.gtech.samplefood.ui.components.AppTopBar
import com.gtech.samplefood.ui.components.CardTitle
import com.gtech.samplefood.ui.components.ConfirmDialog
import com.gtech.samplefood.ui.components.EmptyState
import com.gtech.samplefood.ui.components.FoodImage
import com.gtech.samplefood.ui.components.Hairline
import com.gtech.samplefood.ui.components.PriceRow
import com.gtech.samplefood.ui.components.PrimaryButton
import com.gtech.samplefood.ui.components.QuantityStepper
import com.gtech.samplefood.ui.components.SecondaryButton
import com.gtech.samplefood.ui.components.VegIndicator
import com.gtech.samplefood.ui.components.WhatsAppPreviewDialog
import com.gtech.samplefood.ui.components.rupees
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.launch

@Composable
fun CartScreen(onBack: () -> Unit, onContinueShopping: () -> Unit, onCheckout: () -> Unit) {
    val vm = appViewModel { c, _ -> CartViewModel(c) }
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbar.current
    val scope = rememberCoroutineScope()
    var pendingRemove by remember { mutableStateOf<CartLine?>(null) }
    var confirmClear by remember { mutableStateOf(false) }
    var showWhatsApp by remember { mutableStateOf(false) }

    fun removeWithUndo(line: CartLine) {
        vm.remove(line)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            if (snackbar.showSnackbar("Removed ${line.food.name}", "UNDO") == SnackbarResult.ActionPerformed) vm.restore(line)
        }
    }

    Scaffold(
        containerColor = BrandColors.Background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            AppTopBar(
                "Your Cart",
                onBack = onBack,
                subtitle = if (state.lines.isNotEmpty()) countLabel(state.breakdown.itemCount, "item") else null,
                actions = {
                    if (state.lines.isNotEmpty()) IconButton(onClick = { confirmClear = true }) { Icon(Icons.Rounded.DeleteOutline, "Clear cart") }
                },
            )
        },
        bottomBar = {
            if (state.lines.isNotEmpty()) CartBottomBar(state.breakdown.total, onContinueShopping, onCheckout)
        },
    ) { padding ->
        when {
            !state.loaded -> Box(Modifier.fillMaxSize())
            state.isEmpty -> EmptyState(
                Icons.Rounded.RemoveShoppingCart,
                "Your cart is empty",
                "Looks like you haven't added anything yet. Explore our menu and find something delicious.",
                Modifier.padding(padding).padding(top = 48.dp),
                actionLabel = "Browse Menu",
                onAction = onContinueShopping,
            )
            else -> LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(Dimens.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL),
            ) {
                item(key = "items") {
                    AppCard(Modifier.fillMaxWidth()) {
                        CardTitle("Your items", icon = Icons.Rounded.ShoppingBag)
                        state.lines.forEachIndexed { index, line ->
                            if (index > 0) Hairline(Modifier.padding(vertical = Dimens.SpaceM))
                            CartLineRow(
                                line,
                                onDecrease = { if (line.quantity == 1) pendingRemove = line else vm.changeQuantity(line, -1) },
                                onIncrease = { vm.changeQuantity(line, 1) },
                                onRemove = { removeWithUndo(line) },
                            )
                        }
                        TextButton(onClick = onContinueShopping, modifier = Modifier.padding(top = Dimens.SpaceS)) {
                            Text("+ Add more items", color = BrandColors.AccentDark, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                item(key = "coupon") {
                    CouponCard(state, vm::setCouponInput, { vm.applyCoupon() }, vm::applyCoupon, vm::removeCoupon)
                }
                item(key = "bill") { BillCard(state.breakdown) }
                item(key = "whatsapp") {
                    Surface(
                        onClick = { showWhatsApp = true },
                        shape = RoundedCornerShape(Dimens.RadiusL),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BrandColors.Divider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(Modifier.padding(Dimens.SpaceL), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, null, tint = Color(0xFF1F8F55))
                            Column(Modifier.weight(1f).padding(start = Dimens.SpaceM)) {
                                Text("Prefer WhatsApp?", style = MaterialTheme.typography.titleSmall)
                                Text("Preview how an order message would look (demo)", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }

    pendingRemove?.let { line ->
        ConfirmDialog(
            title = "Remove item?",
            message = "Remove ${line.food.name} from your cart?",
            confirmLabel = "Remove",
            destructive = true,
            icon = Icons.Rounded.DeleteOutline,
            onConfirm = { pendingRemove = null; removeWithUndo(line) },
            onDismiss = { pendingRemove = null },
        )
    }
    if (confirmClear) {
        ConfirmDialog(
            title = "Clear cart?",
            message = "All ${countLabel(state.breakdown.itemCount, "item")} and any applied coupon will be removed.",
            confirmLabel = "Clear cart",
            destructive = true,
            icon = Icons.Rounded.RemoveShoppingCart,
            onConfirm = { confirmClear = false; vm.clear() },
            onDismiss = { confirmClear = false },
        )
    }
    if (showWhatsApp) {
        val message = buildString {
            appendLine("Hello ${BrandConfig.APP_NAME}! I'd like to order:")
            state.lines.forEach { appendLine("• ${it.quantity} × ${it.food.name}" + if (it.customisationSummary.isNotBlank()) " (${it.customisationSummary})" else "") }
            append("Total: ${rupees(state.breakdown.total)}")
        }
        WhatsAppPreviewDialog(message, onDismiss = { showWhatsApp = false })
    }
}

@Composable
private fun CartLineRow(line: CartLine, onDecrease: () -> Unit, onIncrease: () -> Unit, onRemove: () -> Unit) {
    Row(verticalAlignment = Alignment.Top) {
        FoodImage(line.food.imageRes, line.food.name, Modifier.size(72.dp).clip(RoundedCornerShape(Dimens.RadiusM)))
        Column(Modifier.weight(1f).padding(horizontal = Dimens.SpaceM)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VegIndicator(line.food.isVeg, size = 12.dp)
                Text(
                    line.food.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
            if (line.customisationSummary.isNotBlank()) {
                Text(line.customisationSummary, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted, modifier = Modifier.padding(top = 2.dp))
            }
            Text("${rupees(line.unitPrice)} each", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted, modifier = Modifier.padding(top = 2.dp))
            TextButton(onClick = onRemove, contentPadding = PaddingValues(0.dp), modifier = Modifier.height(32.dp)) {
                Text("Remove", style = MaterialTheme.typography.labelMedium, color = BrandColors.Error)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            QuantityStepper(line.quantity, onDecrease, onIncrease, canIncrease = line.quantity < 20)
            Text(rupees(line.lineTotal), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = Dimens.SpaceS))
        }
    }
}

@Composable
private fun CouponCard(
    state: CartUiState,
    onInput: (String) -> Unit,
    onApplyInput: () -> Unit,
    onApplyCode: (String) -> Unit,
    onRemove: () -> Unit,
) {
    val applied = state.breakdown.appliedCoupon
    AppCard(Modifier.fillMaxWidth()) {
        CardTitle("Offers & Coupons", icon = Icons.Rounded.LocalOffer)
        if (applied != null) {
            val usable = state.breakdown.discount > 0
            Row(
                Modifier.fillMaxWidth()
                    .background(if (usable) BrandColors.SuccessTint else BrandColors.AccentTint, RoundedCornerShape(Dimens.RadiusM))
                    .padding(start = Dimens.SpaceM, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (usable) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline, null, tint = if (usable) BrandColors.Success else BrandColors.AccentDark)
                Column(Modifier.weight(1f).padding(start = Dimens.SpaceM)) {
                    Text("'${applied.code}' applied", style = MaterialTheme.typography.titleSmall)
                    Text(
                        if (usable) "You save ${rupees(state.breakdown.discount)} on this order" else state.breakdown.couponMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (usable) BrandColors.Success else BrandColors.AccentDark,
                    )
                }
                TextButton(onClick = onRemove) { Text("Remove", color = BrandColors.Error, style = MaterialTheme.typography.labelMedium) }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.couponInput,
                    onValueChange = onInput,
                    placeholder = { Text("Enter coupon code") },
                    singleLine = true,
                    isError = state.couponFeedback?.success == false,
                    shape = RoundedCornerShape(Dimens.RadiusM),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onApplyInput() }),
                    visualTransformation = UppercaseTransformation,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandColors.Primary, unfocusedBorderColor = BrandColors.Divider),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(Dimens.SpaceS))
                PrimaryButton("Apply", onApplyInput, enabled = state.couponInput.isNotBlank())
            }
        }
        AnimatedVisibility(state.couponFeedback != null) {
            state.couponFeedback?.let {
                Text(
                    it.message,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (it.success) BrandColors.Success else BrandColors.Error,
                    modifier = Modifier.padding(top = Dimens.SpaceS),
                )
            }
        }
        if (applied == null) {
            Text("Available offers", style = MaterialTheme.typography.labelMedium, color = BrandColors.TextMuted, modifier = Modifier.padding(top = Dimens.SpaceL, bottom = Dimens.SpaceS))
            state.coupons.forEach { CouponOption(it, state.breakdown.subtotal) { onApplyCode(it.code) } }
        }
    }
}

@Composable
private fun CouponOption(coupon: Coupon, subtotal: Int, onApply: () -> Unit) {
    val shortBy = coupon.minOrderValue - subtotal
    Row(
        Modifier.fillMaxWidth().padding(bottom = Dimens.SpaceS)
            .border(1.dp, BrandColors.Divider, RoundedCornerShape(Dimens.RadiusM))
            .padding(start = Dimens.SpaceM),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = Dimens.SpaceM)) {
            Text(
                coupon.code,
                style = MaterialTheme.typography.labelLarge,
                color = BrandColors.Primary,
                modifier = Modifier.background(BrandColors.PrimaryTint, RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 2.dp),
            )
            Text(coupon.description, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted, modifier = Modifier.padding(top = 4.dp))
            if (shortBy > 0) Text("Add ${rupees(shortBy)} more to unlock", style = MaterialTheme.typography.labelSmall, color = BrandColors.AccentDark)
        }
        TextButton(onClick = onApply, enabled = shortBy <= 0) {
            Text("APPLY", style = MaterialTheme.typography.labelLarge, color = if (shortBy <= 0) BrandColors.AccentDark else BrandColors.Outline)
        }
    }
}

@Composable
fun BillCard(breakdown: PriceBreakdown, modifier: Modifier = Modifier, deliveryLabel: String = "Delivery fee") {
    AppCard(modifier.fillMaxWidth()) {
        CardTitle("Bill details", icon = Icons.AutoMirrored.Rounded.ReceiptLong)
        PriceRow("Item total", rupees(breakdown.subtotal))
        if (breakdown.discount > 0) {
            PriceRow("Coupon discount (${breakdown.appliedCoupon?.code})", "−" + rupees(breakdown.discount), valueColor = BrandColors.Success)
        }
        PriceRow("Taxes (GST 5%)", rupees(breakdown.tax))
        PriceRow(
            deliveryLabel,
            if (breakdown.deliveryFee == 0) "FREE" else rupees(breakdown.deliveryFee),
            valueColor = if (breakdown.deliveryFee == 0) BrandColors.Success else BrandColors.TextDark,
            note = if (breakdown.deliveryFee == 0 && deliveryLabel == "Delivery fee") "Free delivery on orders above ₹499" else null,
        )
        Hairline(Modifier.padding(vertical = Dimens.SpaceS))
        PriceRow("To pay", rupees(breakdown.total), emphasise = true)
        if (breakdown.discount > 0) {
            Text(
                "You're saving ${rupees(breakdown.discount)} on this order",
                style = MaterialTheme.typography.labelMedium,
                color = BrandColors.Success,
                modifier = Modifier.fillMaxWidth().padding(top = Dimens.SpaceS).background(BrandColors.SuccessTint, RoundedCornerShape(Dimens.RadiusS)).padding(Dimens.SpaceS),
            )
        }
    }
}

@Composable
private fun CartBottomBar(total: Int, onContinue: () -> Unit, onCheckout: () -> Unit) {
    Surface(color = Color.White, shadowElevation = 16.dp, shape = RoundedCornerShape(topStart = Dimens.RadiusL, topEnd = Dimens.RadiusL)) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(Dimens.SpaceL)) {
            Row(Modifier.padding(bottom = Dimens.SpaceM), verticalAlignment = Alignment.CenterVertically) {
                Text("Total payable", style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextMuted, modifier = Modifier.weight(1f))
                Text(rupees(total), style = MaterialTheme.typography.titleLarge)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
                SecondaryButton("Continue Shopping", onContinue, Modifier.weight(1f))
                PrimaryButton("Checkout", onCheckout, Modifier.weight(1f))
            }
        }
    }
}

private object UppercaseTransformation : androidx.compose.ui.text.input.VisualTransformation {
    override fun filter(text: androidx.compose.ui.text.AnnotatedString) = androidx.compose.ui.text.input.TransformedText(
        androidx.compose.ui.text.AnnotatedString(text.text.uppercase()),
        androidx.compose.ui.text.input.OffsetMapping.Identity,
    )
}
