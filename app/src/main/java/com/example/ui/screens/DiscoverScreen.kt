package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DiscoveryDomain
import com.example.data.model.FulfillmentMode
import com.example.data.model.MealSearchResult
import com.example.data.model.MealTag
import com.example.domain.ServiceSearchResult
import com.example.ui.AppTab
import com.example.ui.KainaUiState
import com.example.ui.components.BrandedMealRecommendations
import com.example.ui.components.LocationSelectorSheet
import com.example.ui.components.MealResultCard
import com.example.ui.components.ServiceProviderCard
import com.example.ui.components.SponsoredProductTag
import com.example.ui.components.TagFilterModalSheet
import com.example.ui.components.VoiceSearchModalSheet
import com.example.ui.theme.GarifunaFlagBlack
import com.example.ui.theme.GarifunaFlagWhite
import com.example.ui.theme.GarifunaFlagYellow
import com.example.ui.theme.WhatsAppGreen

@Composable
fun DiscoverScreen(
    uiState: KainaUiState,
    onQueryChange: (String) -> Unit,
    onToggleTag: (MealTag) -> Unit,
    onClearFilters: () -> Unit,
    onToggleClosestMatch: () -> Unit,
    onSetFulfillment: (FulfillmentMode) -> Unit,
    onSetRadius: (Int) -> Unit,
    onSetDomain: (DiscoveryDomain) -> Unit,
    onRequestGps: () -> Unit,
    onSelectZone: (String, String) -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onOpenSupplierHub: () -> Unit,
    onOpenMenuUpload: () -> Unit,
    onAskAiDirectly: () -> Unit,
    onOrderMeal: (MealSearchResult) -> Unit,
    onBookService: (ServiceSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFiltersSheet by remember { mutableStateOf(false) }
    var showLocationSheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }

    val quickCravingTags = remember {
        listOf(
            MealTag.SPICY,
            MealTag.VEGAN,
            MealTag.BUDGET,
            MealTag.BELIZEAN_LOCAL,
            MealTag.CRISPY,
            MealTag.SEAFOOD,
            MealTag.GARIFUNA,
            MealTag.HEALTHY,
            MealTag.BREAKFAST
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Hero Header with Belizean Culinary Spread & Location/Fulfillment Controls
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(248.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_belize_feast_1796681655421),
                    contentDescription = "Belizean culinary discovery spread",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xD9141416),
                                    Color(0x9E201A08),
                                    Color(0xED141416)
                                )
                            )
                        )
                )
                // Ceremonial Garifuna Flag Accent Ribbon (Yellow • White • Black)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .align(Alignment.TopCenter)
                ) {
                    Box(modifier = Modifier.weight(1f).fillMaxSize().background(GarifunaFlagYellow))
                    Box(modifier = Modifier.weight(1f).fillMaxSize().background(GarifunaFlagWhite))
                    Box(modifier = Modifier.weight(1f).fillMaxSize().background(GarifunaFlagBlack))
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "KAINABITES • BELIZE",
                                style = MaterialTheme.typography.labelLarge,
                                color = GarifunaFlagYellow
                            )
                            Text(
                                text = "Smart Culinary Discovery",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                        }
                        Surface(
                            color = Color(0x33FFFFFF),
                            border = BorderStroke(1.dp, GarifunaFlagYellow.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .testTag("location_chip")
                                .clickable { showLocationSheet = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = "Current Belize district or GPS",
                                    tint = GarifunaFlagYellow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (uiState.isGpsActive) "Live GPS" else uiState.currentZone.townOrCity,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = stringResource(R.string.hero_tagline),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                                FulfillmentMode.entries.forEachIndexed { idx, mode ->
                                    SegmentedButton(
                                        selected = uiState.fulfillmentMode == mode,
                                        onClick = { onSetFulfillment(mode) },
                                        shape = SegmentedButtonDefaults.itemShape(idx, FulfillmentMode.entries.size),
                                        colors = SegmentedButtonDefaults.colors(
                                            activeContainerColor = GarifunaFlagYellow,
                                            activeContentColor = GarifunaFlagBlack,
                                            inactiveContainerColor = Color(0xBB18181C),
                                            inactiveContentColor = Color.White
                                        ),
                                        icon = {
                                            Icon(
                                                imageVector = if (mode == FulfillmentMode.DELIVERY) Icons.Filled.DeliveryDining else Icons.Filled.Storefront,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    ) {
                                        Text(
                                            text = if (mode == FulfillmentMode.DELIVERY) "Delivery" else "Pickup",
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            Button(
                                onClick = { onNavigateTab(AppTab.PLATFORM) },
                                modifier = Modifier.testTag("explore_platform_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = GarifunaFlagBlack
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(stringResource(R.string.explore_platform), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // 2. Smart Search Bar + Voice + Closest Match
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            stringResource(R.string.search_hint),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search meals")
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (uiState.searchQuery.isNotBlank()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                }
                            }
                            IconButton(
                                onClick = { showVoiceSheet = true },
                                modifier = Modifier.testTag("voice_search_button")
                            ) {
                                Icon(
                                    Icons.Filled.Mic,
                                    contentDescription = "Voice search",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("smart_search_input")
                )

                AnimatedVisibility(visible = uiState.autocompleteSuggestions.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            uiState.autocompleteSuggestions.forEach { suggestion ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onQueryChange(suggestion) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(suggestion, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = uiState.closestMatchMode,
                        onClick = onToggleClosestMatch,
                        modifier = Modifier.testTag("closest_match_button"),
                        label = { Text("${stringResource(R.string.closest_match)} (${uiState.radiusMiles} mi)") },
                        leadingIcon = {
                            Icon(Icons.Filled.NearMe, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    OutlinedButton(
                        onClick = { showFiltersSheet = true },
                        modifier = Modifier.testTag("all_filters_button"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (uiState.selectedTags.isEmpty()) "Tags" else "Tags (${uiState.selectedTags.size})",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    OutlinedButton(
                        onClick = { onNavigateTab(AppTab.MAP) },
                        modifier = Modifier.testTag("open_map_button"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Map", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // 3. Craving Tag Chips Strip
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Craving & Dietary Tags", style = MaterialTheme.typography.titleMedium)
                    if (uiState.selectedTags.isNotEmpty() || uiState.searchQuery.isNotBlank() || uiState.closestMatchMode) {
                        TextButton(onClick = onClearFilters) {
                            Text("Clear All")
                        }
                    }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickCravingTags, key = { it.name }) { tag ->
                        val active = tag in uiState.selectedTags
                        FilterChip(
                            selected = active,
                            onClick = { onToggleTag(tag) },
                            modifier = Modifier.testTag("tag_chip_${tag.name.lowercase()}"),
                            label = { Text(tag.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }

        // 4. "I Don't Know What to Eat" AI Feature Callout Card
        item {
            Spacer(Modifier.height(14.dp))
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("tell_me_what_to_eat_card")
                    .clickable {
                        onAskAiDirectly()
                        onNavigateTab(AppTab.ASK_AI)
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "AI Assistant",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Hungry & don't know what to eat?",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Uses time of day, order history & live vendor stock",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onAskAiDirectly()
                            onNavigateTab(AppTab.ASK_AI)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.tell_me_cta), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // 5. Swipeable Meal Inspiration Cards (only shown when no restrictive query)
        if (uiState.searchQuery.isBlank() && uiState.selectedTags.isEmpty()) {
            item {
                val featured = remember(uiState.mealResults) { uiState.mealResults.take(5) }
                if (featured.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    Column {
                        Text(
                            text = "Swipe Meal Inspiration",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Text(
                            text = "Real-time dishes in ${uiState.currentZone.name} • Geohash ${uiState.userGeohash}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        val pagerState = rememberPagerState(pageCount = { featured.size })
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            pageSpacing = 12.dp
                        ) { page ->
                            val item = featured[page]
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(188.dp)
                                    .clickable { onOrderMeal(item) },
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Image(
                                        painter = painterResource(id = item.meal.imageRes),
                                        contentDescription = item.meal.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color(0x22000000), Color(0xE0141416))
                                                )
                                            )
                                    )
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(16.dp)
                                    ) {
                                        item.meal.graceKennedyProductTag?.let { tag ->
                                            SponsoredProductTag(label = tag)
                                            Spacer(Modifier.height(6.dp))
                                        }
                                        Text(
                                            text = item.meal.title,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.vendor.name} • ${"%.1f".format(item.distanceMiles)} mi • BZ$${"%.2f".format(item.meal.priceBzd)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFFDE68A)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Grace Kennedy Branded Showcase & Investor Platform Feature Cards
        if (uiState.searchQuery.isBlank() && uiState.selectedTags.isEmpty()) {
            item {
                Spacer(Modifier.height(20.dp))
                BrandedMealRecommendations(
                    meals = uiState.allMealsWithVendor,
                    onOrderClick = onOrderMeal
                )
            }

            item {
                Spacer(Modifier.height(20.dp))
                InvestorPlatformShowcaseStrip(
                    onOpenAi = { onNavigateTab(AppTab.ASK_AI) },
                    onOpenMap = { onNavigateTab(AppTab.MAP) },
                    onOpenVoice = { showVoiceSheet = true },
                    onOpenSuppliers = onOpenSupplierHub,
                    onOpenMenuUpload = onOpenMenuUpload,
                    onOpenPlatform = { onNavigateTab(AppTab.PLATFORM) }
                )
            }

            item {
                Spacer(Modifier.height(14.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, GarifunaFlagYellow.copy(alpha = 0.7f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "For Belize Suppliers & Kitchens",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Farmers & spice suppliers list products free (optional district boost BZ$25/wk). Restaurants upload daily menus in seconds by text or web link.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenSupplierHub,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("landing_supplier_free_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Suppliers: List Free", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onOpenMenuUpload,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("landing_menu_upload_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Upload Menu (Text)", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 7. Extensible Domain Switcher (Meals & Drinks vs Local Services)
        item {
            Spacer(Modifier.height(20.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.domain == DiscoveryDomain.FOOD) {
                            "Ranked Nearby Meals (${uiState.mealResults.size})"
                        } else {
                            "Local Service Providers (${uiState.serviceResults.size})"
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Spacer(Modifier.height(8.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    DiscoveryDomain.entries.forEachIndexed { idx, domain ->
                        SegmentedButton(
                            selected = uiState.domain == domain,
                            onClick = { onSetDomain(domain) },
                            shape = SegmentedButtonDefaults.itemShape(idx, DiscoveryDomain.entries.size),
                            icon = {
                                Icon(
                                    imageVector = if (domain == DiscoveryDomain.FOOD) Icons.Filled.Restaurant else Icons.Filled.Build,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        ) {
                            Text(domain.label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // 8. Results List (Food or Extensible Services)
        if (uiState.domain == DiscoveryDomain.FOOD) {
            if (uiState.mealResults.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Restaurant,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text("No meals match those exact filters nearby", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Try expanding your radius (${uiState.radiusMiles} mi) or clearing dietary tags.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = onClearFilters) {
                                Text("Show All Belizean Meals")
                            }
                        }
                    }
                }
            } else {
                items(uiState.mealResults, key = { it.meal.id }) { item ->
                    MealResultCard(
                        result = item,
                        fulfillmentMode = uiState.fulfillmentMode,
                        onOrderClick = onOrderMeal,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        } else {
            items(uiState.serviceResults, key = { it.provider.id }) { service ->
                ServiceProviderCard(
                    result = service,
                    onBookClick = onBookService,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }

    if (showFiltersSheet) {
        TagFilterModalSheet(
            selectedTags = uiState.selectedTags,
            radiusMiles = uiState.radiusMiles,
            onToggleTag = onToggleTag,
            onRadiusChange = onSetRadius,
            onClearAll = onClearFilters,
            onDismiss = { showFiltersSheet = false }
        )
    }

    if (showLocationSheet) {
        LocationSelectorSheet(
            currentZone = uiState.currentZone,
            customAddress = uiState.customAddress,
            isGpsActive = uiState.isGpsActive,
            onRequestGps = onRequestGps,
            onSelectZone = onSelectZone,
            onDismiss = { showLocationSheet = false }
        )
    }

    if (showVoiceSheet) {
        VoiceSearchModalSheet(
            onVoiceQuerySelected = onQueryChange,
            onDismiss = { showVoiceSheet = false }
        )
    }
}

@Composable
private fun InvestorPlatformShowcaseStrip(
    onOpenAi: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenSuppliers: () -> Unit,
    onOpenMenuUpload: () -> Unit,
    onOpenPlatform: () -> Unit
) {
    data class FeatureShowcase(
        val title: String,
        val subtitle: String,
        val icon: ImageVector,
        val accent: Color,
        val onClick: () -> Unit
    )

    val cards = listOf(
        FeatureShowcase("Suppliers (Free)", "Food, Spices & Boost Ads", Icons.Filled.Storefront, Color(0xFFD99000), onOpenSuppliers),
        FeatureShowcase("Text Menu Sync", "SMS / Web Menu Upload", Icons.Filled.AutoAwesome, Color(0xFF18181C), onOpenMenuUpload),
        FeatureShowcase("Smart Proximity", "Districts, Towns & GPS", Icons.Filled.Map, Color(0xFF18181C), onOpenMap),
        FeatureShowcase("AI Craving Guide", "Time + History + Stock", Icons.Filled.AutoAwesome, Color(0xFFD99000), onOpenAi),
        FeatureShowcase("Voice Ordering", "EN / Kriol / ES intents", Icons.Filled.Mic, Color(0xFFB45309), onOpenVoice),
        FeatureShowcase("WhatsApp Belize", "Bilingual Bot Orders", Icons.AutoMirrored.Filled.Chat, WhatsAppGreen, onOpenPlatform),
        FeatureShowcase("Belize Banking", "Belize Bank & DigiWallet", Icons.Filled.AccountBalance, Color(0xFF1D4ED8), onOpenPlatform)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "KainaBites Platform Capabilities",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(cards) { card ->
                Card(
                    modifier = Modifier
                        .width(164.dp)
                        .clickable(onClick = card.onClick),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Surface(
                            color = card.accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = card.icon,
                                    contentDescription = card.title,
                                    tint = card.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(card.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = card.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}
