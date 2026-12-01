package com.gtech.samplefood.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gtech.samplefood.ui.common.FoodActions
import com.gtech.samplefood.ui.common.LocalFoodActions
import com.gtech.samplefood.ui.common.LocalSnackbar
import com.gtech.samplefood.ui.common.LocalShop
import com.gtech.samplefood.ui.common.ShopViewModel
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.screens.address.AddressEditScreen
import com.gtech.samplefood.ui.screens.address.AddressesScreen
import com.gtech.samplefood.ui.screens.cart.CartScreen
import com.gtech.samplefood.ui.screens.checkout.CheckoutScreen
import com.gtech.samplefood.ui.screens.checkout.PaymentScreen
import com.gtech.samplefood.ui.screens.detail.FoodDetailScreen
import com.gtech.samplefood.ui.screens.favourites.FavouritesScreen
import com.gtech.samplefood.ui.screens.home.HomeScreen
import com.gtech.samplefood.ui.screens.info.InfoScreen
import com.gtech.samplefood.ui.screens.menu.MenuScreen
import com.gtech.samplefood.ui.screens.notifications.NotificationsScreen
import com.gtech.samplefood.ui.screens.onboarding.OnboardingScreen
import com.gtech.samplefood.ui.screens.orders.ConfirmationScreen
import com.gtech.samplefood.ui.screens.orders.OrdersScreen
import com.gtech.samplefood.ui.screens.orders.TrackingScreen
import com.gtech.samplefood.ui.screens.profile.ProfileScreen
import com.gtech.samplefood.ui.screens.splash.SplashScreen
import com.gtech.samplefood.ui.theme.BrandColors
import kotlinx.coroutines.launch

@Composable
fun AppRoot() {
    val nav = rememberNavController()
    val shop: ShopViewModel = appViewModel { c, _ -> ShopViewModel(c) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val cartSummary by shop.cartSummary.collectAsStateWithLifecycle()
    val favourites by shop.favouriteIds.collectAsStateWithLifecycle()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val currentTab = TopLevelTab.entries.firstOrNull { it.route == route }
    val showCartBar = cartSummary.count > 0 && route in setOf(Routes.HOME, Routes.MENU, Routes.FAVOURITES)

    val foodActions = FoodActions(
        favouriteIds = favourites,
        open = { nav.navigate(Routes.food(it.id)) },
        add = { food ->
            shop.quickAdd(food)
            scope.launch {
                snackbar.currentSnackbarData?.dismiss()
                val result = snackbar.showSnackbar("${food.name} added to cart", actionLabel = "VIEW CART", duration = SnackbarDuration.Short)
                if (result == SnackbarResult.ActionPerformed) nav.navigate(Routes.CART)
            }
        },
        toggleFavourite = { food ->
            val adding = food.id !in favourites
            shop.toggleFavourite(food.id)
            scope.launch {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(if (adding) "Saved ${food.name} to favourites" else "Removed ${food.name} from favourites")
            }
        },
    )

    CompositionLocalProvider(LocalFoodActions provides foodActions, LocalSnackbar provides snackbar, LocalShop provides shop) {
        Scaffold(
            containerColor = BrandColors.Background,
            contentWindowInsets = WindowInsets(0),
            snackbarHost = {
                // Screens with their own bottom action bar need the snackbar lifted above it.
                val lift = when (route) {
                    Routes.CART -> 150.dp
                    Routes.CHECKOUT -> 110.dp
                    Routes.ADDRESSES, Routes.ADDRESS_EDIT -> 90.dp
                    else -> 0.dp
                }
                val navInset = if (currentTab == null && !showCartBar) Modifier.navigationBarsPadding() else Modifier
                SnackbarHost(snackbar, navInset.padding(bottom = lift)) { com.gtech.samplefood.ui.components.AppSnackbar(it) }
            },
            bottomBar = {
                Column {
                    AnimatedVisibility(showCartBar, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                        FloatingCartBar(cartSummary, onClick = { nav.navigate(Routes.CART) })
                    }
                    if (currentTab != null) {
                        AppBottomBar(currentTab, cartSummary.count) { tab -> nav.navigateToTab(tab) }
                    }
                }
            },
        ) { padding ->
            AppNavHost(nav, Modifier.padding(padding))
        }
    }
}

fun NavHostController.navigateToTab(tab: TopLevelTab) {
    navigate(tab.navRoute) {
        popUpTo(graph.findStartDestination().id) { inclusive = false }
        launchSingleTop = true
    }
}

private fun NavHostController.goHome() = navigate(Routes.HOME) {
    popUpTo(Routes.HOME) { inclusive = true }
    launchSingleTop = true
}

@Composable
private fun AppNavHost(nav: NavHostController, modifier: Modifier) {
    NavHost(
        navController = nav,
        startDestination = Routes.SPLASH,
        modifier = modifier,
        enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 10 } },
        exitTransition = { fadeOut(tween(180)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(240)) { it / 10 } },
    ) {
        composable(Routes.SPLASH, enterTransition = { fadeIn() }) {
            SplashScreen(onFinished = { onboarded ->
                nav.navigate(if (onboarded) Routes.HOME else Routes.ONBOARDING) { popUpTo(Routes.SPLASH) { inclusive = true } }
            })
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onDone = { nav.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } } })
        }
        composable(Routes.HOME) {
            HomeScreen(
                onOpenCategory = { nav.navigateToMenu(it, false) },
                onSearch = { nav.navigateToMenu(null, true) },
                onViewMenu = { nav.navigateToTab(TopLevelTab.MENU) },
                onNotifications = { nav.navigate(Routes.NOTIFICATIONS) },
                onProfile = { nav.navigateToTab(TopLevelTab.PROFILE) },
                onAddresses = { nav.navigate(Routes.ADDRESSES) },
                onTrackOrder = { nav.navigate(Routes.tracking(it)) },
            )
        }
        composable(
            Routes.MENU,
            arguments = listOf(
                navArgument("category") { type = NavType.StringType; defaultValue = "" },
                navArgument("search") { type = NavType.BoolType; defaultValue = false },
            ),
        ) {
            MenuScreen(onCart = { nav.navigate(Routes.CART) })
        }
        composable(Routes.FOOD, arguments = listOf(navArgument("foodId") { type = NavType.StringType })) {
            FoodDetailScreen(onBack = { nav.popBackStack() }, onCart = { nav.navigate(Routes.CART) })
        }
        composable(Routes.CART) {
            CartScreen(
                onBack = { nav.popBackStack() },
                onContinueShopping = { nav.navigateToTab(TopLevelTab.MENU) },
                onCheckout = { nav.navigate(Routes.CHECKOUT) },
            )
        }
        composable(Routes.CHECKOUT) {
            CheckoutScreen(
                onBack = { nav.popBackStack() },
                onAddAddress = { nav.navigate(Routes.addressEdit()) },
                onEditAddress = { nav.navigate(Routes.addressEdit(it)) },
                onDemoPayment = { nav.navigate(Routes.PAYMENT) },
                onOrderPlaced = { id -> nav.navigate(Routes.confirmation(id)) { popUpTo(Routes.HOME) } },
                onEmptyCart = { nav.goHome() },
            )
        }
        composable(Routes.PAYMENT) {
            PaymentScreen(
                onBack = { nav.popBackStack() },
                onPaid = { id -> nav.navigate(Routes.confirmation(id)) { popUpTo(Routes.HOME) } },
            )
        }
        composable(Routes.CONFIRMATION, arguments = listOf(navArgument("orderId") { type = NavType.StringType })) {
            ConfirmationScreen(
                onTrack = { id -> nav.navigate(Routes.tracking(id)) { popUpTo(Routes.HOME) } },
                onHome = { nav.goHome() },
            )
        }
        composable(Routes.TRACKING, arguments = listOf(navArgument("orderId") { type = NavType.StringType })) {
            TrackingScreen(onBack = { if (!nav.popBackStack()) nav.goHome() }, onReordered = { nav.navigate(Routes.CART) })
        }
        composable(Routes.ORDERS) {
            OrdersScreen(
                onOpenOrder = { nav.navigate(Routes.tracking(it)) },
                onReordered = { nav.navigate(Routes.CART) },
                onBrowse = { nav.navigateToTab(TopLevelTab.MENU) },
            )
        }
        composable(Routes.FAVOURITES) {
            FavouritesScreen(onBrowse = { nav.navigateToTab(TopLevelTab.MENU) })
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onAddresses = { nav.navigate(Routes.ADDRESSES) },
                onOrders = { nav.navigateToTab(TopLevelTab.ORDERS) },
                onFavourites = { nav.navigateToTab(TopLevelTab.FAVOURITES) },
                onNotifications = { nav.navigate(Routes.NOTIFICATIONS) },
                onInfo = { nav.navigate(Routes.info(it)) },
                onLoggedOut = { nav.navigate(Routes.ONBOARDING) { popUpTo(0) { inclusive = true } } },
            )
        }
        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(onBack = { nav.popBackStack() }, onOpenOrder = { nav.navigate(Routes.tracking(it)) })
        }
        composable(Routes.ADDRESSES) {
            AddressesScreen(onBack = { nav.popBackStack() }, onAdd = { nav.navigate(Routes.addressEdit()) }, onEdit = { nav.navigate(Routes.addressEdit(it)) })
        }
        composable(Routes.ADDRESS_EDIT, arguments = listOf(navArgument("addressId") { type = NavType.LongType; defaultValue = -1L })) {
            AddressEditScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.INFO, arguments = listOf(navArgument("page") { type = NavType.StringType })) { entry ->
            val page = runCatching { InfoPage.valueOf(entry.arguments?.getString("page").orEmpty()) }.getOrDefault(InfoPage.ABOUT)
            InfoScreen(page, onBack = { nav.popBackStack() })
        }
    }
}

private fun NavHostController.navigateToMenu(category: String?, search: Boolean) {
    navigate(Routes.menu(category, search)) {
        popUpTo(graph.findStartDestination().id) { inclusive = false }
        launchSingleTop = false
    }
}
