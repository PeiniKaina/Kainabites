package com.example.data

import com.example.data.local.CustomDailyMealEntity
import com.example.data.local.FavoriteMealEntity
import com.example.data.local.KainaDao
import com.example.data.local.ListingReportEntity
import com.example.data.local.MealAvailabilityEntity
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.SupplierProductEntity
import com.example.data.local.UserPreferencesEntity
import com.example.data.model.AvailabilityStatus
import com.example.data.model.BelizeBankMethod
import com.example.data.model.FulfillmentMode
import com.example.data.model.SupplierCategory
import com.example.data.model.SupplierPlanTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class KainaRepository(private val dao: KainaDao) {

    fun observeAvailabilityMap(): Flow<Map<String, Pair<AvailabilityStatus, Boolean>>> =
        dao.observeAllAvailability().map { list ->
            list.associate { entity ->
                val status = enumValues<AvailabilityStatus>()
                    .firstOrNull { it.name == entity.status }
                    ?: AvailabilityStatus.AVAILABLE_TODAY
                entity.mealId to (status to entity.isDailySpecial)
            }
        }

    fun observePreferences(): Flow<UserPreferencesEntity> =
        dao.observePreferences().map { pref ->
            pref ?: defaultPreferences()
        }

    fun observeOrderHistory(): Flow<List<OrderHistoryEntity>> =
        dao.observeOrderHistory()

    fun observeSupplierProducts(): Flow<List<SupplierProductEntity>> =
        dao.observeSupplierProducts()

    fun observeCustomDailyMeals(): Flow<List<CustomDailyMealEntity>> =
        dao.observeCustomDailyMeals()

    fun observeFavoriteMealIds(): Flow<Set<String>> =
        dao.observeFavoriteMealIds().map { it.toSet() }

    fun observeListingReports(): Flow<List<ListingReportEntity>> =
        dao.observeListingReports()

    suspend fun ensureSeeded() {
        val currentPrefs = dao.observePreferences().firstOrNull()
        if (currentPrefs == null) {
            dao.upsertPreferences(defaultPreferences())
        }
        val currentOrders = dao.observeOrderHistory().firstOrNull().orEmpty()
        if (currentOrders.isEmpty()) {
            dao.insertOrder(
                OrderHistoryEntity(
                    mealId = "m_stew_chicken",
                    mealTitle = "Belizean Stew Chicken, Rice & Beans",
                    vendorName = "Nerie's Creole Kitchen",
                    priceBzd = 15.0,
                    fulfillmentMode = FulfillmentMode.DELIVERY.label,
                    paymentMethod = BelizeBankMethod.ATLANTIC_BANK.displayName,
                    orderedAtMillis = System.currentTimeMillis() - 86_400_000L,
                    quantity = 1,
                    status = "DELIVERED"
                )
            )
        }
        val currentSuppliers = dao.observeSupplierProducts().firstOrNull().orEmpty()
        if (currentSuppliers.isEmpty()) {
            val now = System.currentTimeMillis()
            listOf(
                SupplierProductEntity(
                    supplierName = "Toledo Farmers Co-op (PG)",
                    productName = "Organic Recado, Ginger & Habanero Pack",
                    category = SupplierCategory.SEASONINGS.name,
                    district = "Toledo District",
                    unitLabel = "5 lb Crate",
                    priceBzd = 24.0,
                    planTier = SupplierPlanTier.FEATURED_BOOST.name,
                    contactNote = "WhatsApp +501-620-4100 • PG Market",
                    createdAtMillis = now - 3_600_000L
                ),
                SupplierProductEntity(
                    supplierName = "Stann Creek Valley Growers",
                    productName = "Fresh Green Plantains, Cassava & Callaloo",
                    category = SupplierCategory.VEGETABLES.name,
                    district = "Stann Creek District",
                    unitLabel = "25 lb Sack",
                    priceBzd = 32.0,
                    planTier = SupplierPlanTier.FREE_STARTER.name,
                    contactNote = "Daily bus & van drop to Dangriga / Belize City",
                    createdAtMillis = now - 7_200_000L
                ),
                SupplierProductEntity(
                    supplierName = "Grace Caribbean Pantry Wholesale",
                    productName = "Grace Coconut Milk & Red Kidney Beans (Case)",
                    category = SupplierCategory.FOOD.name,
                    district = "Belize District",
                    unitLabel = "24-Tin Case",
                    priceBzd = 68.0,
                    planTier = SupplierPlanTier.VERIFIED_PARTNER.name,
                    contactNote = "Official Partner • Next-day kitchen restock",
                    createdAtMillis = now - 10_800_000L
                )
            ).forEach { dao.upsertSupplierProduct(it) }
        }
    }

    suspend fun setMealAvailability(
        mealId: String,
        status: AvailabilityStatus,
        isDailySpecial: Boolean,
        activeDate: String
    ) {
        dao.upsertAvailability(
            MealAvailabilityEntity(
                mealId = mealId,
                status = status.name,
                isDailySpecial = isDailySpecial,
                activeDate = activeDate
            )
        )
    }

    suspend fun savePreferences(preferences: UserPreferencesEntity) {
        dao.upsertPreferences(preferences)
    }

    suspend fun placeOrder(
        mealId: String,
        mealTitle: String,
        vendorName: String,
        unitPriceBzd: Double,
        quantity: Int,
        fulfillmentMode: FulfillmentMode,
        paymentMethod: BelizeBankMethod
    ) {
        val safeQty = quantity.coerceIn(1, 20)
        dao.insertOrder(
            OrderHistoryEntity(
                mealId = mealId,
                mealTitle = mealTitle,
                vendorName = vendorName,
                priceBzd = unitPriceBzd * safeQty,
                fulfillmentMode = fulfillmentMode.label,
                paymentMethod = paymentMethod.displayName,
                orderedAtMillis = System.currentTimeMillis(),
                quantity = safeQty,
                status = "PREPARING"
            )
        )
    }

    suspend fun advanceOrderStatus(orderId: Long, currentStatus: String) {
        val next = when (currentStatus) {
            "PREPARING" -> "READY_FOR_PICKUP_OR_EN_ROUTE"
            "READY_FOR_PICKUP_OR_EN_ROUTE" -> "DELIVERED"
            else -> "PREPARING"
        }
        dao.updateOrderStatus(orderId, next)
    }

    suspend fun toggleFavorite(mealId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.deleteFavoriteMeal(mealId)
        } else {
            dao.upsertFavoriteMeal(FavoriteMealEntity(mealId = mealId, savedAtMillis = System.currentTimeMillis()))
        }
    }

    suspend fun addSupplierProduct(
        supplierName: String,
        productName: String,
        category: SupplierCategory,
        district: String,
        unitLabel: String,
        priceBzd: Double,
        contactNote: String,
        planTier: SupplierPlanTier = SupplierPlanTier.FREE_STARTER
    ) {
        dao.upsertSupplierProduct(
            SupplierProductEntity(
                supplierName = supplierName.trim(),
                productName = productName.trim(),
                category = category.name,
                district = district,
                unitLabel = unitLabel.trim().ifBlank { "1 Unit" },
                priceBzd = priceBzd.coerceAtLeast(1.0),
                planTier = planTier.name,
                contactNote = contactNote.trim().ifBlank { "Direct WhatsApp order" },
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun upgradeSupplierPlan(productId: Long, tier: SupplierPlanTier) {
        dao.updateSupplierPlanTier(productId, tier.name)
    }

    suspend fun publishCustomDailyMeals(meals: List<CustomDailyMealEntity>) {
        if (meals.isNotEmpty()) {
            dao.upsertCustomDailyMeals(meals)
        }
    }

    suspend fun submitListingReport(
        mealId: String,
        mealTitle: String,
        vendorName: String,
        issueType: String,
        note: String
    ) {
        dao.insertListingReport(
            ListingReportEntity(
                mealId = mealId,
                mealTitle = mealTitle,
                vendorName = vendorName,
                issueType = issueType,
                note = note.trim(),
                status = "OPEN",
                reportedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun resolveListingReport(reportId: Long) {
        dao.resolveListingReport(reportId)
    }

    companion object {
        fun defaultPreferences() = UserPreferencesEntity(
            id = 1,
            selectedZoneId = SeedCatalog.zones.first().id,
            customAddress = "",
            prefersSeafood = true,
            dislikesPork = false,
            veganOnly = false,
            glutenFreeOnly = false,
            lovesSpicy = true,
            fulfillmentMode = FulfillmentMode.DELIVERY.name,
            radiusMiles = 6,
            preferredLanguage = "English / Kriol"
        )
    }
}
