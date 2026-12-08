package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KainaRepository
import com.example.data.SeedCatalog
import com.example.data.ai.AiDiscoveryContext
import com.example.data.ai.AiRecommendationResult
import com.example.data.ai.AiRepository
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.SupplierProductEntity
import com.example.data.local.UserPreferencesEntity
import com.example.data.model.AvailabilityStatus
import com.example.data.model.BelizeBankMethod
import com.example.data.model.BelizeZone
import com.example.data.model.DiscoveryDomain
import com.example.data.model.FulfillmentMode
import com.example.data.model.MealItem
import com.example.data.model.MealSearchResult
import com.example.data.model.MealTag
import com.example.data.model.SupplierCategory
import com.example.data.model.SupplierPlanTier
import com.example.data.model.Vendor
import com.example.domain.DailyMenuParser
import com.example.domain.ServiceSearchResult
import com.example.domain.SmartDiscoveryEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    DISCOVER("Discover"),
    MAP("Map"),
    ASK_AI("Ask AI"),
    PLATFORM("Hub")
}

enum class PlatformSection(val label: String) {
    VENDOR_CMS("Menus"),
    SUPPLIER_HUB("Suppliers"),
    WHATSAPP_BANK("Pay & Bot"),
    SCHEMA_HISTORY("More")
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Success(val result: AiRecommendationResult) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class SearchParams(
    val query: String = "",
    val selectedTags: Set<MealTag> = emptySet(),
    val closestMatchMode: Boolean = false,
    val domain: DiscoveryDomain = DiscoveryDomain.FOOD,
    val gpsLat: Double? = null,
    val gpsLng: Double? = null,
    val gpsActive: Boolean = false,
    val activeTab: AppTab = AppTab.DISCOVER,
    val platformSection: PlatformSection = PlatformSection.VENDOR_CMS,
    val vendorDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
    val selectedMapVendorId: String? = null,
    val whatsAppLanguage: String = "English",
    val isImportingMenuUrl: Boolean = false,
    val locationPermissionDenied: Boolean = false
)

data class KainaUiState(
    val searchQuery: String = "",
    val selectedTags: Set<MealTag> = emptySet(),
    val fulfillmentMode: FulfillmentMode = FulfillmentMode.DELIVERY,
    val radiusMiles: Int = 6,
    val closestMatchMode: Boolean = false,
    val domain: DiscoveryDomain = DiscoveryDomain.FOOD,
    val activeTab: AppTab = AppTab.DISCOVER,
    val platformSection: PlatformSection = PlatformSection.VENDOR_CMS,
    val currentZone: BelizeZone = SeedCatalog.zones.first(),
    val customAddress: String = "",
    val isGpsActive: Boolean = false,
    val locationPermissionDenied: Boolean = false,
    val userLat: Double = SeedCatalog.zones.first().latitude,
    val userLng: Double = SeedCatalog.zones.first().longitude,
    val userGeohash: String = SmartDiscoveryEngine.encodeGeohash(
        SeedCatalog.zones.first().latitude,
        SeedCatalog.zones.first().longitude
    ),
    val mealResults: List<MealSearchResult> = emptyList(),
    val allMealsWithVendor: List<MealSearchResult> = emptyList(),
    val serviceResults: List<ServiceSearchResult> = emptyList(),
    val autocompleteSuggestions: List<String> = emptyList(),
    val preferences: UserPreferencesEntity = KainaRepository.defaultPreferences(),
    val orderHistory: List<OrderHistoryEntity> = emptyList(),
    val supplierProducts: List<SupplierProductEntity> = emptyList(),
    val customDailyMealsCount: Int = 0,
    val isImportingMenuUrl: Boolean = false,
    val availabilityMap: Map<String, Pair<AvailabilityStatus, Boolean>> = emptyMap(),
    val aiState: AiUiState = AiUiState.Idle,
    val selectedMapVendorId: String? = null,
    val vendorDate: String = "",
    val whatsAppLanguage: String = "English",
    val activeMealForOrder: MealSearchResult? = null,
    val toastMessage: String? = null
)

class KainaViewModel(
    private val repository: KainaRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val vendorsById: Map<String, Vendor> = SeedCatalog.vendors.associateBy { it.id }

    private val paramsFlow = MutableStateFlow(SearchParams())
    private val aiStateFlow = MutableStateFlow<AiUiState>(AiUiState.Idle)
    private val activeOrderMealFlow = MutableStateFlow<MealSearchResult?>(null)
    private val toastFlow = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val uiState: StateFlow<KainaUiState> = combine(
        paramsFlow,
        repository.observePreferences(),
        repository.observeAvailabilityMap(),
        combine(
            repository.observeOrderHistory(),
            repository.observeSupplierProducts(),
            repository.observeCustomDailyMeals()
        ) { orders, suppliers, customMeals ->
            Triple(orders, suppliers, customMeals)
        },
        combine(aiStateFlow, activeOrderMealFlow, toastFlow) { ai, orderMeal, toast ->
            Triple(ai, orderMeal, toast)
        }
    ) { params, prefs, availability, dataExtras, uiExtras ->
        val orders = dataExtras.first
        val suppliers = dataExtras.second
        val customMealEntities = dataExtras.third

        val combinedMeals = (customMealEntities.map { DailyMenuParser.toMealItem(it) } + SeedCatalog.meals)
            .distinctBy { it.id }

        val zone = SeedCatalog.zones.find { it.id == prefs.selectedZoneId } ?: SeedCatalog.zones.first()
        val lat = if (params.gpsActive && params.gpsLat != null) params.gpsLat else zone.latitude
        val lng = if (params.gpsActive && params.gpsLng != null) params.gpsLng else zone.longitude
        val fulfillment = enumValues<FulfillmentMode>()
            .firstOrNull { it.name == prefs.fulfillmentMode }
            ?: FulfillmentMode.DELIVERY

        val effectiveDomain = if (SmartDiscoveryEngine.isServiceIntent(params.query)) {
            DiscoveryDomain.SERVICES
        } else {
            params.domain
        }

        val mealResults = SmartDiscoveryEngine.searchMeals(
            query = params.query,
            selectedTags = params.selectedTags,
            fulfillmentMode = fulfillment,
            radiusMiles = prefs.radiusMiles,
            closestMatchMode = params.closestMatchMode,
            userLat = lat,
            userLng = lng,
            zoneCacheKey = "${zone.id}_${params.gpsActive}",
            meals = combinedMeals,
            vendorsById = vendorsById,
            availabilityMap = availability,
            preferences = prefs
        )

        val allWithVendor = combinedMeals.mapNotNull { meal ->
            val vendor = vendorsById[meal.vendorId] ?: return@mapNotNull null
            val (avail, special) = availability[meal.id] ?: (meal.defaultAvailability to meal.defaultDailySpecial)
            val dist = SmartDiscoveryEngine.distanceMiles(lat, lng, vendor.latitude, vendor.longitude)
            MealSearchResult(
                meal = meal,
                vendor = vendor,
                effectiveAvailability = avail,
                isDailySpecial = special,
                distanceMiles = dist,
                estimatedMinutes = vendor.baseDeliveryMinutes + (dist * 3).toInt(),
                geohash = SmartDiscoveryEngine.encodeGeohash(vendor.latitude, vendor.longitude),
                matchScore = meal.popularityScore,
                matchReasons = emptyList()
            )
        }

        val serviceResults = SmartDiscoveryEngine.searchServices(
            query = params.query,
            userLat = lat,
            userLng = lng,
            providers = SeedCatalog.serviceProviders
        )

        val suggestions = buildAutocomplete(params.query, combinedMeals)

        KainaUiState(
            searchQuery = params.query,
            selectedTags = params.selectedTags,
            fulfillmentMode = fulfillment,
            radiusMiles = prefs.radiusMiles,
            closestMatchMode = params.closestMatchMode,
            domain = effectiveDomain,
            activeTab = params.activeTab,
            platformSection = params.platformSection,
            currentZone = zone,
            customAddress = prefs.customAddress,
            isGpsActive = params.gpsActive,
            locationPermissionDenied = params.locationPermissionDenied,
            userLat = lat,
            userLng = lng,
            userGeohash = SmartDiscoveryEngine.encodeGeohash(lat, lng),
            mealResults = mealResults,
            allMealsWithVendor = allWithVendor,
            serviceResults = serviceResults,
            autocompleteSuggestions = suggestions,
            preferences = prefs,
            orderHistory = orders,
            supplierProducts = suppliers,
            customDailyMealsCount = customMealEntities.size,
            isImportingMenuUrl = params.isImportingMenuUrl,
            availabilityMap = availability,
            aiState = uiExtras.first,
            selectedMapVendorId = params.selectedMapVendorId,
            vendorDate = params.vendorDate,
            whatsAppLanguage = params.whatsAppLanguage,
            activeMealForOrder = uiExtras.second,
            toastMessage = uiExtras.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = KainaUiState()
    )

    private fun buildAutocomplete(query: String, meals: List<MealItem>): List<String> {
        val q = query.trim().lowercase()
        if (q.length < 2) return emptyList()
        val candidates = (meals.map { it.title } + meals.flatMap { it.localAliases } +
            listOf(
                "Punta Gorda Town", "Toledo District", "Dangriga Town", "Belmopan City",
                "San Ignacio Town", "Orange Walk Town", "Corozal Town", "San Pedro Town",
                "Conch Fritters", "Rice and Beans", "Vegan Stew", "Fry Jacks near me",
                "Gluten-Free Desserts", "Plumber near me", "Electrician"
            ))
            .distinct()
        return candidates.filter { it.lowercase().contains(q) && it.lowercase() != q }.take(5)
    }

    fun selectTab(tab: AppTab) {
        paramsFlow.update { it.copy(activeTab = tab) }
    }

    fun selectPlatformSection(section: PlatformSection) {
        paramsFlow.update { it.copy(platformSection = section) }
    }

    fun openSupplierLanding() {
        paramsFlow.update {
            it.copy(activeTab = AppTab.PLATFORM, platformSection = PlatformSection.SUPPLIER_HUB)
        }
    }

    fun openMenuUploadLanding() {
        paramsFlow.update {
            it.copy(activeTab = AppTab.PLATFORM, platformSection = PlatformSection.VENDOR_CMS)
        }
    }

    fun updateSearchQuery(query: String) {
        paramsFlow.update { it.copy(query = query) }
    }

    fun toggleTag(tag: MealTag) {
        paramsFlow.update { current ->
            val updated = if (tag in current.selectedTags) {
                current.selectedTags - tag
            } else {
                current.selectedTags + tag
            }
            current.copy(selectedTags = updated, domain = DiscoveryDomain.FOOD)
        }
    }

    fun clearFilters() {
        paramsFlow.update {
            it.copy(
                query = "",
                selectedTags = emptySet(),
                closestMatchMode = false,
                domain = DiscoveryDomain.FOOD
            )
        }
    }

    fun toggleClosestMatch() {
        paramsFlow.update { it.copy(closestMatchMode = !it.closestMatchMode, domain = DiscoveryDomain.FOOD) }
    }

    fun setDomain(domain: DiscoveryDomain) {
        paramsFlow.update { it.copy(domain = domain) }
    }

    fun setFulfillmentMode(mode: FulfillmentMode) {
        viewModelScope.launch {
            val prefs = uiState.value.preferences
            repository.savePreferences(prefs.copy(fulfillmentMode = mode.name))
        }
    }

    fun setRadiusMiles(miles: Int) {
        viewModelScope.launch {
            val prefs = uiState.value.preferences
            repository.savePreferences(prefs.copy(radiusMiles = miles.coerceIn(1, 10)))
        }
    }

    fun selectZone(zoneId: String, customAddress: String = "") {
        paramsFlow.update { it.copy(gpsActive = false, locationPermissionDenied = false) }
        viewModelScope.launch {
            val prefs = uiState.value.preferences
            repository.savePreferences(
                prefs.copy(selectedZoneId = zoneId, customAddress = customAddress)
            )
        }
    }

    fun applyGpsLocation(lat: Double, lng: Double) {
        paramsFlow.update {
            it.copy(gpsLat = lat, gpsLng = lng, gpsActive = true, locationPermissionDenied = false)
        }
        toastFlow.value = "Using approximate device location"
    }

    fun onGpsFixUnavailable() {
        val zoneName = uiState.value.currentZone.townOrCity
        paramsFlow.update { it.copy(gpsActive = false) }
        toastFlow.value = "GPS signal unavailable — showing dishes around $zoneName"
    }

    fun onLocationPermissionDenied() {
        val zoneName = uiState.value.currentZone.townOrCity
        paramsFlow.update { it.copy(gpsActive = false, locationPermissionDenied = true) }
        toastFlow.value = "Location off — pick any Belize town manually (using $zoneName)"
    }

    fun updateDietaryPreferences(
        prefersSeafood: Boolean,
        dislikesPork: Boolean,
        veganOnly: Boolean,
        glutenFreeOnly: Boolean,
        lovesSpicy: Boolean
    ) {
        viewModelScope.launch {
            val prefs = uiState.value.preferences
            repository.savePreferences(
                prefs.copy(
                    prefersSeafood = prefersSeafood,
                    dislikesPork = dislikesPork,
                    veganOnly = veganOnly,
                    glutenFreeOnly = glutenFreeOnly,
                    lovesSpicy = lovesSpicy
                )
            )
        }
    }

    fun updateMealAvailability(mealId: String, status: AvailabilityStatus, isSpecial: Boolean) {
        viewModelScope.launch {
            repository.setMealAvailability(
                mealId = mealId,
                status = status,
                isDailySpecial = isSpecial,
                activeDate = paramsFlow.value.vendorDate
            )
            toastFlow.value = "Menu availability synced: ${status.label}"
        }
    }

    fun publishDailyMenuText(vendorId: String, rawText: String, sourceLabel: String = "Text / WhatsApp Paste") {
        viewModelScope.launch {
            val parsed = DailyMenuParser.parseTextMenu(
                rawText = rawText,
                vendorId = vendorId,
                sourceChannel = sourceLabel
            )
            if (parsed.isEmpty()) {
                toastFlow.value = "Enter at least one dish line, e.g. 'Hudut Snapper - BZ$22'"
                return@launch
            }
            repository.publishCustomDailyMeals(parsed)
            toastFlow.value = "Published ${parsed.size} live dish(es) to Belize Discovery!"
        }
    }

    fun importDailyMenuFromWebUrl(vendorId: String, rawUrl: String) {
        viewModelScope.launch {
            paramsFlow.update { it.copy(isImportingMenuUrl = true) }
            try {
                val fetched = DailyMenuParser.fetchMenuTextFromUrl(rawUrl)
                fetched.fold(
                    onSuccess = { extractedText ->
                        val parsed = DailyMenuParser.parseTextMenu(
                            rawText = extractedText,
                            vendorId = vendorId,
                            sourceChannel = "Web Menu Link"
                        )
                        if (parsed.isEmpty()) {
                            toastFlow.value = "No dishes found at link — try pasting the text directly."
                        } else {
                            repository.publishCustomDailyMeals(parsed)
                            toastFlow.value = "Imported ${parsed.size} live dishes from web URL!"
                        }
                    },
                    onFailure = { err ->
                        toastFlow.value = err.message ?: "Unable to fetch URL — paste menu text directly."
                    }
                )
            } finally {
                paramsFlow.update { it.copy(isImportingMenuUrl = false) }
            }
        }
    }

    fun submitFreeSupplierProduct(
        supplierName: String,
        productName: String,
        category: SupplierCategory,
        district: String,
        unitLabel: String,
        priceBzd: Double,
        contactNote: String
    ) {
        if (supplierName.isBlank() || productName.isBlank()) {
            toastFlow.value = "Enter your supplier business name and product name."
            return
        }
        viewModelScope.launch {
            repository.addSupplierProduct(
                supplierName = supplierName,
                productName = productName,
                category = category,
                district = district,
                unitLabel = unitLabel,
                priceBzd = priceBzd,
                contactNote = contactNote,
                planTier = SupplierPlanTier.FREE_STARTER
            )
            toastFlow.value = "Listed free! Tip: Boost for BZ$25/wk to pin top in $district."
        }
    }

    fun upgradeSupplierPlan(productId: Long, tier: SupplierPlanTier) {
        viewModelScope.launch {
            repository.upgradeSupplierPlan(productId, tier)
            toastFlow.value = "Updated to ${tier.label} (${tier.priceLabel})"
        }
    }

    fun setVendorDate(dateString: String) {
        paramsFlow.update { it.copy(vendorDate = dateString) }
    }

    fun selectMapVendor(vendorId: String?) {
        paramsFlow.update { it.copy(selectedMapVendorId = vendorId) }
    }

    fun setWhatsAppLanguage(language: String) {
        paramsFlow.update { it.copy(whatsAppLanguage = language) }
    }

    fun askAiWhatToEat(prompt: String = "I'm hungry but I don't know what to eat") {
        viewModelScope.launch {
            aiStateFlow.value = AiUiState.Loading
            try {
                val snapshot = uiState.value
                val baseCatalog = if (snapshot.allMealsWithVendor.isNotEmpty()) {
                    snapshot.allMealsWithVendor
                } else {
                    SeedCatalog.meals.mapNotNull { meal ->
                        val vendor = vendorsById[meal.vendorId] ?: return@mapNotNull null
                        val (avail, special) = snapshot.availabilityMap[meal.id]
                            ?: (meal.defaultAvailability to meal.defaultDailySpecial)
                        val dist = SmartDiscoveryEngine.distanceMiles(snapshot.userLat, snapshot.userLng, vendor.latitude, vendor.longitude)
                        MealSearchResult(
                            meal = meal,
                            vendor = vendor,
                            effectiveAvailability = avail,
                            isDailySpecial = special,
                            distanceMiles = dist,
                            estimatedMinutes = vendor.baseDeliveryMinutes + (dist * 3).toInt(),
                            geohash = SmartDiscoveryEngine.encodeGeohash(vendor.latitude, vendor.longitude),
                            matchScore = meal.popularityScore,
                            matchReasons = emptyList()
                        )
                    }
                }
                val available = baseCatalog.filter {
                    it.effectiveAvailability != AvailabilityStatus.SOLD_OUT &&
                        !(snapshot.preferences.dislikesPork && it.meal.containsPork)
                }
                val result = aiRepository.getTellMeWhatToEat(
                    AiDiscoveryContext(
                        userPrompt = prompt,
                        zoneName = snapshot.currentZone.name,
                        preferences = snapshot.preferences,
                        recentOrders = snapshot.orderHistory,
                        availableMeals = available
                    )
                )
                aiStateFlow.value = AiUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e("KainaViewModel", "Gemini recommendation timed out: ${e.message}", e)
                aiStateFlow.value = AiUiState.Error("Gemini request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val detail = "${e::class.java.simpleName}: ${e.localizedMessage ?: e.message ?: "Unknown error"}"
                Log.e("KainaViewModel", "Gemini recommendation failed - $detail", e)
                aiStateFlow.value = AiUiState.Error(e.localizedMessage ?: e.message ?: "Unable to generate suggestions.")
            }
        }
    }

    fun openOrderSheet(mealResult: MealSearchResult?) {
        activeOrderMealFlow.value = mealResult
    }

    fun submitOrder(mealResult: MealSearchResult, paymentMethod: BelizeBankMethod) {
        viewModelScope.launch {
            val mode = uiState.value.fulfillmentMode
            repository.placeOrder(
                mealId = mealResult.meal.id,
                mealTitle = mealResult.meal.title,
                vendorName = mealResult.vendor.name,
                priceBzd = mealResult.meal.priceBzd,
                fulfillmentMode = mode,
                paymentMethod = paymentMethod
            )
            activeOrderMealFlow.value = null
            toastFlow.value = "Order confirmed via ${paymentMethod.displayName} • BZ$${"%.2f".format(mealResult.meal.priceBzd)}"
        }
    }

    fun consumeToast() {
        toastFlow.value = null
    }
}
