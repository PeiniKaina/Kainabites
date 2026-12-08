package com.example

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.KainaRepository
import com.example.data.ai.GeminiAiRepository
import com.example.data.ai.configureAppCheck
import com.example.data.local.KainaDatabase
import com.example.ui.AppTab
import com.example.ui.KainaViewModel
import com.example.ui.components.OrderCheckoutSheet
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.MapDiscoveryScreen
import com.example.ui.screens.PlatformHubScreen
import com.example.ui.theme.KainaBitesTheme
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            KainaBitesTheme {
                KainaBitesApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }
}

@Composable
fun KainaBitesApp() {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val viewModel: KainaViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = KainaDatabase.getInstance(app)
                val repo = KainaRepository(db.kainaDao())
                KainaViewModel(repository = repo, aiRepository = GeminiAiRepository())
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    @SuppressLint("MissingPermission")
    fun fetchCoarseLocation() {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    viewModel.applyGpsLocation(location.latitude, location.longitude)
                } else {
                    viewModel.onGpsFixUnavailable()
                }
            }
            .addOnFailureListener {
                viewModel.onGpsFixUnavailable()
            }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchCoarseLocation()
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    val requestLocation: () -> Unit = {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            fetchCoarseLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    if (uiState.activeTab != AppTab.DISCOVER) {
        BackHandler {
            viewModel.selectTab(AppTab.DISCOVER)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 0.dp
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = uiState.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(
                        targetState = uiState.activeTab,
                        animationSpec = tween(durationMillis = 180),
                        label = "tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            AppTab.DISCOVER -> DiscoverScreen(
                                uiState = uiState,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSubmitSearch = viewModel::submitSearch,
                                onToggleTag = viewModel::toggleTag,
                                onToggleOpenNow = viewModel::toggleOpenNow,
                                onSetMaxPriceBzd = viewModel::setMaxPriceBzd,
                                onToggleSearchAllBelize = viewModel::toggleSearchAllBelize,
                                onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                                onToggleFavoriteMeal = viewModel::toggleFavoriteMeal,
                                onClearFilters = viewModel::clearFilters,
                                onToggleClosestMatch = viewModel::toggleClosestMatch,
                                onSetFulfillment = viewModel::setFulfillmentMode,
                                onSetRadius = viewModel::setRadiusMiles,
                                onSetDomain = viewModel::setDomain,
                                onRequestGps = requestLocation,
                                onSelectZone = viewModel::selectZone,
                                onNavigateTab = viewModel::selectTab,
                                onOpenSupplierHub = viewModel::openSupplierLanding,
                                onOpenMenuUpload = viewModel::openMenuUploadLanding,
                                onAskAiDirectly = { viewModel.askAiWhatToEat() },
                                onOrderMeal = viewModel::openOrderSheet,
                                onRequestSupplierQuote = viewModel::requestSupplierQuote,
                                onBookService = { service ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Quote request prepared for ${service.provider.name} (~${service.provider.responseMinutes} min)"
                                        )
                                    }
                                }
                            )
                            AppTab.MAP -> MapDiscoveryScreen(
                                uiState = uiState,
                                onToggleClosestMatch = viewModel::toggleClosestMatch,
                                onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                                onSetRadius = viewModel::setRadiusMiles,
                                onSetFulfillment = viewModel::setFulfillmentMode,
                                onSelectVendor = viewModel::selectMapVendor,
                                onRequestGps = requestLocation,
                                onOrderMeal = viewModel::openOrderSheet
                            )
                            AppTab.ASK_AI -> AiAssistantScreen(
                                uiState = uiState,
                                onAskAi = viewModel::askAiWhatToEat,
                                onUpdateDietary = viewModel::updateDietaryPreferences,
                                onOrderMeal = viewModel::openOrderSheet
                            )
                            AppTab.PLATFORM -> PlatformHubScreen(
                                uiState = uiState,
                                onSelectSection = viewModel::selectPlatformSection,
                                onUpdateAvailability = viewModel::updateMealAvailability,
                                onSelectVendorDate = viewModel::setVendorDate,
                                onPublishDailyMenuText = { vendorId, text ->
                                    viewModel.publishDailyMenuText(vendorId, text)
                                },
                                onImportDailyMenuUrl = viewModel::importDailyMenuFromWebUrl,
                                onSubmitFreeSupplierProduct = viewModel::submitFreeSupplierProduct,
                                onUpgradeSupplierPlan = viewModel::upgradeSupplierPlan,
                                onRequestSupplierQuote = viewModel::requestSupplierQuote,
                                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                onResolveListingReport = viewModel::resolveListingReport,
                                onSelectWhatsAppLang = viewModel::setWhatsAppLanguage
                            )
                        }
                    }
                }
            }
        }
    }

    uiState.activeMealForOrder?.let { mealResult ->
        OrderCheckoutSheet(
            mealResult = mealResult,
            fulfillmentMode = uiState.fulfillmentMode,
            isFavorite = mealResult.meal.id in uiState.favoriteMealIds,
            onToggleFavorite = { viewModel.toggleFavoriteMeal(mealResult.meal.id) },
            onReportIssue = { issueType, note ->
                viewModel.reportListingIssue(mealResult, issueType, note)
            },
            onConfirmOrder = { method, qty -> viewModel.submitOrder(mealResult, method, qty) },
            onDismiss = { viewModel.openOrderSheet(null) }
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.DISCOVER -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
    AppTab.MAP -> if (selected) Icons.Filled.Map else Icons.Outlined.Map
    AppTab.ASK_AI -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    AppTab.PLATFORM -> if (selected) Icons.Filled.Storefront else Icons.Outlined.Storefront
}
