package com.gtech.samplefood.ui.screens.checkout

import com.gtech.samplefood.config.BrandConfig
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtech.samplefood.ui.components.countLabel
import com.gtech.samplefood.domain.model.CheckoutDraft
import com.gtech.samplefood.domain.model.PaymentMethod
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.AppCard
import com.gtech.samplefood.ui.components.AppTopBar
import com.gtech.samplefood.ui.components.DemoNotice
import com.gtech.samplefood.ui.components.EmptyState
import com.gtech.samplefood.ui.components.PrimaryButton
import com.gtech.samplefood.ui.components.SecondaryButton
import com.gtech.samplefood.ui.components.rupees
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlin.random.Random

@Composable
fun PaymentScreen(onBack: () -> Unit, onPaid: (String) -> Unit) {
    val vm = appViewModel { c, _ -> PaymentViewModel(c) }
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.orderPlaced.collect(onPaid) }
    val processing = state.phase == PaymentPhase.PROCESSING
    BackHandler(enabled = processing) { /* block back while "processing" */ }

    Scaffold(
        containerColor = BrandColors.Background,
        contentWindowInsets = WindowInsets(0),
        topBar = { AppTopBar("Demo Payment", onBack = if (processing) null else onBack, subtitle = "No real payment is processed") },
    ) { padding ->
        val draft = state.draft
        if (draft == null) {
            EmptyState(Icons.Rounded.ErrorOutline, "No pending payment", "Please return to checkout and try again.", Modifier.padding(padding), actionLabel = "Back", onAction = onBack)
            return@Scaffold
        }
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(Dimens.ScreenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL),
        ) {
            DemoNotice(Modifier.fillMaxWidth().widthIn(max = Dimens.ContentMaxWidth))
            AmountCard(draft)
            AnimatedContent(state.phase, label = "paymentPhase") { phase ->
                when (phase) {
                    PaymentPhase.READY -> ReadyContent(draft, onSuccess = { vm.simulate(true) }, onFailure = { vm.simulate(false) })
                    PaymentPhase.PROCESSING -> ProcessingContent()
                    PaymentPhase.FAILED -> FailedContent(onRetry = vm::retry, onCash = vm::payWithCashInstead, onBack = onBack)
                }
            }
        }
    }
}

@Composable
private fun AmountCard(draft: CheckoutDraft) {
    AppCard(Modifier.fillMaxWidth().widthIn(max = Dimens.ContentMaxWidth)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Amount to pay", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
                Text(rupees(draft.breakdown.total), style = MaterialTheme.typography.displaySmall, color = BrandColors.Primary)
                Text("${countLabel(draft.breakdown.itemCount, "item")} • ${draft.type.label} • ${draft.paymentMethod.label}", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
            }
            Icon(Icons.Rounded.Lock, null, tint = BrandColors.Success)
        }
    }
}

@Composable
private fun ReadyContent(draft: CheckoutDraft, onSuccess: () -> Unit, onFailure: () -> Unit) {
    Column(Modifier.fillMaxWidth().widthIn(max = Dimens.ContentMaxWidth), verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL)) {
        if (draft.paymentMethod == PaymentMethod.UPI) UpiDemoCard() else CardDemoVisual()
        Text(
            "This is a simulated payment screen for demonstration. No card number, UPI PIN or bank credential is requested, collected or stored.",
            style = MaterialTheme.typography.bodySmall,
            color = BrandColors.TextMuted,
            textAlign = TextAlign.Center,
        )
        PrimaryButton("Simulate Successful Payment", onSuccess, Modifier.fillMaxWidth(), icon = Icons.Rounded.CheckCircle)
        SecondaryButton("Simulate Failed Payment", onFailure, Modifier.fillMaxWidth(), icon = Icons.Rounded.ErrorOutline)
    }
}

@Composable
private fun UpiDemoCard() {
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DemoQr(Modifier.size(120.dp))
            Column(Modifier.padding(start = Dimens.SpaceL)) {
                Text("Scan & pay (demo)", style = MaterialTheme.typography.titleMedium)
                Text("Pay to", style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted, modifier = Modifier.padding(top = Dimens.SpaceS))
                Text(BrandConfig.DEMO_UPI_ID, style = MaterialTheme.typography.titleSmall, color = BrandColors.Primary)
                Text("Demo UPI ID — not a real account", style = MaterialTheme.typography.bodySmall, color = BrandColors.AccentDark)
            }
        }
    }
}

/** Decorative, deterministic QR-like pattern. It does not encode any payment data. */
@Composable
private fun DemoQr(modifier: Modifier) {
    Box(modifier.background(Color.White, RoundedCornerShape(Dimens.RadiusS)).border(1.dp, BrandColors.Divider, RoundedCornerShape(Dimens.RadiusS)).padding(8.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val n = 21
            val cell = size.minDimension / n
            val random = Random(2026)
            fun finder(x: Int, y: Int) {
                drawRect(BrandColors.TextDark, Offset(x * cell, y * cell), Size(cell * 7, cell * 7))
                drawRect(Color.White, Offset((x + 1) * cell, (y + 1) * cell), Size(cell * 5, cell * 5))
                drawRect(BrandColors.TextDark, Offset((x + 2) * cell, (y + 2) * cell), Size(cell * 3, cell * 3))
            }
            for (i in 0 until n) for (j in 0 until n) {
                val inFinder = (i < 8 && j < 8) || (i > n - 9 && j < 8) || (i < 8 && j > n - 9)
                if (!inFinder && random.nextFloat() > 0.55f) drawRect(BrandColors.TextDark, Offset(i * cell, j * cell), Size(cell, cell))
            }
            finder(0, 0); finder(n - 7, 0); finder(0, n - 7)
        }
        Icon(Icons.Rounded.Science, null, Modifier.align(Alignment.Center).background(Color.White, CircleShape).padding(4.dp).size(18.dp), tint = BrandColors.Accent)
    }
}

@Composable
private fun CardDemoVisual() {
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1.6f)
            .background(Brush.linearGradient(listOf(BrandColors.PrimaryLight, BrandColors.PrimaryDark)), RoundedCornerShape(Dimens.RadiusL))
            .padding(Dimens.SpaceXL),
    ) {
        Text("DEMO CARD", style = MaterialTheme.typography.labelMedium, color = BrandColors.Accent, letterSpacing = 3.sp)
        Box(Modifier.align(Alignment.TopEnd).size(44.dp, 32.dp).background(BrandColors.Accent.copy(alpha = 0.85f), RoundedCornerShape(6.dp)))
        Column(Modifier.align(Alignment.BottomStart)) {
            Text("••••  ••••  ••••  0000", fontFamily = FontFamily.Monospace, fontSize = 20.sp, color = Color.White, letterSpacing = 1.sp)
            Spacer(Modifier.height(Dimens.SpaceM))
            Row {
                Column(Modifier.weight(1f)) {
                    Text("CARD HOLDER", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    Text("SAMPLE CUSTOMER", style = MaterialTheme.typography.titleSmall, color = Color.White)
                }
                Column {
                    Text("VALID", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    Text("••/••", style = MaterialTheme.typography.titleSmall, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun ProcessingContent() {
    Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(Modifier.size(56.dp), color = BrandColors.Primary, strokeWidth = 4.dp)
        Text("Processing demo payment…", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = Dimens.SpaceXL))
        Text("Please don't close the app", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
    }
}

@Composable
private fun FailedContent(onRetry: () -> Unit, onCash: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxWidth().widthIn(max = Dimens.ContentMaxWidth), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
        Box(Modifier.size(88.dp).background(BrandColors.ErrorTint, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.ErrorOutline, null, Modifier.size(48.dp), tint = BrandColors.Error)
        }
        Text("Payment failed", style = MaterialTheme.typography.headlineMedium)
        Text(
            "This simulated payment was declined. No money was deducted. You can try again or pay with cash instead.",
            style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextMuted, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(Dimens.SpaceS))
        PrimaryButton("Try Again", onRetry, Modifier.fillMaxWidth(), icon = Icons.Rounded.Refresh)
        SecondaryButton("Pay with Cash Instead", onCash, Modifier.fillMaxWidth(), icon = Icons.Rounded.Payments)
        TextButton(onClick = onBack) { Text("Back to checkout", color = BrandColors.TextMuted) }
    }
}
