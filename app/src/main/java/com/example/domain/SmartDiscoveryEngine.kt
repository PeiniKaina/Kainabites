package com.example.domain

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

object SmartDiscoveryEngine {

    private val zoneCache = mutableMapOf<String, List<MealSearchResult>>()

    private val synonymMap: Map<String, List<String>> = mapOf(
        "crunchy" to listOf("crispy", "fried", "conch fritters", "garnaches", "fry jacks"),
        "crispy" to listOf("crunchy", "fried", "conch fritters", "garnaches"),
        "fried" to listOf("fry jacks", "conch fritters", "garnaches", "crispy"),
        "ital" to listOf("vegan", "plant", "coconut"),
        "vegana" to listOf("vegan", "ital", "vegetarian"),
        "vegano" to listOf("vegan", "ital", "vegetarian"),
        "picante" to listOf("spicy", "habanero", "chili", "scotch bonnet"),
        "mariscos" to listOf("seafood", "conch", "shrimp", "lobster", "hudut", "ceviche"),
        "desayuno" to listOf("breakfast", "fry jacks", "tacos"),
        "postre" to listOf("dessert", "sweet", "coconut tart"),
        "dulce" to listOf("sweet", "dessert", "mango"),
        "barato" to listOf("budget"),
        "cheap" to listOf("budget"),
        "chicken stew" to listOf("stew chicken"),
        "stew chicken" to listOf("chicken stew"),
        "pollo" to listOf("chicken"),
        "arroz" to listOf("rice"),
        "cerdo" to listOf("pork"),
        "sin gluten" to listOf("gluten-free", "gluten free"),
        "plomero" to listOf("plumber"),
        "electricista" to listOf("electrician"),
        "pg" to listOf("punta gorda", "toledo"),
        "punta gorda" to listOf("toledo", "punta gorda town")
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
        val q = query.lowercase()
        return listOf("plumber", "plomero", "plumbing", "electrician", "electricista", "wiring", "leak", "repair")
            .any { it in q }
    }

    fun searchMeals(
        query: String,
        selectedTags: Set<MealTag>,
        fulfillmentMode: FulfillmentMode,
        radiusMiles: Int,
        closestMatchMode: Boolean,
        userLat: Double,
        userLng: Double,
        zoneCacheKey: String,
        meals: List<MealItem>,
        vendorsById: Map<String, Vendor>,
        availabilityMap: Map<String, Pair<AvailabilityStatus, Boolean>>,
        preferences: UserPreferencesEntity?
    ): List<MealSearchResult> {
        val cleanQuery = query.trim().lowercase()
        val cacheKey = "$zoneCacheKey|$cleanQuery|${selectedTags.sortedBy { it.name }.joinToString(",")}|$fulfillmentMode|$radiusMiles|$closestMatchMode|${preferences?.dislikesPork}|${preferences?.prefersSeafood}|${preferences?.veganOnly}|${preferences?.glutenFreeOnly}|${availabilityMap.hashCode()}|${meals.size}|${meals.hashCode()}"
        zoneCache[cacheKey]?.let { return it }

        val expandedTokens = expandQueryTokens(cleanQuery)
        val results = mutableListOf<MealSearchResult>()

        for (meal in meals) {
            val vendor = vendorsById[meal.vendorId] ?: continue
            val (effectiveAvail, isSpecial) = availabilityMap[meal.id]
                ?: (meal.defaultAvailability to meal.defaultDailySpecial)

            // Dynamic vendor availability sync: hide Sold Out meals from customer discovery
            if (effectiveAvail == AvailabilityStatus.SOLD_OUT) continue

            // Fulfillment mode filter
            if (fulfillmentMode == FulfillmentMode.DELIVERY && !vendor.supportsDelivery) continue
            if (fulfillmentMode == FulfillmentMode.PICKUP_NEARBY && !vendor.supportsPickup) continue

            // User dietary hard preferences
            if (preferences?.dislikesPork == true && meal.containsPork) continue
            if (preferences?.veganOnly == true && MealTag.VEGAN !in meal.tags) continue
            if (preferences?.glutenFreeOnly == true && MealTag.GLUTEN_FREE !in meal.tags) continue

            // Selected tag filter (must match all selected tags)
            if (selectedTags.isNotEmpty() && !selectedTags.all { it in meal.tags }) continue

            val dist = distanceMiles(userLat, userLng, vendor.latitude, vendor.longitude)
            // When in Closest Match mode or default radius filtering, widen radius when searching any District, Town, or City
            val crossDistrictMention = listOf(
                "belmopan", "san pedro", "ambergris", "dangriga", "stann creek", "placencia",
                "punta gorda", "toledo", "pg", "san ignacio", "santa elena", "cayo",
                "orange walk", "corozal", "belize city", "belize district"
            ).any { it in cleanQuery }
            if (!crossDistrictMention && dist > radiusMiles.toDouble()) {
                // Keep ultra-high text matches only if user didn't enable Closest Match
                if (closestMatchMode || cleanQuery.isBlank()) continue
            }

            val reasons = mutableListOf<String>()
            var score = 55

            if (cleanQuery.isNotBlank()) {
                val textScore = computeFuzzyTextScore(expandedTokens, cleanQuery, meal, vendor)
                if (textScore <= 0) continue
                score += textScore
                reasons.add("Matches \"$query\"")
            }

            if (selectedTags.isNotEmpty()) {
                score += selectedTags.size * 10
                reasons.add(selectedTags.take(2).joinToString(" • ") { it.label })
            }

            if (preferences?.prefersSeafood == true && meal.isSeafood) {
                score += 12
                reasons.add("Seafood preference")
            }
            if (preferences?.lovesSpicy == true && MealTag.SPICY in meal.tags) {
                score += 8
            }
            if (isSpecial) {
                score += 8
                reasons.add("Today's Special")
            }

            // Proximity boost (closer = higher score)
            val proximityBoost = ((10.0 - dist.coerceAtMost(10.0)) * 3.0).toInt()
            score += proximityBoost
            if (dist <= 2.5) {
                reasons.add("${"%.1f".format(dist)} mi away")
            }

            val eta = if (fulfillmentMode == FulfillmentMode.DELIVERY) {
                vendor.baseDeliveryMinutes + (dist * 3.2).toInt()
            } else {
                meal.prepMinutes
            }

            results.add(
                MealSearchResult(
                    meal = meal,
                    vendor = vendor,
                    effectiveAvailability = effectiveAvail,
                    isDailySpecial = isSpecial,
                    distanceMiles = dist,
                    estimatedMinutes = eta,
                    geohash = encodeGeohash(vendor.latitude, vendor.longitude),
                    matchScore = score.coerceIn(60, 99),
                    matchReasons = reasons.distinct().take(3)
                )
            )
        }

        val sorted = if (closestMatchMode) {
            results.sortedWith(
                compareBy<MealSearchResult> { it.distanceMiles }
                    .thenByDescending { it.matchScore }
            )
        } else {
            results.sortedWith(
                compareByDescending<MealSearchResult> { it.matchScore }
                    .thenBy { it.distanceMiles }
            )
        }

        if (zoneCache.size > 40) zoneCache.clear()
        zoneCache[cacheKey] = sorted
        return sorted
    }

    fun searchServices(
        query: String,
        userLat: Double,
        userLng: Double,
        providers: List<ServiceProvider>
    ): List<ServiceSearchResult> {
        val q = query.trim().lowercase()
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
            .filter { it.length > 1 && it !in stopWords }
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
        val searchableParts = listOf(
            meal.title.lowercase(),
            meal.description.lowercase(),
            vendor.name.lowercase(),
            vendor.zoneName.lowercase(),
            vendor.townOrCity.lowercase(),
            vendor.district.lowercase()
        ) + meal.localAliases.map { it.lowercase() } + meal.tags.map { it.label.lowercase() }

        val joined = searchableParts.joinToString(" ")
        if (fullQuery in joined) return 42

        var score = 0
        for (tok in tokens) {
            if (tok in joined) {
                score += 22
            } else {
                // Fuzzy Levenshtein match for typos like "garnache" or "hudoot" or "conk"
                val words = joined.split(Regex("\\W+")).filter { it.length >= 4 }
                val hasFuzzy = words.any { word ->
                    val threshold = if (tok.length >= 6) 2 else 1
                    levenshtein(tok, word) <= threshold
                }
                if (hasFuzzy) score += 14
            }
        }
        return score
    }
}
