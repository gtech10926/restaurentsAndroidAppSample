package com.gtech.samplefood.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.ui.graphics.vector.ImageVector

/** Central route table for the navigation graph. */
object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val MENU = "menu?category={category}&search={search}"
    const val ORDERS = "orders"
    const val FAVOURITES = "favourites"
    const val PROFILE = "profile"
    const val FOOD = "food/{foodId}"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val PAYMENT = "payment"
    const val CONFIRMATION = "confirmation/{orderId}"
    const val TRACKING = "tracking/{orderId}"
    const val NOTIFICATIONS = "notifications"
    const val ADDRESSES = "addresses"
    const val ADDRESS_EDIT = "address_edit?addressId={addressId}"
    const val INFO = "info/{page}"

    fun menu(category: String? = null, search: Boolean = false) =
        "menu?category=${category.orEmpty()}&search=$search"
    fun food(id: String) = "food/$id"
    fun confirmation(orderId: String) = "confirmation/$orderId"
    fun tracking(orderId: String) = "tracking/$orderId"
    fun addressEdit(id: Long? = null) = "address_edit?addressId=${id ?: -1L}"
    fun info(page: InfoPage) = "info/${page.name}"
}

enum class InfoPage { ABOUT, PRIVACY, TERMS, HELP }

enum class TopLevelTab(val route: String, val navRoute: String, val label: String, val icon: ImageVector) {
    HOME(Routes.HOME, Routes.HOME, "Home", Icons.Rounded.Home),
    MENU(Routes.MENU, Routes.menu(), "Menu", Icons.Rounded.RestaurantMenu),
    ORDERS(Routes.ORDERS, Routes.ORDERS, "My Orders", Icons.AutoMirrored.Rounded.ReceiptLong),
    FAVOURITES(Routes.FAVOURITES, Routes.FAVOURITES, "Favourites", Icons.Rounded.Favorite),
    PROFILE(Routes.PROFILE, Routes.PROFILE, "Profile", Icons.Rounded.Person),
}
