package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_availability")
data class MealAvailabilityEntity(
    @PrimaryKey val mealId: String,
    val status: String,
    val isDailySpecial: Boolean,
    val activeDate: String
)

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val selectedZoneId: String,
    val customAddress: String,
    val prefersSeafood: Boolean,
    val dislikesPork: Boolean,
    val veganOnly: Boolean,
    val glutenFreeOnly: Boolean,
    val lovesSpicy: Boolean,
    val fulfillmentMode: String,
    val radiusMiles: Int,
    val preferredLanguage: String
)

@Entity(tableName = "order_history")
data class OrderHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealId: String,
    val mealTitle: String,
    val vendorName: String,
    val priceBzd: Double,
    val fulfillmentMode: String,
    val paymentMethod: String,
    val orderedAtMillis: Long,
    val quantity: Int = 1,
    val status: String = "PREPARING"
)

@Entity(tableName = "supplier_products")
data class SupplierProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplierName: String,
    val productName: String,
    val category: String,
    val district: String,
    val unitLabel: String,
    val priceBzd: Double,
    val planTier: String,
    val contactNote: String,
    val createdAtMillis: Long
)

@Entity(tableName = "custom_daily_meals")
data class CustomDailyMealEntity(
    @PrimaryKey val id: String,
    val vendorId: String,
    val title: String,
    val description: String,
    val priceBzd: Double,
    val availability: String,
    val isDailySpecial: Boolean,
    val sourceChannel: String,
    val createdAtMillis: Long
)

@Entity(tableName = "favorite_meals")
data class FavoriteMealEntity(
    @PrimaryKey val mealId: String,
    val savedAtMillis: Long
)

@Entity(tableName = "listing_reports")
data class ListingReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealId: String,
    val mealTitle: String,
    val vendorName: String,
    val issueType: String,
    val note: String,
    val status: String = "OPEN",
    val reportedAtMillis: Long
)
