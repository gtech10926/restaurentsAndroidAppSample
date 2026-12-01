package com.gtech.samplefood.domain.repository

import com.gtech.samplefood.domain.model.Address
import com.gtech.samplefood.domain.model.AddOn
import com.gtech.samplefood.domain.model.AppNotification
import com.gtech.samplefood.domain.model.Banner
import com.gtech.samplefood.domain.model.CartLine
import com.gtech.samplefood.domain.model.Category
import com.gtech.samplefood.domain.model.CheckoutDraft
import com.gtech.samplefood.domain.model.Coupon
import com.gtech.samplefood.domain.model.Customer
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.domain.model.NotificationType
import com.gtech.samplefood.domain.model.Order
import com.gtech.samplefood.domain.model.OrderStatus
import com.gtech.samplefood.domain.model.Restaurant
import com.gtech.samplefood.domain.model.SpiceLevel
import com.gtech.samplefood.domain.model.Variant
import com.gtech.samplefood.domain.usecase.CouponResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface MenuRepository {
    /** Emits the menu after a short simulated network load, so screens can show skeletons. */
    val menu: Flow<List<FoodItem>>
    val categories: List<Category>
    val banners: List<Banner>
    val coupons: List<Coupon>
    val restaurant: StateFlow<Restaurant>
    val customer: Customer
    fun food(id: String): FoodItem?
    fun category(id: String): Category?
    fun coupon(code: String): Coupon?
    suspend fun setRestaurantOpen(open: Boolean)
}

interface CartRepository {
    val lines: Flow<List<CartLine>>
    val appliedCoupon: Flow<Coupon?>
    suspend fun add(food: FoodItem, variant: Variant?, addOns: List<AddOn>, spice: SpiceLevel?, quantity: Int)
    suspend fun updateQuantity(lineId: Long, quantity: Int)
    suspend fun remove(lineId: Long)
    suspend fun clear()
    suspend fun applyCoupon(code: String, subtotal: Int): CouponResult
    suspend fun removeCoupon()
}

interface OrderRepository {
    val orders: Flow<List<Order>>
    fun order(id: String): Flow<Order?>
    suspend fun placeOrder(draft: CheckoutDraft, paid: Boolean): Order
    suspend fun advance(orderId: String)
    suspend fun updateStatus(orderId: String, status: OrderStatus)
    suspend fun cancel(orderId: String)
    /** Re-starts the demo status simulation for active orders after process start. */
    fun resumeSimulations()
}

interface FavouritesRepository {
    val favouriteIds: Flow<Set<String>>
    suspend fun toggle(foodId: String)
}

interface AddressRepository {
    val addresses: Flow<List<Address>>
    suspend fun get(id: Long): Address?
    suspend fun save(address: Address): Long
    suspend fun delete(id: Long)
    suspend fun setDefault(id: Long)
}

interface NotificationRepository {
    val notifications: Flow<List<AppNotification>>
    val unreadCount: Flow<Int>
    suspend fun add(title: String, body: String, type: NotificationType, orderId: String? = null)
    suspend fun markRead(id: Long)
    suspend fun markAllRead()
}

interface SessionRepository {
    val onboardingCompleted: Flow<Boolean>
    suspend fun setOnboardingCompleted()
    /** Signs the demo customer out: clears the cart and returns to onboarding. Order history is kept. */
    suspend fun logout()
    /** Wipes all local demo data and re-seeds sample content. */
    suspend fun resetDemo()
}
