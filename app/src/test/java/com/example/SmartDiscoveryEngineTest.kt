package com.example

import com.example.data.SeedCatalog
import com.example.data.local.SupplierProductEntity
import com.example.data.local.UserPreferencesEntity
import com.example.data.model.AvailabilityStatus
import com.example.data.model.FulfillmentMode
import com.example.data.model.MealTag
import com.example.data.model.SupplierCategory
import com.example.data.model.SupplierPlanTier
import com.example.domain.DailyMenuParser
import com.example.domain.SmartDiscoveryEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartDiscoveryEngineTest {

    private val vendorsById = SeedCatalog.vendors.associateBy { it.id }

    @Test
    fun geohashAndDistanceWorkForBelizeCity() {
        val zone = SeedCatalog.zones.first()
        val geohash = SmartDiscoveryEngine.encodeGeohash(zone.latitude, zone.longitude)
        assertEquals(6, geohash.length)
        val dist = SmartDiscoveryEngine.distanceMiles(zone.latitude, zone.longitude, zone.latitude, zone.longitude)
        assertEquals(0.0, dist, 0.001)
    }

    @Test
    fun normalizedSearchHandlesStewChickenWhitespaceAndCaseVariations() {
        val zone = SeedCatalog.zones.first()
        val queries = listOf("stew", "Stew Chicken", "  stew   chicken ", "RICE AND BEANS", "fry jacks", "hudut")
        for (q in queries) {
            val results = SmartDiscoveryEngine.searchMeals(
                query = q,
                selectedTags = emptySet(),
                fulfillmentMode = FulfillmentMode.DELIVERY,
                radiusMiles = 6,
                closestMatchMode = false,
                userLat = zone.latitude,
                userLng = zone.longitude,
                meals = SeedCatalog.meals,
                vendorsById = vendorsById,
                availabilityMap = emptyMap(),
                preferences = null
            )
            assertTrue("Expected non-empty results for '$q'", results.isNotEmpty())
        }
    }

    @Test
    fun belizeCatalogSupportsDrinksCacaoJohnnyCakesAndSnacks() {
        val zone = SeedCatalog.zones.first()
        val drinkResults = SmartDiscoveryEngine.searchMeals(
            query = "drinks",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = false,
            userLat = zone.latitude,
            userLng = zone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null,
            searchAllBelize = true
        )
        assertTrue(drinkResults.any { MealTag.DRINKS in it.meal.tags })

        val cacaoResults = SmartDiscoveryEngine.searchMeals(
            query = "cacao",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = false,
            userLat = zone.latitude,
            userLng = zone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null,
            searchAllBelize = true
        )
        assertTrue(cacaoResults.any { it.meal.id == "m_toledo_cacao_latte" || it.meal.id == "m_pg_cacao_chicken" })

        val johnnyResults = SmartDiscoveryEngine.searchMeals(
            query = "johnny cake",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 6,
            closestMatchMode = false,
            userLat = zone.latitude,
            userLng = zone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null
        )
        assertTrue(johnnyResults.any { it.meal.id == "m_johnny_cakes" })
    }

    @Test
    fun fuzzyAndSynonymSearchFindsCrunchyAndVeganDishes() {
        val zone = SeedCatalog.zones.first()
        val crunchyResults = SmartDiscoveryEngine.searchMeals(
            query = "crunchy",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = false,
            userLat = zone.latitude,
            userLng = zone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null
        )
        assertTrue(crunchyResults.any { it.meal.id == "m_conch_fritters" || it.meal.id == "m_garnaches" })

        val spanishVegan = SmartDiscoveryEngine.searchMeals(
            query = "comida vegana",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = false,
            userLat = zone.latitude,
            userLng = zone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null
        )
        assertTrue(spanishVegan.any { it.meal.id == "m_vegan_ital" })

        // Typo tolerance: "garnache" / "hudoot"
        val typoHudut = SmartDiscoveryEngine.searchMeals(
            query = "hudoot",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = false,
            userLat = zone.latitude,
            userLng = zone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null
        )
        assertTrue(typoHudut.any { it.meal.id == "m_hudut" })
    }

    @Test
    fun emptyLocalRadiusTriggersAllBelizeFallbackAndReportsDietaryExclusions() {
        // User is in Punta Gorda searching for "Conch Fritters" (which is in Belize City)
        val pgZone = SeedCatalog.zones.first { it.id == "punta_gorda_town" }
        val outcome = SmartDiscoveryEngine.searchMealsWithRecovery(
            query = "conch fritters",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 6,
            closestMatchMode = true,
            userLat = pgZone.latitude,
            userLng = pgZone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null
        )
        assertTrue(outcome.localMatches.isEmpty())
        assertTrue(outcome.allBelizeFallbackMatches.any { it.meal.id == "m_conch_fritters" })

        // Dietary filter tracking: searching "pork" with dislikesPork=true reports hidden match count
        val bzZone = SeedCatalog.zones.first()
        val porkPrefs = UserPreferencesEntity(
            selectedZoneId = bzZone.id,
            customAddress = "",
            prefersSeafood = true,
            dislikesPork = true,
            veganOnly = false,
            glutenFreeOnly = false,
            lovesSpicy = true,
            fulfillmentMode = FulfillmentMode.DELIVERY.name,
            radiusMiles = 10,
            preferredLanguage = "English"
        )
        val porkOutcome = SmartDiscoveryEngine.searchMealsWithRecovery(
            query = "tamales",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = false,
            userLat = bzZone.latitude,
            userLng = bzZone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = porkPrefs
        )
        assertTrue(porkOutcome.localMatches.isEmpty())
        assertTrue(porkOutcome.filteredOutByDietaryOrSoldOut >= 1)
    }

    @Test
    fun soldOutMealsAreHiddenAndServicesAndSuppliersAreSearchable() {
        val zone = SeedCatalog.zones.first()
        val results = SmartDiscoveryEngine.searchMeals(
            query = "",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = true,
            userLat = zone.latitude,
            userLng = zone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = mapOf("m_hudut" to (AvailabilityStatus.SOLD_OUT to false)),
            preferences = null
        )
        assertFalse(results.any { it.meal.id == "m_hudut" })
        assertTrue(SmartDiscoveryEngine.isServiceIntent("find a plumber near me who works weekends"))
        val plumbers = SmartDiscoveryEngine.searchServices(
            query = "plumber weekend",
            userLat = zone.latitude,
            userLng = zone.longitude,
            providers = SeedCatalog.serviceProviders
        )
        assertTrue(plumbers.isNotEmpty())

        val suppliers = listOf(
            SupplierProductEntity(
                id = 1,
                supplierName = "Toledo Farmers Co-op (PG)",
                productName = "Organic Recado, Ginger & Habanero Pack",
                category = SupplierCategory.SEASONINGS.name,
                district = "Toledo District",
                unitLabel = "5 lb Crate",
                priceBzd = 24.0,
                planTier = SupplierPlanTier.FEATURED_BOOST.name,
                contactNote = "PG Market",
                createdAtMillis = 0L
            )
        )
        val supMatches = SmartDiscoveryEngine.searchSuppliers("recado", products = suppliers)
        assertEquals(1, supMatches.size)
    }

    @Test
    fun puntaGordaAndToledoDistrictSearchReturnsLocalMeals() {
        val belizeCityZone = SeedCatalog.zones.first()
        val pgResults = SmartDiscoveryEngine.searchMeals(
            query = "Punta Gorda",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 6,
            closestMatchMode = false,
            userLat = belizeCityZone.latitude,
            userLng = belizeCityZone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null
        )
        assertTrue(pgResults.any { it.vendor.townOrCity == "Punta Gorda Town" })

        val toledoResults = SmartDiscoveryEngine.searchMeals(
            query = "Toledo",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 6,
            closestMatchMode = false,
            userLat = belizeCityZone.latitude,
            userLng = belizeCityZone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null
        )
        assertTrue(toledoResults.any { it.vendor.district == "Toledo District" })
    }

    @Test
    fun tagAndFulfillmentFiltersCombineCleanly() {
        val zone = SeedCatalog.zones.first()
        val budgetSeafoodPickup = SmartDiscoveryEngine.searchMeals(
            query = "",
            selectedTags = setOf(MealTag.SEAFOOD, MealTag.GLUTEN_FREE),
            fulfillmentMode = FulfillmentMode.PICKUP_NEARBY,
            radiusMiles = 10,
            closestMatchMode = false,
            userLat = zone.latitude,
            userLng = zone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null
        )
        assertTrue(budgetSeafoodPickup.isNotEmpty())
        assertTrue(budgetSeafoodPickup.all { it.vendor.supportsPickup && MealTag.SEAFOOD in it.meal.tags && MealTag.GLUTEN_FREE in it.meal.tags })
    }

    @Test
    fun dailyTextMenuParserExtractsPricesSpecialsAndSoldOut() {
        val rawText = """
            Toledo Coconut Snapper Stew - BZ$22.50 [SPECIAL]
            Hot Fry Jacks & Beans - $11
            Pork Tamales - 14 [SOLD OUT]
        """.trimIndent()
        val parsed = DailyMenuParser.parseTextMenu(rawText, vendorId = "v_pg_walagante")
        assertEquals(3, parsed.size)
        assertEquals("Toledo Coconut Snapper Stew", parsed[0].title)
        assertEquals(22.50, parsed[0].priceBzd, 0.01)
        assertTrue(parsed[0].isDailySpecial)
        assertEquals(AvailabilityStatus.AVAILABLE_TODAY.name, parsed[0].availability)

        assertEquals("Hot Fry Jacks & Beans", parsed[1].title)
        assertEquals(11.0, parsed[1].priceBzd, 0.01)

        assertEquals(AvailabilityStatus.SOLD_OUT.name, parsed[2].availability)
        val converted = DailyMenuParser.toMealItem(parsed[0])
        assertTrue(converted.isSeafood)
    }

    @Test
    fun openNowBudgetAndWalkingMinutesFiltersWorkAccurately() {
        val orangeWalkZone = SeedCatalog.zones.first { it.id == "orange_walk_town" }
        // At 6 AM, Sugar City Morning Tacos (6 AM - 2 PM) is open; at 8 PM (20), it is closed
        val morningResults = SmartDiscoveryEngine.searchMeals(
            query = "",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = false,
            userLat = orangeWalkZone.latitude,
            userLng = orangeWalkZone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null,
            openNowOnly = true,
            currentHour24 = 7
        )
        assertTrue(morningResults.any { it.vendor.id == "v_orange_walk_tacos" && it.isOpenNow && it.walkingMinutes >= 2 })

        val nightResults = SmartDiscoveryEngine.searchMeals(
            query = "",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = false,
            userLat = orangeWalkZone.latitude,
            userLng = orangeWalkZone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null,
            openNowOnly = true,
            currentHour24 = 20
        )
        assertFalse(nightResults.any { it.vendor.id == "v_orange_walk_tacos" })

        val bzZone = SeedCatalog.zones.first()
        val under15Outcome = SmartDiscoveryEngine.searchMealsWithRecovery(
            query = "",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = false,
            userLat = bzZone.latitude,
            userLng = bzZone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null,
            maxPriceBzd = 15.0,
            currentHour24 = 12
        )
        assertTrue(under15Outcome.localMatches.isNotEmpty())
        assertTrue(under15Outcome.localMatches.all { it.meal.priceBzd <= 15.0 })

        val hudutUnder15Outcome = SmartDiscoveryEngine.searchMealsWithRecovery(
            query = "hudut",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = false,
            userLat = bzZone.latitude,
            userLng = bzZone.longitude,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null,
            maxPriceBzd = 15.0,
            currentHour24 = 12
        )
        assertFalse(hudutUnder15Outcome.localMatches.any { it.meal.id == "m_hudut" })
        assertTrue(hudutUnder15Outcome.localMatches.all { it.meal.priceBzd <= 15.0 })
        assertTrue(hudutUnder15Outcome.filteredOutByDietaryOrSoldOut >= 1)
    }
}
