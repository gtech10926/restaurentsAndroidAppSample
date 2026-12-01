package com.gtech.samplefood.ui.screens.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.OrderType
import com.gtech.samplefood.ui.common.LocalSnackbar
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.AppCard
import com.gtech.samplefood.ui.components.EmptyState
import com.gtech.samplefood.ui.components.FoodImage
import com.gtech.samplefood.ui.components.Hairline
import com.gtech.samplefood.ui.components.OrderStatusChip
import com.gtech.samplefood.ui.components.formatDateTime
import com.gtech.samplefood.ui.components.rupees
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.launch

@Composable
fun OrdersScreen(onOpenOrder: (String) -> Unit, onReordered: () -> Unit, onBrowse: () -> Unit) {
    val vm = appViewModel { c, _ -> OrdersViewModel(c) }
    val state by vm.state.collectAsStateWithLifecycle()
    val tabs = OrdersTab.entries
    val pager = rememberPagerState { tabs.size }
    val scope = rememberCoroutineScope()
    val snackbar = LocalSnackbar.current

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.statusBarsPadding().padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceS)) {
            Text("My Orders", style = MaterialTheme.typography.headlineLarge, color = BrandColors.Primary)
            Text("Track current orders and reorder past favourites", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
        }
        SecondaryTabRow(
            selectedTabIndex = pager.currentPage,
            containerColor = BrandColors.Background,
            indicator = { TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(pager.currentPage), color = BrandColors.Accent, height = 3.dp) },
            divider = { Hairline() },
        ) {
            tabs.forEachIndexed { index, tab ->
                val count = state.byTab[tab]?.size ?: 0
                Tab(
                    selected = pager.currentPage == index,
                    onClick = { scope.launch { pager.animateScrollToPage(index) } },
                    text = { Text("${tab.label} ($count)", style = MaterialTheme.typography.labelLarge, maxLines = 1) },
                    selectedContentColor = BrandColors.Primary,
                    unselectedContentColor = BrandColors.TextMuted,
                )
            }
        }
        HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
            val tab = tabs[page]
            val orders = state.byTab[tab].orEmpty()
            if (state.loaded && orders.isEmpty()) {
                when (tab) {
                    OrdersTab.CURRENT -> EmptyState(Icons.AutoMirrored.Rounded.ReceiptLong, "No active orders", "Hungry? Your next favourite meal is a few taps away.", Modifier.padding(top = 32.dp), "Browse Menu", onBrowse)
                    OrdersTab.COMPLETED -> EmptyState(Icons.Rounded.CheckCircleOutline, "No completed orders yet", "Orders you receive will appear here.", Modifier.padding(top = 32.dp))
                    OrdersTab.CANCELLED -> EmptyState(Icons.Rounded.DoNotDisturbOn, "No cancelled orders", "Great — nothing has been cancelled.", Modifier.padding(top = 32.dp))
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(340.dp),
                    contentPadding = PaddingValues(Dimens.ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(orders, key = { it.id }) { order ->
                        OrderCard(
                            order, vm::imageFor,
                            onOpen = { onOpenOrder(order.id) },
                            onReorder = {
                                vm.reorder(order) { result ->
                                    scope.launch { snackbar.showSnackbar(result.message()) }
                                    if (result.added > 0) onReordered()
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: Order, imageFor: (String) -> Int?, onOpen: () -> Unit, onReorder: () -> Unit) {
    AppCard(Modifier.fillMaxWidth(), onClick = onOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            order.items.firstOrNull()?.let { item ->
                imageFor(item.foodId)?.let { FoodImage(it, null, Modifier.size(56.dp).clip(RoundedCornerShape(Dimens.RadiusM))) }
            }
            Column(Modifier.weight(1f).padding(horizontal = Dimens.SpaceM)) {
                Text(order.id, style = MaterialTheme.typography.titleSmall)
                Text(formatDateTime(order.placedAt), style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                    Icon(if (order.type == OrderType.DELIVERY) Icons.Rounded.TwoWheeler else Icons.Rounded.Storefront, null, Modifier.size(14.dp), tint = BrandColors.TextMuted)
                    Text(" ${order.type.label} • ${order.paymentMethod.shortLabel}", style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted)
                }
            }
            OrderStatusChip(order)
        }
        Text(
            order.itemsSummary(),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = Dimens.SpaceM),
        )
        Hairline(Modifier.padding(vertical = Dimens.SpaceM))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(rupees(order.total), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onOpen) {
                Text(if (order.isActive) "Track Order" else "View Details", color = BrandColors.Primary, style = MaterialTheme.typography.labelLarge)
            }
            if (!order.isActive) {
                Spacer(Modifier.width(4.dp))
                TextButton(onClick = onReorder) {
                    Icon(Icons.Rounded.Replay, null, Modifier.size(16.dp), tint = BrandColors.AccentDark)
                    Text(" Reorder", color = BrandColors.AccentDark, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
