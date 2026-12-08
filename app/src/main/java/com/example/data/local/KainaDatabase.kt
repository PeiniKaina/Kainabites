package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

    @Query("UPDATE order_history SET status = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, status: String)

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

    @Query("SELECT mealId FROM favorite_meals ORDER BY savedAtMillis DESC")
    fun observeFavoriteMealIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavoriteMeal(favorite: FavoriteMealEntity)

    @Query("DELETE FROM favorite_meals WHERE mealId = :mealId")
    suspend fun deleteFavoriteMeal(mealId: String)

    @Query("SELECT * FROM listing_reports ORDER BY reportedAtMillis DESC LIMIT 30")
    fun observeListingReports(): Flow<List<ListingReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListingReport(report: ListingReportEntity)

    @Query("UPDATE listing_reports SET status = 'RESOLVED' WHERE id = :reportId")
    suspend fun resolveListingReport(reportId: Long)
}

@Database(
    entities = [
        MealAvailabilityEntity::class,
        UserPreferencesEntity::class,
        OrderHistoryEntity::class,
        SupplierProductEntity::class,
        CustomDailyMealEntity::class,
        FavoriteMealEntity::class,
        ListingReportEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class KainaDatabase : RoomDatabase() {
    abstract fun kainaDao(): KainaDao

    companion object {
        @Volatile
        private var INSTANCE: KainaDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE order_history ADD COLUMN quantity INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE order_history ADD COLUMN status TEXT NOT NULL DEFAULT 'PREPARING'")
                db.execSQL("CREATE TABLE IF NOT EXISTS favorite_meals (mealId TEXT NOT NULL PRIMARY KEY, savedAtMillis INTEGER NOT NULL)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS listing_reports (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "mealId TEXT NOT NULL, " +
                        "mealTitle TEXT NOT NULL, " +
                        "vendorName TEXT NOT NULL, " +
                        "issueType TEXT NOT NULL, " +
                        "note TEXT NOT NULL, " +
                        "status TEXT NOT NULL DEFAULT 'OPEN', " +
                        "reportedAtMillis INTEGER NOT NULL)"
                )
            }
        }

        fun getInstance(context: Context): KainaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KainaDatabase::class.java,
                    "kainabites_local.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
