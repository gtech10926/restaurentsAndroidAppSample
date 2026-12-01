package com.gtech.samplefood.ui.screens.home

import com.gtech.samplefood.config.BrandConfig
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.ui.common.LocalFoodActions
import com.gtech.samplefood.ui.common.LocalSnackbar
import com.gtech.samplefood.ui.common.LocalShop
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.ContactRestaurantDialog
import com.gtech.samplefood.ui.components.FoodGridCard
import com.gtech.samplefood.ui.components.FoodGridCardSkeleton
import com.gtech.samplefood.ui.components.FoodListCard
import com.gtech.samplefood.ui.components.FoodListCardSkeleton
import com.gtech.samplefood.ui.components.SectionHeader
import com.gtech.samplefood.ui.components.SkeletonBox
import com.gtech.samplefood.ui.components.WhatsAppPreviewDialog
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onOpenCategory: (String?) -> Unit,
    onSearch: () -> Unit,
    onViewMenu: () -> Unit,
    onNotifications: () -> Unit,
    onProfile: () -> Unit,
    onAddresses: () -> Unit,
    onTrackOrder: (String) -> Unit,
) {
    val vm = appViewModel { c, _ -> HomeViewModel(c) }
    val shop = LocalShop.current
    val state by vm.state.collectAsStateWithLifecycle()
    val unread by shop.unreadNotifications.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbar.current
    val scope = rememberCoroutineScope()
    var showWhatsApp by remember { mutableStateOf(false) }
    var showContact by remember { mutableStateOf(false) }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = Dimens.SpaceXXXL),
    ) {
        item(key = "header") {
            HomeHeader(state.address, unread, state.customerName, onAddresses, onNotifications, onProfile)
        }
        item(key = "search") { SearchField(onSearch) }
        state.restaurant?.takeIf { !it.isOpen }?.let { item(key = "closed") { ClosedBanner() } }
        state.activeOrder?.let { order -> item(key = "active") { ActiveOrderCard(order) { onTrackOrder(order.id) } } }
        item(key = "banners") {
            BannerCarousel(state.banners) { banner ->
                when {
                    banner.targetCategoryId != null -> onOpenCategory(banner.targetCategoryId)
                    banner.couponCode != null -> scope.launch { snackbar.showSnackbar("Use code ${banner.couponCode} in your cart to unlock this offer") }
                }
            }
        }
        item(key = "categories") { CategoryRow(state.categories, onOpenCategory) }
        state.restaurant?.let { item(key = "stats") { RestaurantStatsStrip(it) } }

        if (state.loading) {
            item(key = "skeleton") { HomeSkeleton() }
        } else {
            if (state.todaysSpecial.isNotEmpty()) {
                item(key = "special") { TodaysSpecialPager(state.todaysSpecial) }
            }
            foodRow("popular", "Popular Dishes", "Most ordered this week", state.popular, onViewMenu)
            item(key = "best_h") {
                Spacer(Modifier.height(Dimens.SectionSpacing))
                SectionHeader("Best Sellers", subtitle = "Loved by our regulars", actionLabel = "See all", onAction = onViewMenu)
                Spacer(Modifier.height(Dimens.SpaceM))
            }
            items(state.bestSellers, key = { "best_${it.id}" }) { food -> BestSellerItem(food) }
            foodRow("recommended", "Recommended For You", "Picked by our chef", state.recommended, onViewMenu)
            foodRow("favs", "Customer Favourites", "Rated 4.5★ and above", state.customerFavourites, onViewMenu)
        }
        state.restaurant?.let { restaurant ->
            item(key = "info") {
                RestaurantInfoSection(restaurant, onCall = { showContact = true }, onWhatsApp = { showWhatsApp = true })
            }
        }
        item(key = "footer") { HomeFooter() }
    }

    if (showWhatsApp) {
        WhatsAppPreviewDialog(
            "Hello ${BrandConfig.APP_NAME}! I'd like to place an order:\n• 1 × Butter Chicken\n• 2 × Garlic Naan\nDeliver to: ${state.address?.label ?: "Home"}",
            onDismiss = { showWhatsApp = false },
        )
    }
    if (showContact) ContactRestaurantDialog(onDismiss = { showContact = false }, onWhatsApp = { showContact = false; showWhatsApp = true })
}

private fun androidx.compose.foundation.lazy.LazyListScope.foodRow(
    key: String,
    title: String,
    subtitle: String,
    foods: List<FoodItem>,
    onSeeAll: () -> Unit,
) {
    if (foods.isEmpty()) return
    item(key = key) {
        val actions = LocalFoodActions.current
        Spacer(Modifier.height(Dimens.SectionSpacing))
        SectionHeader(title, subtitle = subtitle, actionLabel = "See all", onAction = onSeeAll)
        Spacer(Modifier.height(Dimens.SpaceM))
        LazyRow(
            contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
        ) {
            items(foods, key = { it.id }) { food ->
                FoodGridCard(
                    food, actions.isFavourite(food),
                    onClick = { actions.open(food) }, onAdd = { actions.add(food) }, onToggleFavourite = { actions.toggleFavourite(food) },
                    modifier = Modifier.width(Dimens.FoodCardWidth),
                )
            }
        }
    }
}

@Composable
private fun BestSellerItem(food: FoodItem) {
    val actions = LocalFoodActions.current
    FoodListCard(
        food, actions.isFavourite(food),
        onClick = { actions.open(food) }, onAdd = { actions.add(food) }, onToggleFavourite = { actions.toggleFavourite(food) },
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.SpaceXS + 2.dp),
    )
}

@Composable
private fun HomeSkeleton() {
    Box(Modifier.padding(top = Dimens.SectionSpacing)) {
        androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL)) {
            SkeletonBox(Modifier.padding(horizontal = Dimens.ScreenPadding).fillMaxWidth().height(220.dp), Dimens.RadiusL)
            SkeletonBox(Modifier.padding(horizontal = Dimens.ScreenPadding).width(180.dp).height(22.dp), 6.dp)
            LazyRow(
                contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
                userScrollEnabled = false,
            ) { items(3) { FoodGridCardSkeleton(Modifier.width(Dimens.FoodCardWidth)) } }
            repeat(2) { FoodListCardSkeleton(Modifier.padding(horizontal = Dimens.ScreenPadding).fillMaxWidth()) }
        }
    }
}

