package com.gtech.samplefood.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CartItemEntity::class, OrderEntity::class, FavouriteEntity::class, AddressEntity::class, NotificationEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun favouriteDao(): FavouriteDao
    abstract fun addressDao(): AddressDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "samplefood_demo.db")
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
