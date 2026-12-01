package com.gtech.samplefood.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gtech.samplefood.ui.common.CartSummary
import com.gtech.samplefood.ui.components.rupees
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens

@Composable
fun AppBottomBar(current: TopLevelTab?, cartCount: Int, onSelect: (TopLevelTab) -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 0.dp, modifier = Modifier.background(Color.White)) {
        TopLevelTab.entries.forEach { tab ->
            val selected = tab == current
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = {
                    if (tab == TopLevelTab.MENU && cartCount > 0) {
                        BadgedBox(badge = { Badge(containerColor = BrandColors.Accent, contentColor = BrandColors.TextDark) { Text("$cartCount") } }) {
                            Icon(tab.icon, null)
                        }
                    } else {
                        Icon(tab.icon, null)
                    }
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BrandColors.Primary,
                    selectedTextColor = BrandColors.Primary,
                    indicatorColor = BrandColors.PrimaryTint,
                    unselectedIconColor = BrandColors.TextMuted,
                    unselectedTextColor = BrandColors.TextMuted,
                ),
            )
        }
    }
}

/** Floating "View cart" bar that shows on browse screens whenever the cart is not empty. */
@Composable
fun FloatingCartBar(summary: CartSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().padding(horizontal = Dimens.SpaceL, vertical = Dimens.SpaceS).height(Dimens.CartBarHeight),
        shape = RoundedCornerShape(Dimens.RadiusL),
        color = BrandColors.Primary,
        shadowElevation = 8.dp,
    ) {
        Row(Modifier.padding(horizontal = Dimens.SpaceL), verticalAlignment = Alignment.CenterVertically) {
            BadgedBox(badge = { Badge(containerColor = BrandColors.Accent, contentColor = BrandColors.TextDark) { Text("${summary.count}") } }) {
                Icon(Icons.Rounded.ShoppingBag, "Cart", tint = Color.White)
            }
            Column(Modifier.weight(1f).padding(start = Dimens.SpaceL)) {
                Text(
                    "${summary.count} item${if (summary.count == 1) "" else "s"} added",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.8f),
                )
                Text(rupees(summary.subtotal) + " + taxes", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Text("View Cart", style = MaterialTheme.typography.labelLarge, color = Color.White)
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.padding(start = 6.dp).size(Dimens.IconM), tint = BrandColors.Accent)
        }
    }
}
