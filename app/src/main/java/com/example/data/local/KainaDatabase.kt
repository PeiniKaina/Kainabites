package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface KainaDao {
    @Query("SELECT * FROM meal_availability")
    fun observeAllAvailability(): Flow<List<MealAvailabilityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAvailability(entity: MealAvailabilityEntity)

    @Query("SELECT * FROM user_preferences WHERE id = 1")
    fun observePreferences(): Flow<UserPreferencesEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(preferences: UserPreferencesEntity)

    @Query("SELECT * FROM order_history ORDER BY orderedAtMillis DESC LIMIT 20")
    fun observeOrderHistory(): Flow<List<OrderHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderHistoryEntity)

    @Query("SELECT * FROM supplier_products ORDER BY CASE WHEN planTier = 'VERIFIED_PARTNER' THEN 0 WHEN planTier = 'FEATURED_BOOST' THEN 1 ELSE 2 END, createdAtMillis DESC")
    fun observeSupplierProducts(): Flow<List<SupplierProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupplierProduct(product: SupplierProductEntity)

    @Query("UPDATE supplier_products SET planTier = :planTier WHERE id = :productId")
    suspend fun updateSupplierPlanTier(productId: Long, planTier: String)

    @Query("SELECT * FROM custom_daily_meals ORDER BY createdAtMillis DESC")
    fun observeCustomDailyMeals(): Flow<List<CustomDailyMealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomDailyMeals(meals: List<CustomDailyMealEntity>)
}

@Database(
    entities = [
        MealAvailabilityEntity::class,
        UserPreferencesEntity::class,
        OrderHistoryEntity::class,
        SupplierProductEntity::class,
        CustomDailyMealEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class KainaDatabase : RoomDatabase() {
    abstract fun kainaDao(): KainaDao

    companion object {
        @Volatile
        private var INSTANCE: KainaDatabase? = null

        fun getInstance(context: Context): KainaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KainaDatabase::class.java,
                    "kainabites_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
