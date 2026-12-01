package com.gtech.samplefood.di

import android.content.Context
import com.gtech.samplefood.data.local.AppDatabase
import com.gtech.samplefood.data.local.DemoPreferences
import com.gtech.samplefood.data.mock.DemoSeeder
import com.gtech.samplefood.data.repository.AddressRepositoryImpl
import com.gtech.samplefood.data.repository.CartRepositoryImpl
import com.gtech.samplefood.data.repository.FavouritesRepositoryImpl
import com.gtech.samplefood.data.repository.MenuRepositoryImpl
import com.gtech.samplefood.data.repository.NotificationRepositoryImpl
import com.gtech.samplefood.data.repository.OrderRepositoryImpl
import com.gtech.samplefood.data.repository.SessionRepositoryImpl
import com.gtech.samplefood.domain.model.CheckoutDraft
import com.gtech.samplefood.domain.repository.AddressRepository
import com.gtech.samplefood.domain.repository.CartRepository
import com.gtech.samplefood.domain.repository.FavouritesRepository
import com.gtech.samplefood.domain.repository.MenuRepository
import com.gtech.samplefood.domain.repository.NotificationRepository
import com.gtech.samplefood.domain.repository.OrderRepository
import com.gtech.samplefood.domain.repository.SessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Lightweight manual dependency container – avoids a DI framework for a demo-sized app. */
class AppContainer(context: Context) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val database = AppDatabase.create(context)
    private val prefs = DemoPreferences(context)
    private val seeder = DemoSeeder(database, prefs)

    val menuRepository: MenuRepository = MenuRepositoryImpl(prefs, appScope)
    val cartRepository: CartRepository = CartRepositoryImpl(database.cartDao(), menuRepository, prefs)
    val notificationRepository: NotificationRepository = NotificationRepositoryImpl(database.notificationDao())
    val orderRepository: OrderRepository = OrderRepositoryImpl(database.orderDao(), notificationRepository, appScope)
    val favouritesRepository: FavouritesRepository = FavouritesRepositoryImpl(database.favouriteDao())
    val addressRepository: AddressRepository = AddressRepositoryImpl(database.addressDao())
    val sessionRepository: SessionRepository = SessionRepositoryImpl(prefs, database, seeder)

    /** Holds the checkout while the user is on the demo payment screen. In-memory only. */
    @Volatile var pendingCheckout: CheckoutDraft? = null

    init {
        appScope.launch {
            seeder.seedIfNeeded()
            orderRepository.resumeSimulations()
        }
    }
}
