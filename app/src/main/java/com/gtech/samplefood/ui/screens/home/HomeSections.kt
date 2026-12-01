package com.gtech.samplefood.ui.screens.home

import com.gtech.samplefood.config.BrandConfig
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gtech.samplefood.data.mock.MockData
import com.gtech.samplefood.domain.model.Address
import com.gtech.samplefood.domain.model.Banner
import com.gtech.samplefood.domain.model.Category
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.Restaurant
import com.gtech.samplefood.ui.common.LocalFoodActions
import com.gtech.samplefood.ui.components.AppCard
import com.gtech.samplefood.ui.components.DemoNotice
import com.gtech.samplefood.ui.components.FeatureFoodCard
import com.gtech.samplefood.ui.components.FoodImage
import com.gtech.samplefood.ui.components.Hairline
import com.gtech.samplefood.ui.components.IconCircle
import com.gtech.samplefood.ui.components.PagerDots
import com.gtech.samplefood.ui.components.SecondaryButton
import com.gtech.samplefood.ui.components.SectionHeader
import com.gtech.samplefood.ui.components.BrandLogoMark
import com.gtech.samplefood.ui.components.formatTime
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.delay

@Composable
internal fun HomeHeader(
    address: Address?,
    unread: Int,
    customerName: String,
    onAddress: () -> Unit,
    onNotifications: () -> Unit,
    onProfile: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(start = Dimens.ScreenPadding, end = Dimens.SpaceS, top = Dimens.SpaceM),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandLogoMark(44.dp)
        Column(
            Modifier.weight(1f).padding(start = Dimens.SpaceS).clip(RoundedCornerShape(Dimens.RadiusS)).clickable(onClick = onAddress).padding(horizontal = Dimens.SpaceXS, vertical = 2.dp),
        ) {
            Text("Delivering to", style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, null, Modifier.size(16.dp), tint = BrandColors.Accent)
                Text(
                    address?.let { "${it.label}, ${it.line1}" } ?: "Add delivery address",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false).padding(start = 2.dp),
                )
                Icon(Icons.Rounded.KeyboardArrowDown, "Change address", Modifier.size(18.dp))
            }
        }
        IconButton(onClick = onNotifications) {
            BadgedBox(badge = { if (unread > 0) Badge(containerColor = BrandColors.Accent, contentColor = BrandColors.TextDark) { Text("$unread") } }) {
                Icon(Icons.Rounded.Notifications, "Notifications", tint = BrandColors.TextDark)
            }
        }
        Surface(onClick = onProfile, shape = CircleShape, color = BrandColors.Primary, modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(customerName.take(1), style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
        }
        Spacer(Modifier.width(Dimens.SpaceS))
    }
    Text(
        "Hungry, $customerName?",
        style = MaterialTheme.typography.headlineLarge,
        color = BrandColors.Primary,
        modifier = Modifier.padding(start = Dimens.ScreenPadding, end = Dimens.ScreenPadding, top = Dimens.SpaceXL),
    )
    Text(
        "Fresh Indian food, cooked to order.",
        style = MaterialTheme.typography.bodyMedium,
        color = BrandColors.TextMuted,
        modifier = Modifier.padding(horizontal = Dimens.ScreenPadding),
    )
}

@Composable
internal fun SearchField(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceL).height(52.dp),
        shape = RoundedCornerShape(Dimens.RadiusM),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, BrandColors.Divider),
        shadowElevation = 1.dp,
    ) {
        Row(Modifier.padding(horizontal = Dimens.SpaceL), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, null, tint = BrandColors.Primary)
            Text(
                "Search dishes, categories or cuisines",
                style = MaterialTheme.typography.bodyMedium,
                color = BrandColors.TextMuted,
                modifier = Modifier.padding(start = Dimens.SpaceM),
            )
        }
    }
}

@Composable
internal fun ClosedBanner() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenPadding)
            .padding(bottom = Dimens.SpaceL)
            .background(BrandColors.ErrorTint, RoundedCornerShape(Dimens.RadiusM))
            .padding(Dimens.SpaceM),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.WarningAmber, null, tint = BrandColors.Error)
        Text(
            "The restaurant is currently closed. You can browse the menu; ordering opens at ${MockData.restaurant.openingTime}.",
            style = MaterialTheme.typography.bodySmall,
            color = BrandColors.TextDark,
            modifier = Modifier.padding(start = Dimens.SpaceM),
        )
    }
}

@Composable
internal fun ActiveOrderCard(order: Order, onTrack: () -> Unit) {
    val steps = order.steps
    val progress = (steps.indexOf(order.status) + 1f) / steps.size
    Surface(
        onClick = onTrack,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.ScreenPadding).padding(bottom = Dimens.SpaceL),
        shape = RoundedCornerShape(Dimens.RadiusL),
        color = BrandColors.Primary,
    ) {
        Column(Modifier.padding(Dimens.SpaceL)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconCircle(Icons.Rounded.ShoppingBag, tint = BrandColors.TextDark, background = BrandColors.Accent, size = 40.dp)
                Column(Modifier.weight(1f).padding(start = Dimens.SpaceM)) {
                    Text(order.status.label(order.type), style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        "${order.id} • Arriving by ${formatTime(order.estimatedReadyAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                }
                Text("Track", style = MaterialTheme.typography.labelLarge, color = BrandColors.Accent)
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.padding(start = 4.dp).size(18.dp), tint = BrandColors.Accent)
            }
            Box(Modifier.padding(top = Dimens.SpaceM).fillMaxWidth().height(5.dp).background(Color.White.copy(alpha = 0.2f), CircleShape)) {
                Box(Modifier.fillMaxWidth(progress).height(5.dp).background(BrandColors.Accent, CircleShape))
            }
        }
    }
}

@Composable
internal fun BannerCarousel(banners: List<Banner>, onClick: (Banner) -> Unit) {
    if (banners.isEmpty()) return
    val pager = rememberPagerState { banners.size }
    LaunchedEffect(pager) {
        while (true) {
            delay(4500)
            if (!pager.isScrollInProgress) pager.animateScrollToPage((pager.currentPage + 1) % banners.size)
        }
    }
    Column {
        HorizontalPager(
            pager,
            contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding),
            pageSpacing = Dimens.SpaceM,
        ) { index -> BannerCard(banners[index]) { onClick(banners[index]) } }
        PagerDots(
            banners.size, pager.currentPage,
            Modifier.align(Alignment.CenterHorizontally).padding(top = Dimens.SpaceM),
            activeColor = BrandColors.Accent,
        )
    }
}

@Composable
private fun BannerCard(banner: Banner, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(Dimens.BannerHeight).clip(RoundedCornerShape(Dimens.RadiusL)).clickable(onClick = onClick),
    ) {
        FoodImage(banner.imageRes, null, Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(listOf(BrandColors.PrimaryDark.copy(alpha = 0.95f), BrandColors.Primary.copy(alpha = 0.75f), Color.Transparent)),
            ),
        )
        Column(Modifier.fillMaxWidth(0.72f).padding(Dimens.SpaceL).align(Alignment.CenterStart)) {
            Text(banner.eyebrow, style = MaterialTheme.typography.labelSmall, color = BrandColors.Accent, letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing * 2)
            Text(banner.title, style = MaterialTheme.typography.headlineMedium, color = Color.White, modifier = Modifier.padding(top = 4.dp), maxLines = 2)
            Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f), modifier = Modifier.padding(top = 4.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            banner.couponCode?.let { code ->
                Text(
                    code,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandColors.TextDark,
                    modifier = Modifier.padding(top = 10.dp).background(BrandColors.Secondary, RoundedCornerShape(6.dp))
                        .border(1.dp, BrandColors.Accent, RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
internal fun CategoryRow(categories: List<Category>, onOpen: (String?) -> Unit) {
    Spacer(Modifier.height(Dimens.SectionSpacing))
    SectionHeader("What are you craving?")
    Spacer(Modifier.height(Dimens.SpaceM))
    LazyRow(
        contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceL),
    ) {
        item(key = "all") { CategoryBubble("All", null, Icons.Rounded.GridView) { onOpen(null) } }
        items(categories, key = { it.id }) { category -> CategoryBubble(category.name, category.imageRes, null) { onOpen(category.id) } }
    }
}

@Composable
private fun CategoryBubble(name: String, imageRes: Int?, icon: ImageVector?, onClick: () -> Unit) {
    Column(
        Modifier.width(72.dp).clip(RoundedCornerShape(Dimens.RadiusM)).clickable(onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(Dimens.CategoryImage).clip(CircleShape).background(BrandColors.Primary).border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (imageRes != null) FoodImage(imageRes, null, Modifier.fillMaxSize())
            else icon?.let { Icon(it, null, tint = BrandColors.Accent, modifier = Modifier.size(28.dp)) }
        }
        Text(
            name,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
internal fun RestaurantStatsStrip(restaurant: Restaurant) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenPadding)
            .padding(top = Dimens.SectionSpacing)
            .background(Color.White, RoundedCornerShape(Dimens.RadiusL))
            .border(1.dp, BrandColors.Divider, RoundedCornerShape(Dimens.RadiusL))
            .padding(vertical = Dimens.SpaceM),
    ) {
        Stat(Icons.Rounded.Star, "%.1f".format(restaurant.rating), "${restaurant.ratingCount / 1000.0}k ratings", Modifier.weight(1f))
        StatDivider()
        Stat(Icons.Rounded.DeliveryDining, restaurant.deliveryEstimate, "Delivery", Modifier.weight(1f))
        StatDivider()
        Stat(Icons.Rounded.Storefront, if (restaurant.pickupAvailable) restaurant.pickupEstimate else "—", "Pickup", Modifier.weight(1f))
        StatDivider()
        Stat(Icons.Rounded.AccessTime, if (restaurant.isOpen) "Open" else "Closed", "till ${restaurant.closingTime}", Modifier.weight(1f), highlight = if (restaurant.isOpen) BrandColors.Success else BrandColors.Error)
    }
}

@Composable
private fun Stat(icon: ImageVector, value: String, label: String, modifier: Modifier, highlight: Color = BrandColors.TextDark) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, Modifier.size(18.dp), tint = BrandColors.Accent)
        Text(value, style = MaterialTheme.typography.titleSmall, color = highlight, modifier = Modifier.padding(top = 4.dp), maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted, maxLines = 1)
    }
}

@Composable
private fun StatDivider() {
    Box(Modifier.width(1.dp).height(44.dp).background(BrandColors.Divider))
}

@Composable
internal fun TodaysSpecialPager(foods: List<FoodItem>) {
    val actions = LocalFoodActions.current
    val pager = rememberPagerState { foods.size }
    Spacer(Modifier.height(Dimens.SectionSpacing))
    SectionHeader("Today's Special", subtitle = "Chef's picks, made fresh today")
    Spacer(Modifier.height(Dimens.SpaceM))
    HorizontalPager(pager, contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding), pageSpacing = Dimens.SpaceM) { index ->
        val food = foods[index]
        FeatureFoodCard(food, onClick = { actions.open(food) }, onAdd = { actions.add(food) }, eyebrow = "TODAY'S SPECIAL")
    }
}

@Composable
internal fun RestaurantInfoSection(restaurant: Restaurant, onCall: () -> Unit, onWhatsApp: () -> Unit) {
    Spacer(Modifier.height(Dimens.SectionSpacing))
    SectionHeader("About the Restaurant")
    Spacer(Modifier.height(Dimens.SpaceM))
    AppCard(Modifier.fillMaxWidth().padding(horizontal = Dimens.ScreenPadding)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandLogoMark(48.dp)
            Column(Modifier.padding(start = Dimens.SpaceM).weight(1f)) {
                Text(restaurant.name, style = MaterialTheme.typography.titleMedium)
                Text(restaurant.tagline, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
            }
        }
        Spacer(Modifier.height(Dimens.SpaceL))
        Hairline()
        InfoLine(Icons.Rounded.AccessTime, "Opening hours", "${restaurant.openingTime} – ${restaurant.closingTime}, all days")
        InfoLine(Icons.Rounded.Star, "Rating", "%.1f out of 5 from %,d reviews".format(restaurant.rating, restaurant.ratingCount))
        InfoLine(Icons.Rounded.DeliveryDining, "Delivery", if (restaurant.deliveryAvailable) "${restaurant.deliveryEstimate} • Free above ₹${restaurant.freeDeliveryAbove}" else "Not available")
        InfoLine(Icons.Rounded.Storefront, "Pickup", if (restaurant.pickupAvailable) "Available • Ready in ${restaurant.pickupEstimate}" else "Not available")
        InfoLine(Icons.Rounded.LocationOn, "Address", restaurant.address)
        Spacer(Modifier.height(Dimens.SpaceL))
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
            SecondaryButton("Call", onCall, Modifier.weight(1f), icon = Icons.Rounded.Call)
            SecondaryButton("WhatsApp", onWhatsApp, Modifier.weight(1f), icon = Icons.AutoMirrored.Rounded.Chat)
        }
    }
}

@Composable
private fun InfoLine(icon: ImageVector, label: String, value: String) {
    Row(Modifier.padding(top = Dimens.SpaceM), verticalAlignment = Alignment.Top) {
        Icon(icon, null, Modifier.size(18.dp).padding(top = 2.dp), tint = BrandColors.Primary)
        Column(Modifier.padding(start = Dimens.SpaceM)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun HomeFooter() {
    Column(Modifier.fillMaxWidth().padding(Dimens.ScreenPadding).padding(top = Dimens.SpaceL), horizontalAlignment = Alignment.CenterHorizontally) {
        DemoNotice(Modifier.fillMaxWidth(), showDisclaimer = true)
        Spacer(Modifier.height(Dimens.SpaceXL))
        Text(BrandConfig.APP_NAME, style = MaterialTheme.typography.headlineMedium, color = BrandColors.Outline)
        Text(MockData.restaurant.tagline, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
    }
}
