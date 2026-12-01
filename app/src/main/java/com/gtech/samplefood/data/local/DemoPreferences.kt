package com.gtech.samplefood.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "samplefood_demo_prefs")

/** Small key-value preferences backed by DataStore. */
class DemoPreferences(private val context: Context) {
    private object Keys {
        val Onboarding = booleanPreferencesKey("onboarding_completed")
        val Seeded = booleanPreferencesKey("demo_seeded")
        val Coupon = stringPreferencesKey("applied_coupon")
        val RestaurantOpen = booleanPreferencesKey("restaurant_open")
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { it[Keys.Onboarding] ?: false }
    val appliedCoupon: Flow<String?> = context.dataStore.data.map { it[Keys.Coupon] }
    val restaurantOpen: Flow<Boolean> = context.dataStore.data.map { it[Keys.RestaurantOpen] ?: true }

    suspend fun isSeeded(): Boolean = context.dataStore.data.first()[Keys.Seeded] ?: false
    suspend fun setSeeded(value: Boolean) = set(Keys.Seeded, value)
    suspend fun setOnboardingCompleted(value: Boolean) = set(Keys.Onboarding, value)
    suspend fun setRestaurantOpen(value: Boolean) = set(Keys.RestaurantOpen, value)
    suspend fun setAppliedCoupon(code: String?) {
        context.dataStore.edit { if (code == null) it.remove(Keys.Coupon) else it[Keys.Coupon] = code }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }

    private suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { it[key] = value }
    }
}
