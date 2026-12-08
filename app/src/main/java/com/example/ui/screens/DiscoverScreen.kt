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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SupplierProductEntity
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
import com.example.ui.components.SupplierSearchResultCard
import com.example.ui.components.TagFilterModalSheet
import com.example.ui.components.VoiceSearchModalSheet
import com.example.ui.theme.GarifunaFlagBlack
import com.example.ui.theme.GarifunaFlagWhite
import com.example.ui.theme.GarifunaFlagYellow
import com.example.ui.theme.TabularPriceStyle

@Composable
fun DiscoverScreen(
    uiState: KainaUiState,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onToggleTag: (MealTag) -> Unit,
    onToggleOpenNow: () -> Unit,
    onSetMaxPriceBzd: (Double?) -> Unit,
    onToggleSearchAllBelize: () -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onToggleFavoriteMeal: (String) -> Unit,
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
    onRequestSupplierQuote: (SupplierProductEntity) -> Unit,
    onBookService: (ServiceSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFiltersSheet by remember { mutableStateOf(false) }
    var showLocationSheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val quickCravingTags = remember {
        listOf(
            MealTag.BELIZEAN_LOCAL,
            MealTag.BREAKFAST,
            MealTag.LUNCH,
            MealTag.DINNER,
            MealTag.SEAFOOD,
            MealTag.DRINKS,
            MealTag.SPICY,
            MealTag.VEGAN,
            MealTag.BUDGET
        )
    }

    val isDefaultBrowse = uiState.searchQuery.isBlank() &&
        uiState.selectedTags.isEmpty() &&
        !uiState.openNowOnly &&
        uiState.maxPriceBzd == null &&
        !uiState.favoritesOnly &&
        !uiState.searchAllBelize &&
        uiState.domain == DiscoveryDomain.FOOD

    val hasActiveFilters = uiState.selectedTags.isNotEmpty() ||
        uiState.openNowOnly ||
        uiState.maxPriceBzd != null ||
        uiState.searchQuery.isNotBlank() ||
        uiState.closestMatchMode ||
        uiState.searchAllBelize ||
        uiState.favoritesOnly

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // 1. Compact Editorial Header (Wordmark + 48dp Location & Fulfillment Pills)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 0.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f).fillMaxSize().background(GarifunaFlagYellow))
                        Box(modifier = Modifier.weight(1f).fillMaxSize().background(GarifunaFlagWhite))
                        Box(modifier = Modifier.weight(1f).fillMaxSize().background(GarifunaFlagBlack))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.brand_tagline),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("location_chip")
                                .clickable { showLocationSheet = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = "Choose Belize area",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (uiState.isGpsActive) "Near Me" else uiState.currentZone.townOrCity,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Compact Delivery / Pickup & Distance Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FulfillmentMode.entries.forEach { mode ->
                                    val selected = uiState.fulfillmentMode == mode
                                    Surface(
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.surfaceContainerLowest
                                        } else {
                                            Color.Transparent
                                        },
                                        shadowElevation = if (selected) 1.dp else 0.dp,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 40.dp)
                                            .clickable { onSetFulfillment(mode) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (mode == FulfillmentMode.DELIVERY) {
                                                    stringResource(R.string.delivery_label)
                                                } else {
                                                    stringResource(R.string.pickup_label)
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onSurface
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        FilterChip(
                            selected = uiState.closestMatchMode,
                            onClick = onToggleClosestMatch,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("closest_match_button"),
                            shape = RoundedCornerShape(999.dp),
                            label = {
                                Text(
                                    text = if (uiState.closestMatchMode) "Closest" else "${uiState.radiusMiles} mi",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.NearMe,
                                    contentDescription = "Sort by closest",
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        // 2. Elevated Pill Search Bar + Keyboard Search Action + Inline Autocomplete
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 14.dp, bottom = 6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shadowElevation = 2.dp,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField(
                        value = uiState.searchQuery,
                        onValueChange = onQueryChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            IconButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    onSubmitSearch(uiState.searchQuery)
                                }
                            ) {
                                Icon(
                                    Icons.Filled.Search,
                                    contentDescription = "Run search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (uiState.searchQuery.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            onQueryChange("")
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                        }
                                    ) {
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
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                onSubmitSearch(uiState.searchQuery)
                            }
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("smart_search_input")
                    )
                }

                AnimatedVisibility(visible = uiState.autocompleteSuggestions.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shadowElevation = 2.dp,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            uiState.autocompleteSuggestions.forEach { suggestion ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable {
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                            onSubmitSearch(suggestion)
                                        }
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
            }
        }

        // 3. Streamlined Pill Category Strip
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    val activeFilterCount = uiState.selectedTags.size +
                        (if (uiState.openNowOnly) 1 else 0) +
                        (if (uiState.maxPriceBzd != null) 1 else 0)
                    FilterChip(
                        selected = activeFilterCount > 0,
                        onClick = { showFiltersSheet = true },
                        modifier = Modifier.testTag("all_filters_button"),
                        shape = RoundedCornerShape(999.dp),
                        leadingIcon = {
                            Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = {
                            Text(
                                text = if (activeFilterCount == 0) "Filters" else "Filters ($activeFilterCount)",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    )
                }

                item {
                    FilterChip(
                        selected = uiState.openNowOnly,
                        onClick = onToggleOpenNow,
                        modifier = Modifier.testTag("open_now_chip"),
                        shape = RoundedCornerShape(999.dp),
                        leadingIcon = {
                            Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(15.dp))
                        },
                        label = { Text("Open Now") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }

                item {
                    FilterChip(
                        selected = uiState.maxPriceBzd == 15.0,
                        onClick = { onSetMaxPriceBzd(if (uiState.maxPriceBzd == 15.0) null else 15.0) },
                        modifier = Modifier.testTag("under_15_chip"),
                        shape = RoundedCornerShape(999.dp),
                        label = { Text("Under BZ$15") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }

                item {
                    FilterChip(
                        selected = uiState.searchAllBelize,
                        onClick = onToggleSearchAllBelize,
                        modifier = Modifier.testTag("all_belize_chip"),
                        shape = RoundedCornerShape(999.dp),
                        leadingIcon = {
                            Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("All Belize") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }

                if (uiState.favoriteMealIds.isNotEmpty() || uiState.favoritesOnly) {
                    item {
                        FilterChip(
                            selected = uiState.favoritesOnly,
                            onClick = onToggleFavoritesOnly,
                            modifier = Modifier.testTag("favorites_filter_chip"),
                            shape = RoundedCornerShape(999.dp),
                            leadingIcon = {
                                Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            label = { Text("Saved (${uiState.favoriteMealIds.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                items(quickCravingTags, key = { it.name }) { tag ->
                    val active = tag in uiState.selectedTags
                    FilterChip(
                        selected = active,
                        onClick = { onToggleTag(tag) },
                        modifier = Modifier.testTag("tag_chip_${tag.name.lowercase()}"),
                        shape = RoundedCornerShape(999.dp),
                        label = { Text(tag.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        // 4. Clean Elevated AI Helper Row (Gold limited to 36dp badge)
        if (isDefaultBrowse) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 1.5.dp,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("tell_me_what_to_eat_card")
                        .clickable {
                            onAskAiDirectly()
                            onNavigateTab(AppTab.ASK_AI)
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = "AI Assistant",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "What are we eating today?",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Your next good meal is closer than you think",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Ask AI",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 5. Gallery-Style Featured Carousel (Unobstructed 152dp photo + white editorial footer)
            item {
                val featured = remember(uiState.mealResults) { uiState.mealResults.take(4) }
                if (featured.isNotEmpty()) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = "Popular in ${uiState.currentZone.townOrCity}",
                            style = MaterialTheme.typography.titleLarge,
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
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOrderMeal(item) },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                shadowElevation = 2.dp,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column {
                                    Image(
                                        painter = painterResource(id = item.meal.imageRes),
                                        contentDescription = item.meal.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(152.dp)
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.meal.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "${item.vendor.name} • ${item.estimatedMinutes} min",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Icon(
                                                    imageVector = Icons.Filled.Star,
                                                    contentDescription = "Rating",
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = "${item.vendor.rating}",
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = "BZ$${"%.2f".format(item.meal.priceBzd)}",
                                            style = TabularPriceStyle,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Primary Feed Header (with anchored Clear & Local Services toggle)
        item {
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiState.domain == DiscoveryDomain.FOOD) {
                        val scopeLabel = if (uiState.searchAllBelize) "All Belize" else "Nearby Dishes"
                        "$scopeLabel (${uiState.mealResults.size})"
                    } else {
                        "Local Services (${uiState.serviceResults.size})"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasActiveFilters) {
                        TextButton(
                            onClick = onClearFilters,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Reset")
                        }
                    }
                    TextButton(
                        onClick = {
                            val next = if (uiState.domain == DiscoveryDomain.FOOD) {
                                DiscoveryDomain.SERVICES
                            } else {
                                DiscoveryDomain.FOOD
                            }
                            onSetDomain(next)
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.domain == DiscoveryDomain.FOOD) {
                                Icons.Filled.Build
                            } else {
                                Icons.Filled.Restaurant
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (uiState.domain == DiscoveryDomain.FOOD) "Services" else "Dishes",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // 7. Food / Services / Fallback / Supplier Results
        if (uiState.domain == DiscoveryDomain.FOOD) {
            if (uiState.mealResults.isEmpty()) {
                if (uiState.fallbackBelizeResults.isNotEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "No exact match within ${uiState.radiusMiles} mi — showing closest across Belize",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onToggleSearchAllBelize) {
                                    Text("Keep All")
                                }
                            }
                        }
                    }
                    items(uiState.fallbackBelizeResults, key = { "fb_${it.meal.id}" }) { item ->
                        MealResultCard(
                            result = item,
                            fulfillmentMode = uiState.fulfillmentMode,
                            onOrderClick = onOrderMeal,
                            isFavorite = item.meal.id in uiState.favoriteMealIds,
                            onToggleFavorite = { onToggleFavoriteMeal(item.meal.id) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 1.dp,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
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
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text("No matching dishes found", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (uiState.hiddenByDietaryOrSoldOutCount > 0) {
                                        "${uiState.hiddenByDietaryOrSoldOutCount} matching dish(es) were hidden by your Dietary preferences, fulfillment mode, or Sold Out stock."
                                    } else {
                                        "Try searching all of Belize, changing your town, or clearing active filters."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (!uiState.searchAllBelize) {
                                        OutlinedButton(
                                            onClick = onToggleSearchAllBelize,
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text("All Belize")
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { showLocationSheet = true },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text("Change Area")
                                        }
                                    }
                                    Button(
                                        onClick = onClearFilters,
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text("Reset Filters")
                                    }
                                }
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
                        isFavorite = item.meal.id in uiState.favoriteMealIds,
                        onToggleFavorite = { onToggleFavoriteMeal(item.meal.id) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // Unified Supplier & Farm Results when user types a search query matching pantry/farm goods
            if (uiState.searchQuery.isNotBlank() && uiState.supplierSearchResults.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Belize Farms & Suppliers (${uiState.supplierSearchResults.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(onClick = onOpenSupplierHub) {
                            Text("Open Hub")
                        }
                    }
                }
                items(uiState.supplierSearchResults.take(4), key = { "sup_${it.product.id}" }) { supResult ->
                    SupplierSearchResultCard(
                        result = supResult,
                        onRequestQuote = { onRequestSupplierQuote(supResult.product) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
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

        // 8. Calm Secondary Partner & Merchant Section
        if (isDefaultBrowse) {
            item {
                Spacer(Modifier.height(20.dp))
                BrandedMealRecommendations(
                    meals = uiState.allMealsWithVendor,
                    onOrderClick = onOrderMeal
                )
            }

            item {
                Spacer(Modifier.height(18.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shadowElevation = 1.dp,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.explore_platform),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Upload daily restaurant menus by text or list fresh produce & spices for free.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenMenuUpload,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("landing_menu_upload_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Upload Menu", style = MaterialTheme.typography.labelMedium)
                            }
                            Button(
                                onClick = onOpenSupplierHub,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("landing_supplier_free_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Supplier Hub", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFiltersSheet) {
        TagFilterModalSheet(
            selectedTags = uiState.selectedTags,
            radiusMiles = uiState.radiusMiles,
            openNowOnly = uiState.openNowOnly,
            maxPriceBzd = uiState.maxPriceBzd,
            onToggleTag = onToggleTag,
            onRadiusChange = onSetRadius,
            onToggleOpenNow = onToggleOpenNow,
            onSetMaxPriceBzd = onSetMaxPriceBzd,
            onClearAll = onClearFilters,
            onDismiss = { showFiltersSheet = false }
        )
    }

    if (showLocationSheet) {
        LocationSelectorSheet(
            currentZone = uiState.currentZone,
            customAddress = uiState.customAddress,
            isGpsActive = uiState.isGpsActive,
            locationPermissionDenied = uiState.locationPermissionDenied,
            onRequestGps = onRequestGps,
            onSelectZone = onSelectZone,
            onDismiss = { showLocationSheet = false }
        )
    }

    if (showVoiceSheet) {
        VoiceSearchModalSheet(
            onVoiceQuerySelected = { query ->
                onSubmitSearch(query)
                focusManager.clearFocus()
                keyboardController?.hide()
            },
            onDismiss = { showVoiceSheet = false }
        )
    }
}
