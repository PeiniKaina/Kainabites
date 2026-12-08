package com.example.data.model

import androidx.annotation.DrawableRes

enum class DiscoveryDomain(val label: String) {
    FOOD("Meals & Drinks"),
    SERVICES("Local Services")
}

enum class MealTagCategory(val displayName: String) {
    FLAVOR("Flavor Profile"),
    CUISINE("Cuisine"),
    DIETARY("Dietary"),
    MEAL_TYPE("Meal Type"),
    FEATURE("Special Features")
}

enum class MealTag(val label: String, val category: MealTagCategory) {
    // Flavor Profile
    SPICY("Spicy", MealTagCategory.FLAVOR),
    SAVORY("Savory", MealTagCategory.FLAVOR),
    SWEET("Sweet", MealTagCategory.FLAVOR),
    CRISPY("Crispy / Fried", MealTagCategory.FLAVOR),
    TANGY("Tangy & Lime", MealTagCategory.FLAVOR),

    // Cuisine
    BELIZEAN_LOCAL("Local Belizean", MealTagCategory.CUISINE),
    CREOLE("Creole", MealTagCategory.CUISINE),
    GARIFUNA("Garifuna", MealTagCategory.CUISINE),
    MESTIZO("Mestizo", MealTagCategory.CUISINE),
    MAYA("Maya", MealTagCategory.CUISINE),
    CHINESE_BELIZEAN("Chinese-Belizean", MealTagCategory.CUISINE),

    // Dietary
    VEGAN("Vegan", MealTagCategory.DIETARY),
    VEGETARIAN("Vegetarian", MealTagCategory.DIETARY),
    GLUTEN_FREE("Gluten-Free", MealTagCategory.DIETARY),
    PESCATARIAN("Pescatarian", MealTagCategory.DIETARY),
    SEAFOOD("Seafood", MealTagCategory.DIETARY),

    // Meal Type
    BREAKFAST("Breakfast", MealTagCategory.MEAL_TYPE),
    LUNCH("Lunch", MealTagCategory.MEAL_TYPE),
    DINNER("Dinner", MealTagCategory.MEAL_TYPE),
    SNACK("Snack", MealTagCategory.MEAL_TYPE),
    DRINKS("Drinks", MealTagCategory.MEAL_TYPE),
    DESSERT("Dessert", MealTagCategory.MEAL_TYPE),

    // Special Features
    BUDGET("Budget (<$16 BZ)", MealTagCategory.FEATURE),
    QUICK_PREP("Quick Prep", MealTagCategory.FEATURE),
    HEALTHY("Healthy", MealTagCategory.FEATURE),
    FAMILY_SIZED("Family-Sized", MealTagCategory.FEATURE)
}

enum class AvailabilityStatus(val label: String) {
    AVAILABLE_TODAY("Available Today"),
    ONLY_WEEKENDS("Only on Weekends"),
    SOLD_OUT("Sold Out")
}

enum class FulfillmentMode(val label: String) {
    DELIVERY("Delivery"),
    PICKUP_NEARBY("Pickup Nearby")
}

data class BelizeZone(
    val id: String,
    val name: String,
    val townOrCity: String,
    val district: String,
    val postalHint: String,
    val latitude: Double,
    val longitude: Double
)

data class Vendor(
    val id: String,
    val name: String,
    val tagline: String,
    val zoneId: String,
    val zoneName: String,
    val townOrCity: String,
    val district: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double,
    val reviewCount: Int,
    val baseDeliveryMinutes: Int,
    val supportsDelivery: Boolean,
    val supportsPickup: Boolean,
    val isGraceKennedyPartner: Boolean,
    val socialPromoHandle: String? = null,
    val openHour: Int = 7,
    val closeHour: Int = 21,
    val hoursLabel: String = "7:00 AM – 9:00 PM",
    val phoneNumber: String = "+501-223-4100",
    val streetHint: String = ""
) {
    fun isOpenAtHour(hour24: Int): Boolean {
        return if (openHour <= closeHour) {
            hour24 in openHour until closeHour
        } else {
            hour24 >= openHour || hour24 < closeHour
        }
    }
}

data class MealItem(
    val id: String,
    val vendorId: String,
    val title: String,
    val description: String,
    val priceBzd: Double,
    val prepMinutes: Int,
    val tags: List<MealTag>,
    val localAliases: List<String>,
    val containsPork: Boolean = false,
    val isSeafood: Boolean = false,
    val defaultAvailability: AvailabilityStatus = AvailabilityStatus.AVAILABLE_TODAY,
    val defaultDailySpecial: Boolean = false,
    val isGraceKennedySponsored: Boolean = false,
    val graceKennedyProductTag: String? = null,
    @DrawableRes val imageRes: Int,
    val popularityScore: Int = 85
)

data class MealSearchResult(
    val meal: MealItem,
    val vendor: Vendor,
    val effectiveAvailability: AvailabilityStatus,
    val isDailySpecial: Boolean,
    val distanceMiles: Double,
    val estimatedMinutes: Int,
    val geohash: String,
    val matchScore: Int,
    val matchReasons: List<String>,
    val walkingMinutes: Int = 0,
    val isOpenNow: Boolean = true
)

data class ServiceProvider(
    val id: String,
    val name: String,
    val trade: String,
    val zoneName: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double,
    val responseMinutes: Int,
    val hourlyRateBzd: Double,
    val certifications: List<String>,
    val weekendAvailable: Boolean,
    val keywords: List<String>
)

enum class BelizeBankMethod(
    val displayName: String,
    val subtitle: String
) {
    BELIZE_BANK("Belize Bank E-Pay", "Instant local bank debit • BZ$0 fee"),
    ATLANTIC_BANK("Atlantic Bank Online", "Verified merchant transfer"),
    DIGI_WALLET("DigiWallet Mobile", "QR & mobile number checkout"),
    HERITAGE_BANK("Heritage Bank", "Belizean card & wallet pay"),
    CASH_ON_DELIVERY("Cash on Delivery", "Pay courier in BZ$ or US$")
}

enum class SupplierCategory(val label: String) {
    SEASONINGS("Seasonings & Spices"),
    VEGETABLES("Fresh Vegetables"),
    FOOD("Grains & Pantry Food"),
    SEAFOOD_MEAT("Seafood & Meats"),
    BEVERAGES("Natural Juices & Drinks")
}

enum class SupplierPlanTier(
    val label: String,
    val priceLabel: String,
    val recommendationNote: String
) {
    FREE_STARTER(
        label = "Free Upload",
        priceLabel = "BZ$0 / free",
        recommendationNote = "Start free: list food, seasonings, or produce for local buyers & kitchens."
    ),
    FEATURED_BOOST(
        label = "Featured District Boost",
        priceLabel = "BZ$25 / week",
        recommendationNote = "Recommended upgrade: pin your stock first in Punta Gorda, Belize City & Cayo feeds."
    ),
    VERIFIED_PARTNER(
        label = "Verified Pantry Partner",
        priceLabel = "BZ$75 / month",
        recommendationNote = "Brand badge on matching restaurant dishes + 3% wholesale order settlement."
    )
}
