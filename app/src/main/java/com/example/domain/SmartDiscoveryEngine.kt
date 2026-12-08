package com.example.domain

import com.example.data.local.SupplierProductEntity
import com.example.data.local.UserPreferencesEntity
import com.example.data.model.AvailabilityStatus
import com.example.data.model.FulfillmentMode
import com.example.data.model.MealItem
import com.example.data.model.MealSearchResult
import com.example.data.model.MealTag
import com.example.data.model.ServiceProvider
import com.example.data.model.Vendor
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class ServiceSearchResult(
    val provider: ServiceProvider,
    val distanceMiles: Double,
    val geohash: String,
    val matchScore: Int
)

data class SupplierSearchResult(
    val product: SupplierProductEntity,
    val matchScore: Int
)

data class MealSearchOutcome(
    val localMatches: List<MealSearchResult>,
    val allBelizeFallbackMatches: List<MealSearchResult>,
    val filteredOutByDietaryOrSoldOut: Int
)

object SmartDiscoveryEngine {

    private val synonymMap: Map<String, List<String>> = mapOf(
        "crunchy" to listOf("crispy", "fried", "conch fritters", "garnaches", "fry jacks"),
        "crispy" to listOf("crunchy", "fried", "conch fritters", "garnaches"),
        "fried" to listOf("fry jacks", "conch fritters", "garnaches", "crispy"),
        "ital" to listOf("vegan", "plant", "coconut"),
        "vegana" to listOf("vegan", "ital", "vegetarian"),
        "vegano" to listOf("vegan", "ital", "vegetarian"),
        "picante" to listOf("spicy", "habanero", "chili", "scotch bonnet"),
        "mariscos" to listOf("seafood", "conch", "shrimp", "lobster", "hudut", "ceviche"),
        "desayuno" to listOf("breakfast", "fry jacks", "tacos", "johnny cakes"),
        "postre" to listOf("dessert", "sweet", "coconut tart", "cacao"),
        "dulce" to listOf("sweet", "dessert", "mango", "cacao"),
        "barato" to listOf("budget"),
        "cheap" to listOf("budget"),
        "chicken stew" to listOf("stew chicken"),
        "stew chicken" to listOf("chicken stew"),
        "pollo" to listOf("chicken"),
        "arroz" to listOf("rice"),
        "cerdo" to listOf("pork"),
        "sin gluten" to listOf("gluten-free", "gluten free"),
        "drinks" to listOf("drink", "cooler", "shake", "juice", "cacao", "coconut water", "beverage"),
        "drink" to listOf("drinks", "cooler", "shake", "juice", "cacao", "coconut water", "beverage"),
        "beverage" to listOf("drink", "drinks", "cooler", "shake", "juice"),
        "bebida" to listOf("drink", "drinks", "cooler", "shake", "juice"),
        "chocolate" to listOf("cacao", "cocoa"),
        "cocoa" to listOf("cacao", "chocolate"),
        "snack" to listOf("garnaches", "panades", "fritters", "johnny cakes", "tart"),
        "plomero" to listOf("plumber"),
        "electricista" to listOf("electrician"),
        "pg" to listOf("punta gorda", "toledo"),
        "punta gorda" to listOf("toledo", "punta gorda town")
    )

    private val crossDistrictKeywords = listOf(
        "belmopan", "san pedro", "ambergris", "dangriga", "stann creek", "placencia",
        "punta gorda", "toledo", "pg", "san ignacio", "santa elena", "cayo",
        "orange walk", "corozal", "belize city", "belize district"
    )

    fun distanceMiles(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 3958.8 // Earth radius in miles
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    private const val GEOHASH_BASE32 = "0123456789bcdefghjkmnpqrstuvwxyz"

    fun encodeGeohash(lat: Double, lon: Double, precision: Int = 6): String {
        var latMin = -90.0
        var latMax = 90.0
        var lonMin = -180.0
        var lonMax = 180.0
        var isEven = true
        var bit = 0
        var ch = 0
        val geohash = StringBuilder()

        while (geohash.length < precision) {
            if (isEven) {
                val mid = (lonMin + lonMax) / 2.0
                if (lon >= mid) {
                    ch = ch or (1 shl (4 - bit))
                    lonMin = mid
                } else {
                    lonMax = mid
                }
            } else {
                val mid = (latMin + latMax) / 2.0
                if (lat >= mid) {
                    ch = ch or (1 shl (4 - bit))
                    latMin = mid
                } else {
                    latMax = mid
                }
            }
            isEven = !isEven
            if (bit < 4) {
                bit++
            } else {
                geohash.append(GEOHASH_BASE32[ch])
                bit = 0
                ch = 0
            }
        }
        return geohash.toString()
    }

    fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val temp = dp[j]
                dp[j] = if (a[i - 1] == b[j - 1]) {
                    prev
                } else {
                    1 + min(prev, min(dp[j], dp[j - 1]))
                }
                prev = temp
            }
        }
        return dp[b.length]
    }

    fun isServiceIntent(query: String): Boolean {
        val q = normalizeQuery(query)
        return listOf("plumber", "plomero", "plumbing", "electrician", "electricista", "wiring", "leak", "repair")
            .any { it in q }
    }

    fun normalizeQuery(query: String): String =
        query.trim().replace(Regex("\\s+"), " ").lowercase()

    fun searchMeals(
        query: String,
        selectedTags: Set<MealTag>,
        fulfillmentMode: FulfillmentMode,
        radiusMiles: Int,
        closestMatchMode: Boolean,
        userLat: Double,
        userLng: Double,
        zoneCacheKey: String = "",
        meals: List<MealItem>,
        vendorsById: Map<String, Vendor>,
        availabilityMap: Map<String, Pair<AvailabilityStatus, Boolean>>,
        preferences: UserPreferencesEntity?,
        searchAllBelize: Boolean = false,
        openNowOnly: Boolean = false,
        maxPriceBzd: Double? = null,
        currentHour24: Int = 12
    ): List<MealSearchResult> {
        val outcome = searchMealsWithRecovery(
            query = query,
            selectedTags = selectedTags,
            fulfillmentMode = fulfillmentMode,
            radiusMiles = radiusMiles,
            closestMatchMode = closestMatchMode,
            userLat = userLat,
            userLng = userLng,
            meals = meals,
            vendorsById = vendorsById,
            availabilityMap = availabilityMap,
            preferences = preferences,
            searchAllBelize = searchAllBelize,
            openNowOnly = openNowOnly,
            maxPriceBzd = maxPriceBzd,
            currentHour24 = currentHour24
        )
        return outcome.localMatches
    }

    fun searchMealsWithRecovery(
        query: String,
        selectedTags: Set<MealTag>,
        fulfillmentMode: FulfillmentMode,
        radiusMiles: Int,
        closestMatchMode: Boolean,
        userLat: Double,
        userLng: Double,
        meals: List<MealItem>,
        vendorsById: Map<String, Vendor>,
        availabilityMap: Map<String, Pair<AvailabilityStatus, Boolean>>,
        preferences: UserPreferencesEntity?,
        searchAllBelize: Boolean = false,
        openNowOnly: Boolean = false,
        maxPriceBzd: Double? = null,
        currentHour24: Int = 12
    ): MealSearchOutcome {
        val cleanQuery = normalizeQuery(query)
        val expandedTokens = expandQueryTokens(cleanQuery)
        val crossDistrictMention = crossDistrictKeywords.any { it in cleanQuery }

        val localResults = mutableListOf<MealSearchResult>()
        val nationwideFallback = mutableListOf<MealSearchResult>()
        var hiddenByDietaryOrSoldOut = 0

        for (meal in meals) {
            val vendor = vendorsById[meal.vendorId] ?: continue
            val (effectiveAvail, isSpecial) = availabilityMap[meal.id]
                ?: (meal.defaultAvailability to meal.defaultDailySpecial)

            val textScore = if (cleanQuery.isNotBlank()) {
                computeFuzzyTextScore(expandedTokens, cleanQuery, meal, vendor)
            } else {
                0
            }
            if (cleanQuery.isNotBlank() && textScore <= 0) continue

            val isOpenNow = vendor.isOpenAtHour(currentHour24)
            val soldOut = effectiveAvail == AvailabilityStatus.SOLD_OUT
            val blockedByFulfillment =
                (fulfillmentMode == FulfillmentMode.DELIVERY && !vendor.supportsDelivery) ||
                    (fulfillmentMode == FulfillmentMode.PICKUP_NEARBY && !vendor.supportsPickup)
            val blockedByDietary =
                (preferences?.dislikesPork == true && meal.containsPork) ||
                    (preferences?.veganOnly == true && MealTag.VEGAN !in meal.tags) ||
                    (preferences?.glutenFreeOnly == true && MealTag.GLUTEN_FREE !in meal.tags)
            val blockedByOpenNow = openNowOnly && !isOpenNow
            val blockedByPrice = maxPriceBzd != null && meal.priceBzd > maxPriceBzd

            if (soldOut || blockedByFulfillment || blockedByDietary || blockedByOpenNow || blockedByPrice) {
                if (cleanQuery.isNotBlank() && textScore > 0) {
                    hiddenByDietaryOrSoldOut++
                }
                continue
            }

            // Selected tag filter (must match all selected tags)
            if (selectedTags.isNotEmpty() && !selectedTags.all { it in meal.tags }) continue

            val dist = distanceMiles(userLat, userLng, vendor.latitude, vendor.longitude)
            val walkingMins = kotlin.math.round(dist * 20.0).toInt().coerceAtLeast(2)
            val reasons = mutableListOf<String>()
            var score = 55 + textScore

            if (cleanQuery.isNotBlank()) {
                reasons.add("Matches \"${query.trim()}\"")
            }

            if (selectedTags.isNotEmpty()) {
                score += selectedTags.size * 10
                reasons.add(selectedTags.take(2).joinToString(" • ") { it.label })
            }

            if (preferences?.prefersSeafood == true && meal.isSeafood) {
                score += 12
                reasons.add("Seafood pick")
            }
            if (preferences?.lovesSpicy == true && MealTag.SPICY in meal.tags) {
                score += 8
            }
            if (isSpecial) {
                score += 8
                reasons.add("Today's Special")
            }
            if (isOpenNow) {
                score += 4
            }

            val proximityBoost = ((10.0 - dist.coerceAtMost(10.0)) * 3.0).toInt()
            score += proximityBoost
            if (dist <= 1.2) {
                reasons.add("$walkingMins min walk")
            } else if (dist <= 3.0) {
                reasons.add("${"%.1f".format(dist)} mi away")
            }

            val eta = if (fulfillmentMode == FulfillmentMode.DELIVERY) {
                vendor.baseDeliveryMinutes + (dist * 3.2).toInt()
            } else {
                meal.prepMinutes
            }

            val candidate = MealSearchResult(
                meal = meal,
                vendor = vendor,
                effectiveAvailability = effectiveAvail,
                isDailySpecial = isSpecial,
                distanceMiles = dist,
                estimatedMinutes = eta,
                geohash = encodeGeohash(vendor.latitude, vendor.longitude),
                matchScore = score.coerceIn(60, 99),
                matchReasons = reasons.distinct().take(3),
                walkingMinutes = walkingMins,
                isOpenNow = isOpenNow
            )

            val withinRadius = dist <= radiusMiles.toDouble()
            if (searchAllBelize || crossDistrictMention || withinRadius) {
                localResults.add(candidate)
            } else {
                nationwideFallback.add(candidate)
            }
        }

        fun sortResults(items: List<MealSearchResult>): List<MealSearchResult> = if (closestMatchMode) {
            items.sortedWith(
                compareBy<MealSearchResult> { it.distanceMiles }
                    .thenByDescending { it.matchScore }
            )
        } else {
            items.sortedWith(
                compareByDescending<MealSearchResult> { it.matchScore }
                    .thenBy { it.distanceMiles }
            )
        }

        val sortedLocal = sortResults(localResults)
        val sortedFallback = if (sortedLocal.isEmpty() && (cleanQuery.isNotBlank() || selectedTags.isNotEmpty() || openNowOnly || maxPriceBzd != null)) {
            sortResults(nationwideFallback)
        } else {
            emptyList()
        }

        return MealSearchOutcome(
            localMatches = sortedLocal,
            allBelizeFallbackMatches = sortedFallback,
            filteredOutByDietaryOrSoldOut = hiddenByDietaryOrSoldOut
        )
    }

    fun searchSuppliers(
        query: String,
        districtFilter: String? = null,
        products: List<SupplierProductEntity>
    ): List<SupplierSearchResult> {
        val cleanQuery = normalizeQuery(query)
        val tokens = expandQueryTokens(cleanQuery)
        return products.mapNotNull { product ->
            if (!districtFilter.isNullOrBlank() && product.district != districtFilter) {
                return@mapNotNull null
            }
            val corpus = listOf(
                product.productName,
                product.supplierName,
                product.category,
                product.district,
                product.unitLabel,
                product.contactNote
            ).joinToString(" ").lowercase()

            if (cleanQuery.isBlank()) {
                return@mapNotNull SupplierSearchResult(product = product, matchScore = 75)
            }

            if (cleanQuery in corpus) {
                return@mapNotNull SupplierSearchResult(product = product, matchScore = 96)
            }

            val words = corpus.split(Regex("\\W+")).filter { it.length >= 3 }
            var score = 0
            for (tok in tokens) {
                if (tok in corpus) {
                    score += 24
                } else if (words.any { it.startsWith(tok) || (tok.length >= 3 && levenshtein(tok, it) <= if (tok.length >= 6) 2 else 1) }) {
                    score += 14
                }
            }
            if (score <= 0) null else SupplierSearchResult(product = product, matchScore = (60 + score).coerceIn(60, 99))
        }.sortedByDescending { it.matchScore }
    }

    fun searchServices(
        query: String,
        userLat: Double,
        userLng: Double,
        providers: List<ServiceProvider>
    ): List<ServiceSearchResult> {
        val q = normalizeQuery(query)
        val tokens = expandQueryTokens(q)
        return providers.mapNotNull { provider ->
            val dist = distanceMiles(userLat, userLng, provider.latitude, provider.longitude)
            val corpus = (listOf(provider.name, provider.trade, provider.zoneName) + provider.keywords + provider.certifications)
                .joinToString(" ").lowercase()
            val matches = if (tokens.isEmpty()) 1 else tokens.count { tok ->
                tok in corpus || (tok == "weekend" && provider.weekendAvailable)
            }
            if (tokens.isNotEmpty() && matches == 0) return@mapNotNull null
            ServiceSearchResult(
                provider = provider,
                distanceMiles = dist,
                geohash = encodeGeohash(provider.latitude, provider.longitude),
                matchScore = (75 + matches * 8 - dist.toInt()).coerceIn(60, 99)
            )
        }.sortedBy { it.distanceMiles }
    }

    private fun expandQueryTokens(cleanQuery: String): List<String> {
        if (cleanQuery.isBlank()) return emptyList()
        val stopWords = setOf("find", "me", "near", "in", "a", "an", "the", "with", "for", "i", "want", "something", "to", "eat", "who", "works")
        val rawTokens = cleanQuery.split(Regex("[\\s,]+"))
            .filter { it.length >= 2 && it !in stopWords }
        val expanded = rawTokens.toMutableSet()
        for ((phrase, targets) in synonymMap) {
            if (phrase in cleanQuery) {
                expanded.addAll(targets)
            }
        }
        return expanded.toList()
    }

    private fun computeFuzzyTextScore(
        tokens: List<String>,
        fullQuery: String,
        meal: MealItem,
        vendor: Vendor
    ): Int {
        val searchableParts = buildList {
            add(meal.title.lowercase())
            add(meal.description.lowercase())
            meal.graceKennedyProductTag?.let { add(it.lowercase()) }
            add(vendor.name.lowercase())
            add(vendor.tagline.lowercase())
            add(vendor.zoneName.lowercase())
            add(vendor.townOrCity.lowercase())
            add(vendor.district.lowercase())
            vendor.socialPromoHandle?.let { add(it.lowercase()) }
            addAll(meal.localAliases.map { it.lowercase() })
            addAll(meal.tags.map { it.label.lowercase() })
        }

        val joined = searchableParts.joinToString(" ")
        if (fullQuery in joined) return 48

        val words = joined.split(Regex("\\W+")).filter { it.length >= 3 }
        var score = 0
        for (tok in tokens) {
            if (tok in joined) {
                score += 24
            } else {
                val hasPrefixOrFuzzy = words.any { word ->
                    word.startsWith(tok) ||
                        (tok.length >= 3 && levenshtein(tok, word) <= if (tok.length >= 6) 2 else 1)
                }
                if (hasPrefixOrFuzzy) score += 15
            }
        }
        return score
    }
}
