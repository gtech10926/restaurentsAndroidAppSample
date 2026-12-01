package com.gtech.samplefood.ui.screens.info

import com.gtech.samplefood.config.BrandConfig
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.gtech.samplefood.data.mock.MockData
import com.gtech.samplefood.ui.components.AppCard
import com.gtech.samplefood.ui.components.AppTopBar
import com.gtech.samplefood.ui.components.CardTitle
import com.gtech.samplefood.ui.components.ContactRestaurantDialog
import com.gtech.samplefood.ui.components.DemoNotice
import com.gtech.samplefood.ui.components.Hairline
import com.gtech.samplefood.ui.components.SecondaryButton
import com.gtech.samplefood.ui.components.BrandLogo
import com.gtech.samplefood.ui.components.WhatsAppPreviewDialog
import com.gtech.samplefood.ui.navigation.InfoPage
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

private data class Credit(val image: String, val author: String, val license: String)

@Composable
fun InfoScreen(page: InfoPage, onBack: () -> Unit) {
    val title = when (page) {
        InfoPage.ABOUT -> "About Restaurant"
        InfoPage.PRIVACY -> "Privacy Policy"
        InfoPage.TERMS -> "Terms & Conditions"
        InfoPage.HELP -> "Help & Support"
    }
    Scaffold(
        containerColor = BrandColors.Background,
        contentWindowInsets = WindowInsets(0),
        topBar = { AppTopBar(title, onBack) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(Dimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL),
        ) {
            when (page) {
                InfoPage.ABOUT -> AboutContent()
                InfoPage.PRIVACY -> LegalContent(privacySections)
                InfoPage.TERMS -> LegalContent(termsSections)
                InfoPage.HELP -> HelpContent()
            }
        }
    }
}

@Composable
private fun AboutContent() {
    val r = MockData.restaurant
    AppCard(Modifier.fillMaxWidth()) {
        BrandLogo(markSize = 52.dp, titleSize = 26.sp)
        Text(r.tagline, style = MaterialTheme.typography.titleMedium, color = BrandColors.AccentDark, modifier = Modifier.padding(top = Dimens.SpaceL))
        Text(
            BrandConfig.ABOUT,
            style = MaterialTheme.typography.bodyMedium,
            color = BrandColors.TextMuted,
            modifier = Modifier.padding(top = Dimens.SpaceS),
        )
        Hairline(Modifier.padding(vertical = Dimens.SpaceL))
        KeyValue("Cuisine", BrandConfig.CUISINE)
        KeyValue("Address", r.address)
        KeyValue("Phone", r.phone)
        KeyValue("Email", r.email)
        KeyValue("Hours", "${r.openingTime} – ${r.closingTime}, all days")
        KeyValue("Delivery", "${r.deliveryEstimate} • Fee ₹${r.deliveryFee}, free above ₹${r.freeDeliveryAbove}")
        KeyValue("Minimum order", "₹${r.minimumOrderValue} for delivery")
        KeyValue("Rating", "%.1f ★ (%,d reviews)".format(r.rating, r.ratingCount))
    }
    DemoNotice(Modifier.fillMaxWidth())
    AppCard(Modifier.fillMaxWidth()) {
        CardTitle("About this demo")
        Text(
            "Built by G-TECH to show restaurant owners what their own branded ordering app can look like. " +
                "Everything runs on this device: there is no backend, no payment gateway, and no SMS, WhatsApp or push messaging.",
            style = MaterialTheme.typography.bodyMedium,
            color = BrandColors.TextMuted,
        )
        KeyValue("Version", "1.0.0 (demo)")
        KeyValue("Developer", "G-TECH")
    }
    PhotoCredits()
}

@Composable
private fun PhotoCredits() {
    val context = LocalContext.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    val credits by produceState(emptyList<Credit>()) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val json = context.assets.open("image_credits.json").bufferedReader().use { it.readText() }
                val array = JSONArray(json)
                (0 until array.length()).map { i ->
                    val o = array.getJSONObject(i)
                    Credit(o.getString("image"), o.optString("author").ifBlank { "Unknown" }, o.optString("license"))
                }
            }.getOrDefault(emptyList())
        }
    }
    AppCard(Modifier.fillMaxWidth().animateContentSize()) {
        Row(Modifier.fillMaxWidth().clickable { expanded = !expanded }, verticalAlignment = Alignment.CenterVertically) {
            CardTitle("Photo credits", Modifier.weight(1f), icon = Icons.Rounded.PhotoLibrary)
            Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, if (expanded) "Collapse" else "Expand")
        }
        Text(
            "Food photography from Wikimedia Commons contributors, used under Creative Commons licences. Images illustrate fictional menu items.",
            style = MaterialTheme.typography.bodySmall,
            color = BrandColors.TextMuted,
        )
        if (expanded) {
            credits.forEach { c ->
                Text(
                    "${c.image.removeSuffix(".webp").removePrefix("food_").removePrefix("hero_").replace('_', ' ')} — ${c.author} (${c.license})",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = Dimens.SpaceS),
                )
            }
        }
    }
}

@Composable
private fun KeyValue(key: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(top = Dimens.SpaceS)) {
        Text(key, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted, modifier = Modifier.weight(0.35f))
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.65f))
    }
}

private val privacySections = listOf(
    "Demo notice" to MockData.DEMO_DISCLAIMER,
    "Information we use" to "This demo uses only fictional demo data. Any address or note you type is stored locally on this device and is never uploaded.",
    "Payments" to "No real payments are processed. The app never asks for, collects or stores card numbers, UPI PINs or bank credentials.",
    "Messages" to "No SMS, WhatsApp messages or push notifications are sent. In-app notifications are generated locally.",
    "Your choices" to "You can delete saved addresses at any time, and reset all demo data from Profile → Reset demo data.",
    "Production version" to "A live version for a real restaurant would include a full privacy policy prepared for that business.",
)

private val termsSections = listOf(
    "Demo use only" to "This application is a sales demonstration by G-TECH. It does not accept real orders and creates no obligation for any restaurant.",
    "Menu and prices" to "All dishes, prices, offers and ratings are illustrative values, not real menu prices of any restaurant.",
    "Orders" to "Orders placed in the demo are simulated, stored only on this device, and are never sent to a kitchen.",
    "Coupons" to "Demo coupons (WELCOME20, WEEKEND10, FIRSTORDER) only work inside this demo.",
    "Photography" to "Food photos are used under Creative Commons licences; see About → Photo credits.",
)

@Composable
private fun LegalContent(sections: List<Pair<String, String>>) {
    DemoNotice(Modifier.fillMaxWidth(), showDisclaimer = false)
    sections.forEach { (heading, body) ->
        AppCard(Modifier.fillMaxWidth()) {
            Text(heading, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextMuted, modifier = Modifier.padding(top = Dimens.SpaceS))
        }
    }
    Text("Last updated: 1 December 2026", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
}

private val faqs = listOf(
    "How do I track my order?" to "Go to My Orders and tap Track Order. In this demo, statuses advance automatically every ~20 seconds, or you can use the demo controls.",
    "Can I cancel an order?" to "Yes — while the order is still in 'Order Placed' status. Open the order and tap Cancel Order.",
    "How do coupons work?" to "Enter a code such as WELCOME20 in your cart. The discount is applied if your order meets the minimum value.",
    "Is delivery free?" to "Delivery is free on orders above ₹499. Choose Pickup at checkout to skip the delivery fee entirely.",
    "Is my payment secure?" to "This is a demo: UPI and card payments are simulated and no payment details are ever requested.",
    "How do I change my address?" to "Profile → Saved addresses lets you add, edit, delete or set a default address.",
)

@Composable
private fun HelpContent() {
    var showContact by remember { mutableStateOf(false) }
    var showWhatsApp by remember { mutableStateOf(false) }
    var openIndex by rememberSaveable { mutableStateOf(0) }
    Text("Frequently asked questions", style = MaterialTheme.typography.headlineSmall)
    faqs.forEachIndexed { index, (q, a) ->
        AppCard(Modifier.fillMaxWidth().animateContentSize(), onClick = { openIndex = if (openIndex == index) -1 else index }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(q, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Icon(if (openIndex == index) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, null, tint = BrandColors.TextMuted)
            }
            if (openIndex == index) Text(a, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextMuted, modifier = Modifier.padding(top = Dimens.SpaceS))
        }
    }
    AppCard(Modifier.fillMaxWidth()) {
        CardTitle("Still need help?")
        Text("Our team is available ${MockData.restaurant.openingTime} – ${MockData.restaurant.closingTime}.", style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextMuted)
        Row(Modifier.padding(top = Dimens.SpaceM), horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
            SecondaryButton("Call", { showContact = true }, Modifier.weight(1f), icon = Icons.Rounded.Call)
            SecondaryButton("WhatsApp", { showWhatsApp = true }, Modifier.weight(1f), icon = Icons.AutoMirrored.Rounded.Chat)
        }
    }
    if (showContact) ContactRestaurantDialog(onDismiss = { showContact = false })
    if (showWhatsApp) WhatsAppPreviewDialog("Hi ${BrandConfig.APP_NAME}, I need help with my order.", onDismiss = { showWhatsApp = false })
}

private val Int.sp get() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)
