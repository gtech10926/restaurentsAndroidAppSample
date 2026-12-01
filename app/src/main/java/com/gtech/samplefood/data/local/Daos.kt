package com.gtech.samplefood.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY addedAt")
    fun observeAll(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE foodId = :foodId AND IFNULL(variantId,'') = IFNULL(:variantId,'') AND addOnIds = :addOnIds AND IFNULL(spiceLevel,'') = IFNULL(:spice,'') LIMIT 1")
    suspend fun findMatching(foodId: String, variantId: String?, addOnIds: String, spice: String?): CartItemEntity?

    @Insert
    suspend fun insert(item: CartItemEntity): Long

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateQuantity(id: Long, quantity: Int)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM cart_items")
    suspend fun clear()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY placedAt DESC")
    fun observeAll(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id")
    fun observe(id: String): Flow<OrderEntity?>

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun get(id: String): OrderEntity?

    @Query("SELECT IFNULL(MAX(sequence), 1000) FROM orders")
    suspend fun maxSequence(): Int

    @Query("SELECT * FROM orders WHERE autoProgress = 1")
    suspend fun autoProgressOrders(): List<OrderEntity>

    @Upsert
    suspend fun upsert(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(orders: List<OrderEntity>)

    @Query("DELETE FROM orders")
    suspend fun clear()
}

@Dao
interface FavouriteDao {
    @Query("SELECT foodId FROM favourites ORDER BY addedAt DESC")
    fun observeIds(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM favourites WHERE foodId = :foodId")
    suspend fun count(foodId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FavouriteEntity)

    @Query("DELETE FROM favourites WHERE foodId = :foodId")
    suspend fun delete(foodId: String)

    @Query("DELETE FROM favourites")
    suspend fun clear()
}

@Dao
interface AddressDao {
    @Query("SELECT * FROM addresses ORDER BY isDefault DESC, id")
    fun observeAll(): Flow<List<AddressEntity>>

    @Query("SELECT * FROM addresses WHERE id = :id")
    suspend fun get(id: Long): AddressEntity?

    @Query("SELECT COUNT(*) FROM addresses")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(address: AddressEntity): Long

    @Query("DELETE FROM addresses WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE addresses SET isDefault = (id = :id)")
    suspend fun setDefault(id: Long)

    @Query("SELECT id FROM addresses ORDER BY id LIMIT 1")
    suspend fun firstId(): Long?

    @Query("DELETE FROM addresses")
    suspend fun clear()

    @Transaction
    suspend fun deleteKeepingDefault(id: Long) {
        val wasDefault = get(id)?.isDefault == true
        delete(id)
        if (wasDefault) firstId()?.let { setDefault(it) }
    }
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun observeUnread(): Flow<Int>

    @Insert
    suspend fun insert(item: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM notifications")
    suspend fun clear()
}
