package com.gtech.samplefood.ui.screens.profile

import com.gtech.samplefood.config.BrandConfig
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.ui.components.countLabel
import com.gtech.samplefood.data.mock.MockData
import com.gtech.samplefood.di.AppContainer
import com.gtech.samplefood.domain.model.Customer
import com.gtech.samplefood.ui.common.LocalSnackbar
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.ConfirmDialog
import com.gtech.samplefood.ui.components.DemoChip
import com.gtech.samplefood.ui.components.Hairline
import com.gtech.samplefood.ui.components.IconCircle
import com.gtech.samplefood.ui.navigation.InfoPage
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val customer: Customer = MockData.customer,
    val orderCount: Int = 0,
    val favouriteCount: Int = 0,
    val addressCount: Int = 0,
    val unread: Int = 0,
    val restaurantOpen: Boolean = true,
)

class ProfileViewModel(private val container: AppContainer) : ViewModel() {
    val state: StateFlow<ProfileUiState> = combine(
        container.orderRepository.orders,
        container.favouritesRepository.favouriteIds,
        container.addressRepository.addresses,
        container.notificationRepository.unreadCount,
        container.menuRepository.restaurant,
    ) { orders, favs, addresses, unread, restaurant ->
        ProfileUiState(container.menuRepository.customer, orders.size, favs.size, addresses.size, unread, restaurant.isOpen)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun setRestaurantOpen(open: Boolean) { viewModelScope.launch { container.menuRepository.setRestaurantOpen(open) } }
    fun resetDemo(onDone: () -> Unit) { viewModelScope.launch { container.sessionRepository.resetDemo(); onDone() } }
    fun logout(onDone: () -> Unit) { viewModelScope.launch { container.sessionRepository.logout(); onDone() } }
}

@Composable
fun ProfileScreen(
    onAddresses: () -> Unit,
    onOrders: () -> Unit,
    onFavourites: () -> Unit,
    onNotifications: () -> Unit,
    onInfo: (InfoPage) -> Unit,
    onLoggedOut: () -> Unit,
) {
    val vm = appViewModel { c, _ -> ProfileViewModel(c) }
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbar.current
    val scope = rememberCoroutineScope()
    var confirmLogout by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(Dimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL),
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineLarge, color = BrandColors.Primary)
        ProfileHeader(state)
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
            StatTile("${state.orderCount}", "Orders", Modifier.weight(1f), onOrders)
            StatTile("${state.favouriteCount}", "Favourites", Modifier.weight(1f), onFavourites)
            StatTile("${state.addressCount}", "Addresses", Modifier.weight(1f), onAddresses)
        }

        MenuGroup("Account") {
            MenuRow(Icons.Rounded.LocationOn, "Saved addresses", countLabel(state.addressCount, "address", "addresses"), onAddresses)
            MenuRow(Icons.AutoMirrored.Rounded.ReceiptLong, "My orders", "Track, view and reorder", onOrders)
            MenuRow(Icons.Rounded.Favorite, "Favourite food", countLabel(state.favouriteCount, "dish", "dishes"), onFavourites)
            MenuRow(Icons.Rounded.Notifications, "Notifications", if (state.unread > 0) "${state.unread} unread" else "All caught up", onNotifications, last = true)
        }
        MenuGroup("Restaurant") {
            MenuRow(Icons.Rounded.Info, "About restaurant", "Restaurant details & demo information", { onInfo(InfoPage.ABOUT) })
            MenuRow(Icons.AutoMirrored.Rounded.HelpOutline, "Help & support", "FAQs and contact options", { onInfo(InfoPage.HELP) }, last = true)
        }
        MenuGroup("Legal") {
            MenuRow(Icons.Rounded.PrivacyTip, "Privacy policy", null, { onInfo(InfoPage.PRIVACY) })
            MenuRow(Icons.Rounded.Description, "Terms & conditions", null, { onInfo(InfoPage.TERMS) }, last = true)
        }
        MenuGroup("Demo controls") {
            Row(Modifier.fillMaxWidth().padding(Dimens.SpaceL), verticalAlignment = Alignment.CenterVertically) {
                IconCircle(Icons.Rounded.Storefront, size = 36.dp)
                Column(Modifier.weight(1f).padding(horizontal = Dimens.SpaceM)) {
                    Text("Restaurant is ${if (state.restaurantOpen) "open" else "closed"}", style = MaterialTheme.typography.titleSmall)
                    Text("Simulates the owner's open/closed switch", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
                }
                Switch(
                    checked = state.restaurantOpen,
                    onCheckedChange = vm::setRestaurantOpen,
                    colors = SwitchDefaults.colors(checkedTrackColor = BrandColors.Primary, checkedThumbColor = Color.White),
                )
            }
            Hairline(Modifier.padding(horizontal = Dimens.SpaceL))
            MenuRow(Icons.Rounded.RestartAlt, "Reset demo data", "Restore demo orders, addresses and notifications", { confirmReset = true }, last = true)
        }
        MenuGroup(null) {
            MenuRow(Icons.AutoMirrored.Rounded.Logout, "Log out", null, { confirmLogout = true }, last = true, tint = BrandColors.Error)
        }
        Text(
            "${BrandConfig.APP_NAME} v1.0.0 • ${MockData.DEMO_LABEL}",
            style = MaterialTheme.typography.bodySmall,
            color = BrandColors.TextMuted,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = Dimens.SpaceXL),
        )
    }

    if (confirmLogout) {
        ConfirmDialog(
            "Log out?", "Your cart will be cleared and you'll return to the welcome screens. Order history is kept on this device.",
            "Log out", onConfirm = { confirmLogout = false; vm.logout(onLoggedOut) }, onDismiss = { confirmLogout = false },
            destructive = true, icon = Icons.AutoMirrored.Rounded.Logout,
        )
    }
    if (confirmReset) {
        ConfirmDialog(
            "Reset demo data?", "This clears your cart, favourites, orders, addresses and notifications, and restores the original demo data.",
            "Reset", onConfirm = {
                confirmReset = false
                vm.resetDemo { scope.launch { snackbar.showSnackbar("Demo data restored") } }
            }, onDismiss = { confirmReset = false },
            destructive = true, icon = Icons.Rounded.RestartAlt,
        )
    }
}

@Composable
private fun ProfileHeader(state: ProfileUiState) {
    Row(
        Modifier.fillMaxWidth()
            .background(Brush.linearGradient(listOf(BrandColors.Primary, BrandColors.PrimaryDark)), RoundedCornerShape(Dimens.RadiusL))
            .padding(Dimens.SpaceXL),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(64.dp).background(BrandColors.Accent, CircleShape), contentAlignment = Alignment.Center) {
            Text(state.customer.name.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString(""), style = MaterialTheme.typography.headlineMedium, color = BrandColors.TextDark)
        }
        Column(Modifier.weight(1f).padding(start = Dimens.SpaceL)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(state.customer.name, style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.size(Dimens.SpaceS))
                DemoChip(onDark = true)
            }
            InfoText(Icons.Rounded.Phone, state.customer.phone)
            InfoText(Icons.Rounded.Email, state.customer.email)
            Text("Member since ${state.customer.memberSince}", style = MaterialTheme.typography.labelSmall, color = BrandColors.Accent, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun InfoText(icon: ImageVector, text: String) {
    Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(14.dp), tint = Color.White.copy(alpha = 0.7f))
        Text(" $text", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(Dimens.RadiusM)).background(Color.White).clickable(onClick = onClick).padding(vertical = Dimens.SpaceM),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = BrandColors.Primary)
        Text(label, style = MaterialTheme.typography.labelMedium, color = BrandColors.TextMuted)
    }
}

@Composable
private fun MenuGroup(title: String?, content: @Composable () -> Unit) {
    Column(Modifier.widthIn(max = Dimens.ContentMaxWidth)) {
        title?.let { Text(it.uppercase(), style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted, modifier = Modifier.padding(start = Dimens.SpaceXS, bottom = Dimens.SpaceS)) }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(Dimens.RadiusL)).background(Color.White)) { content() }
    }
}

@Composable
private fun MenuRow(icon: ImageVector, title: String, subtitle: String?, onClick: () -> Unit, last: Boolean = false, tint: Color = BrandColors.Primary) {
    Column(Modifier.clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Dimens.SpaceL, vertical = Dimens.SpaceM + 2.dp), verticalAlignment = Alignment.CenterVertically) {
            IconCircle(icon, tint = tint, background = if (tint == BrandColors.Error) BrandColors.ErrorTint else BrandColors.PrimaryTint, size = 36.dp)
            Column(Modifier.weight(1f).padding(horizontal = Dimens.SpaceM)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = if (tint == BrandColors.Error) BrandColors.Error else BrandColors.TextDark)
                subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted) }
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = BrandColors.Outline)
        }
        if (!last) Hairline(Modifier.padding(start = 64.dp))
    }
}

