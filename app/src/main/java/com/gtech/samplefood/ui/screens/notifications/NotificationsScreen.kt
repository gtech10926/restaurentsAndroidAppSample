package com.gtech.samplefood.ui.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.domain.model.AppNotification
import com.gtech.samplefood.domain.model.NotificationType
import com.gtech.samplefood.domain.repository.NotificationRepository
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.AppCard
import com.gtech.samplefood.ui.components.AppTopBar
import com.gtech.samplefood.ui.components.EmptyState
import com.gtech.samplefood.ui.components.IconCircle
import com.gtech.samplefood.ui.components.relativeTime
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotificationsViewModel(private val repo: NotificationRepository) : ViewModel() {
    val state = repo.notifications.map<List<AppNotification>, List<AppNotification>?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun markRead(id: Long) { viewModelScope.launch { repo.markRead(id) } }
    fun markAllRead() { viewModelScope.launch { repo.markAllRead() } }
}

@Composable
fun NotificationsScreen(onBack: () -> Unit, onOpenOrder: (String) -> Unit) {
    val vm = appViewModel { c, _ -> NotificationsViewModel(c.notificationRepository) }
    val items by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = BrandColors.Background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            AppTopBar("Notifications", onBack, actions = {
                if (items.orEmpty().any { !it.isRead }) TextButton(onClick = vm::markAllRead) { Text("Mark all read", color = BrandColors.AccentDark, style = MaterialTheme.typography.labelMedium) }
            })
        },
    ) { padding ->
        val list = items ?: return@Scaffold
        if (list.isEmpty()) {
            EmptyState(Icons.Rounded.NotificationsNone, "No notifications", "Order updates and offers will appear here.", Modifier.padding(padding).padding(top = 40.dp))
            return@Scaffold
        }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).navigationBarsPadding(),
            contentPadding = PaddingValues(Dimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
        ) {
            item {
                Text(
                    "All notifications are local demo messages. No push notifications, SMS or WhatsApp messages are sent.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandColors.TextMuted,
                )
            }
            items(list, key = { it.id }) { n ->
                NotificationCard(n) {
                    vm.markRead(n.id)
                    n.orderId?.let(onOpenOrder)
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(n: AppNotification, onClick: () -> Unit) {
    val (icon, tint, bg) = when (n.type) {
        NotificationType.ORDER -> Triple(Icons.Rounded.ShoppingBag, BrandColors.Primary, BrandColors.PrimaryTint)
        NotificationType.OFFER -> Triple(Icons.Rounded.LocalOffer, BrandColors.AccentDark, BrandColors.AccentTint)
        NotificationType.WELCOME -> Triple(Icons.Rounded.Celebration, BrandColors.AccentDark, BrandColors.AccentTint)
        NotificationType.INFO -> Triple(Icons.Rounded.Info, BrandColors.Primary, BrandColors.PrimaryTint)
    }
    AppCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.Top) {
            IconCircle(icon, tint = tint, background = bg, size = 42.dp)
            Column(Modifier.weight(1f).padding(horizontal = Dimens.SpaceM)) {
                Text(n.title, style = MaterialTheme.typography.titleSmall)
                Text(n.body, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted, modifier = Modifier.padding(top = 2.dp))
                Text(relativeTime(n.createdAt), style = MaterialTheme.typography.labelSmall, color = BrandColors.TextMuted, modifier = Modifier.padding(top = 6.dp))
            }
            if (!n.isRead) Box(Modifier.padding(top = 6.dp).size(9.dp).background(BrandColors.Accent, CircleShape))
        }
    }
}
