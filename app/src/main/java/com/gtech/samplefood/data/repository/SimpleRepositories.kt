package com.gtech.samplefood.data.repository

import com.gtech.samplefood.data.local.AddressDao
import com.gtech.samplefood.data.local.AppDatabase
import com.gtech.samplefood.data.local.DemoPreferences
import com.gtech.samplefood.data.local.FavouriteDao
import com.gtech.samplefood.data.local.FavouriteEntity
import com.gtech.samplefood.data.local.NotificationDao
import com.gtech.samplefood.data.local.NotificationEntity
import com.gtech.samplefood.data.local.toDomain
import com.gtech.samplefood.data.local.toEntity
import com.gtech.samplefood.data.mock.DemoSeeder
import com.gtech.samplefood.domain.model.Address
import com.gtech.samplefood.domain.model.NotificationType
import com.gtech.samplefood.domain.repository.AddressRepository
import com.gtech.samplefood.domain.repository.FavouritesRepository
import com.gtech.samplefood.domain.repository.NotificationRepository
import com.gtech.samplefood.domain.repository.SessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FavouritesRepositoryImpl(private val dao: FavouriteDao) : FavouritesRepository {
    override val favouriteIds = dao.observeIds().map { it.toSet() }
    override suspend fun toggle(foodId: String) {
        if (dao.count(foodId) > 0) dao.delete(foodId) else dao.insert(FavouriteEntity(foodId, System.currentTimeMillis()))
    }
}

class AddressRepositoryImpl(private val dao: AddressDao) : AddressRepository {
    override val addresses = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override suspend fun get(id: Long) = dao.get(id)?.toDomain()

    override suspend fun save(address: Address): Long {
        val makeDefault = address.isDefault || dao.count() == 0
        val id = if (address.id == 0L) dao.upsert(address.toEntity()) else address.id.also { dao.upsert(address.toEntity()) }
        if (makeDefault) dao.setDefault(id)
        return id
    }

    override suspend fun delete(id: Long) = dao.deleteKeepingDefault(id)
    override suspend fun setDefault(id: Long) = dao.setDefault(id)
}

class NotificationRepositoryImpl(private val dao: NotificationDao) : NotificationRepository {
    override val notifications = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override val unreadCount = dao.observeUnread()

    override suspend fun add(title: String, body: String, type: NotificationType, orderId: String?) {
        dao.insert(NotificationEntity(title = title, body = body, type = type.name, createdAt = System.currentTimeMillis(), isRead = false, orderId = orderId))
    }

    override suspend fun markRead(id: Long) = dao.markRead(id)
    override suspend fun markAllRead() = dao.markAllRead()
}

class SessionRepositoryImpl(
    private val prefs: DemoPreferences,
    private val database: AppDatabase,
    private val seeder: DemoSeeder,
) : SessionRepository {
    override val onboardingCompleted = prefs.onboardingCompleted
    override suspend fun setOnboardingCompleted() = prefs.setOnboardingCompleted(true)

    override suspend fun logout() {
        database.cartDao().clear()
        prefs.setAppliedCoupon(null)
        prefs.setOnboardingCompleted(false)
    }

    override suspend fun resetDemo() = withContext(Dispatchers.IO) {
        database.clearAllTables()
        prefs.clearAll()
        seeder.seed()
        prefs.setOnboardingCompleted(true)
    }
}
