package com.example

import com.example.data.SeedCatalog
import com.example.data.model.AvailabilityStatus
import com.example.data.model.FulfillmentMode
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
            zoneCacheKey = zone.id,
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
            zoneCacheKey = zone.id,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null
        )
        assertTrue(spanishVegan.any { it.meal.id == "m_vegan_ital" })
    }

    @Test
    fun soldOutMealsAreHiddenAndServicesAreSearchable() {
        val zone = SeedCatalog.zones.first()
        val results = SmartDiscoveryEngine.searchMeals(
            query = "",
            selectedTags = emptySet(),
            fulfillmentMode = FulfillmentMode.DELIVERY,
            radiusMiles = 10,
            closestMatchMode = true,
            userLat = zone.latitude,
            userLng = zone.longitude,
            zoneCacheKey = zone.id,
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
            zoneCacheKey = belizeCityZone.id,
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
            zoneCacheKey = belizeCityZone.id,
            meals = SeedCatalog.meals,
            vendorsById = vendorsById,
            availabilityMap = emptyMap(),
            preferences = null
        )
        assertTrue(toledoResults.any { it.vendor.district == "Toledo District" })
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
}
