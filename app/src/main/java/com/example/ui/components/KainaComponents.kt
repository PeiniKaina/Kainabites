package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SeedCatalog
import com.example.data.model.AvailabilityStatus
import com.example.data.model.BelizeBankMethod
import com.example.data.model.BelizeZone
import com.example.data.model.FulfillmentMode
import com.example.data.model.MealSearchResult
import com.example.data.model.MealTag
import com.example.data.model.MealTagCategory
import com.example.data.model.Vendor
import com.example.domain.ServiceSearchResult
import com.example.domain.SupplierSearchResult
import com.example.ui.theme.ReefError
import com.example.ui.theme.ReefSuccess
import com.example.ui.theme.TabularPriceStyle
import kotlin.math.roundToInt

fun launchGoogleMapsDirections(context: Context, vendor: Vendor, walking: Boolean) {
    val navUri = Uri.parse(
        "google.navigation:q=${vendor.latitude},${vendor.longitude}${if (walking) "&mode=w" else ""}"
    )
    val navIntent = Intent(Intent.ACTION_VIEW, navUri)
    val navStarted = runCatching { context.startActivity(navIntent) }.isSuccess
    if (navStarted) return

    val geoUri = Uri.parse(
        "geo:${vendor.latitude},${vendor.longitude}?q=${Uri.encode("${vendor.name}, ${vendor.townOrCity}, Belize")}"
    )
    val geoStarted = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, geoUri)) }.isSuccess
    if (geoStarted) return

    val webUri = Uri.parse("https://maps.google.com/?q=${vendor.latitude},${vendor.longitude}")
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
}

@Composable
fun SponsoredProductTag(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Partner ingredient",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BrandedMealRecommendations(
    meals: List<MealSearchResult>,
    onOrderClick: (MealSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val branded = remember(meals) {
        meals.filter { it.meal.isGraceKennedySponsored && it.effectiveAvailability != AvailabilityStatus.SOLD_OUT }
    }
    if (branded.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Grace Kennedy Picks",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Local dishes made with Caribbean pantry staples",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(branded, key = { it.meal.id }) { item ->
                Card(
                    modifier = Modifier
                        .width(232.dp)
                        .testTag("gk_meal_${item.meal.id}")
                        .clickable { onOrderClick(item) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                        ) {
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
                                            colorStops = arrayOf(
                                                0.0f to Color.Transparent,
                                                0.6f to Color.Transparent,
                                                1.0f to Color(0xA60E0E12)
                                            )
                                        )
                                    )
                            )
                            Surface(
                                color = Color(0xE6141418),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "BZ$${"%.2f".format(item.meal.priceBzd)}",
                                    style = TabularPriceStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = item.meal.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${item.vendor.name} • ${"%.1f".format(item.distanceMiles)} mi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MealResultCard(
    result: MealSearchResult,
    fulfillmentMode: FulfillmentMode,
    onOrderClick: (MealSearchResult) -> Unit,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("meal_card_${result.meal.id}")
            .clickable { onOrderClick(result) },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 1.5.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (result.isDailySpecial || result.effectiveAvailability == AvailabilityStatus.ONLY_WEEKENDS) {
                    Surface(
                        color = if (result.isDailySpecial) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = if (result.isDailySpecial) "Today's Special" else "Weekends Only",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (result.isDailySpecial) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = result.meal.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${result.vendor.name} • ${result.vendor.townOrCity}",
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
                        text = "${result.vendor.rating}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                val statusText = if (result.isOpenNow) "Open" else "Closed"
                val reasonSnippet = result.matchReasons.firstOrNull() ?: result.vendor.hoursLabel
                Text(
                    text = "$statusText • $reasonSnippet",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (result.isOpenNow) ReefSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "BZ$${"%.2f".format(result.meal.priceBzd)}",
                            style = TabularPriceStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val distanceEtaText = if (result.distanceMiles <= 1.2) {
                            "${result.walkingMinutes} min walk • ${"%.1f".format(result.distanceMiles)} mi"
                        } else if (fulfillmentMode == FulfillmentMode.DELIVERY) {
                            "${result.estimatedMinutes} min • ${"%.1f".format(result.distanceMiles)} mi"
                        } else {
                            "Pickup ${result.estimatedMinutes} min • ${"%.1f".format(result.distanceMiles)} mi"
                        }
                        Text(
                            text = distanceEtaText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (onToggleFavorite != null) {
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("fav_btn_${result.meal.id}")
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = if (isFavorite) "Remove from favorites" else "Save to favorites",
                                    tint = if (isFavorite) ReefError else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Button(
                            onClick = { onOrderClick(result) },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("order_btn_${result.meal.id}"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("Order", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            Image(
                painter = painterResource(id = result.meal.imageRes),
                contentDescription = result.meal.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }
    }
}

@Composable
fun SupplierSearchResultCard(
    result: SupplierSearchResult,
    onRequestQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prod = result.product
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("supplier_search_card_${prod.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 1.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = "Local Supplier",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = prod.productName,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${prod.supplierName} • ${prod.district.removeSuffix(" District")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "BZ$${"%.2f".format(prod.priceBzd)} / ${prod.unitLabel}",
                        style = TabularPriceStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = onRequestQuote,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Quote", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServiceProviderCard(
    result: ServiceSearchResult,
    onBookClick: (ServiceSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("service_card_${result.provider.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 1.5.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Build,
                                contentDescription = result.provider.trade,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(result.provider.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${result.provider.trade} • ${result.provider.zoneName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "BZ$${result.provider.hourlyRateBzd.roundToInt()}/hr",
                    style = TabularPriceStyle,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${"%.1f".format(result.distanceMiles)} mi away",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (result.provider.weekendAvailable) {
                    Surface(
                        color = ReefSuccess.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Weekends Available",
                            style = MaterialTheme.typography.labelSmall,
                            color = ReefSuccess,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                result.provider.certifications.take(2).forEach { cert ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = cert,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ETA ~${result.provider.responseMinutes} min • ★ ${result.provider.rating}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { onBookClick(result) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Request Quote")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TagFilterModalSheet(
    selectedTags: Set<MealTag>,
    radiusMiles: Int,
    openNowOnly: Boolean,
    maxPriceBzd: Double?,
    onToggleTag: (MealTag) -> Unit,
    onRadiusChange: (Int) -> Unit,
    onToggleOpenNow: () -> Unit,
    onSetMaxPriceBzd: (Double?) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filters & Distance", style = MaterialTheme.typography.headlineSmall)
                TextButton(
                    onClick = onClearAll,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Reset")
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Search radius: $radiusMiles miles",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Slider(
                value = radiusMiles.toFloat(),
                onValueChange = { onRadiusChange(it.roundToInt()) },
                valueRange = 1f..10f,
                steps = 8,
                modifier = Modifier.testTag("radius_slider")
            )

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Hours & Budget",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = openNowOnly,
                    onClick = onToggleOpenNow,
                    leadingIcon = {
                        Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Open Now") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                FilterChip(
                    selected = maxPriceBzd == null,
                    onClick = { onSetMaxPriceBzd(null) },
                    label = { Text("Any price") }
                )
                FilterChip(
                    selected = maxPriceBzd == 15.0,
                    onClick = { onSetMaxPriceBzd(if (maxPriceBzd == 15.0) null else 15.0) },
                    label = { Text("Under BZ$15") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                FilterChip(
                    selected = maxPriceBzd == 22.0,
                    onClick = { onSetMaxPriceBzd(if (maxPriceBzd == 22.0) null else 22.0) },
                    label = { Text("Under BZ$22") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }

            MealTagCategory.entries.forEach { category ->
                Spacer(Modifier.height(12.dp))
                Text(
                    text = category.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealTag.entries.filter { it.category == category }.forEach { tag ->
                        val active = tag in selectedTags
                        FilterChip(
                            selected = active,
                            onClick = { onToggleTag(tag) },
                            label = { Text(tag.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Show Matching Dishes")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LocationSelectorSheet(
    currentZone: BelizeZone,
    customAddress: String,
    isGpsActive: Boolean,
    locationPermissionDenied: Boolean,
    onRequestGps: () -> Unit,
    onSelectZone: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var addressInput by remember(customAddress) { mutableStateOf(customAddress) }
    var selectedDistrict by remember { mutableStateOf("All Districts") }
    var zoneQuery by remember { mutableStateOf("") }

    val districts = remember {
        listOf("All Districts") + SeedCatalog.zones.map { it.district }.distinct()
    }
    val filteredZones = remember(selectedDistrict, zoneQuery) {
        val q = zoneQuery.trim().lowercase()
        SeedCatalog.zones.filter { zone ->
            val districtMatch = selectedDistrict == "All Districts" || zone.district == selectedDistrict
            val textMatch = q.isBlank() ||
                zone.name.lowercase().contains(q) ||
                zone.townOrCity.lowercase().contains(q) ||
                zone.district.lowercase().contains(q) ||
                zone.postalHint.lowercase().contains(q)
            districtMatch && textMatch
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text("Choose Your Area", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Approximate location helps estimate delivery times. You can always select any Belize town manually.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            if (locationPermissionDenied) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Location permission is turned off. Select your Belize town below, or tap Use My Approximate Location to try again.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    onRequestGps()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("use_gps_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isGpsActive) "Refresh My Approximate Location" else "Use My Approximate Location")
            }

            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = zoneQuery,
                onValueChange = { zoneQuery = it },
                label = { Text("Search Town or District") },
                placeholder = { Text("e.g., Punta Gorda, Dangriga, Belmopan") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("zone_search_input")
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = addressInput,
                onValueChange = { addressInput = it },
                label = { Text("Delivery Street or Landmark (Optional)") },
                placeholder = { Text("e.g., Front Street, Punta Gorda") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Text("Belize Districts", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                districts.forEach { district ->
                    FilterChip(
                        selected = selectedDistrict == district,
                        onClick = { selectedDistrict = district },
                        label = {
                            Text(
                                text = district.removeSuffix(" District"),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Towns & Neighborhoods (${filteredZones.size})", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))

            filteredZones.forEach { zone ->
                val selected = !isGpsActive && zone.id == currentZone.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onSelectZone(zone.id, addressInput)
                            onDismiss()
                        }
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = {
                            onSelectZone(zone.id, addressInput)
                            onDismiss()
                        }
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(zone.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text(
                            text = "${zone.district} • ${zone.postalHint}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceSearchModalSheet(
    onVoiceQuerySelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spoken = matches?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            onVoiceQuerySelected(spoken)
            onDismiss()
        }
    }

    val samplePhrases = listOf(
        "Conch fritters near me",
        "Something crunchy and spicy",
        "Vegan stew in Belize City",
        "Fry jacks near me",
        "Punta Gorda seafood"
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(60.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Voice search microphone",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Voice Search", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Speak your craving in English, Kriol, or Spanish — or pick a quick example.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "What are you craving?")
                    }
                    try {
                        speechLauncher.launch(intent)
                    } catch (_: Exception) {
                        onVoiceQuerySelected("Conch fritters near me")
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Start Speaking")
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Try Saying",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                samplePhrases.forEach { phrase ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            onVoiceQuerySelected(phrase)
                            onDismiss()
                        },
                        label = { Text(phrase) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OrderCheckoutSheet(
    mealResult: MealSearchResult,
    fulfillmentMode: FulfillmentMode,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    onReportIssue: (issueType: String, note: String) -> Unit = { _, _ -> },
    onConfirmOrder: (BelizeBankMethod, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedBank by remember { mutableStateOf(BelizeBankMethod.BELIZE_BANK) }
    var quantity by remember(mealResult.meal.id) { mutableStateOf(1) }
    var showReportForm by remember(mealResult.meal.id) { mutableStateOf(false) }
    var selectedIssue by remember(mealResult.meal.id) { mutableStateOf("Sold Out Today") }
    var reportNote by remember(mealResult.meal.id) { mutableStateOf("") }
    var reportSent by remember(mealResult.meal.id) { mutableStateOf(false) }
    val totalBzd = mealResult.meal.priceBzd * quantity

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dish Details & Order", style = MaterialTheme.typography.headlineSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val shareText = buildString {
                                append("What's cooking today? Check KainaBites!\n")
                                append("${mealResult.meal.title} — BZ$${"%.2f".format(mealResult.meal.priceBzd)}\n")
                                append("From ${mealResult.vendor.name} (${mealResult.vendor.townOrCity})\n")
                                append("Your next good meal is closer than you think.")
                            }
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Share dish"))
                            }
                        },
                        modifier = Modifier.testTag("share_dish_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share dish",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (onToggleFavorite != null) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove favorite" else "Save favorite",
                                tint = if (isFavorite) ReefError else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close checkout")
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Image(
                        painter = painterResource(id = mealResult.meal.imageRes),
                        contentDescription = mealResult.meal.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                    )
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(mealResult.meal.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${mealResult.vendor.name} • ${mealResult.vendor.townOrCity}, ${mealResult.vendor.district.removeSuffix(" District")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val etaPart = if (mealResult.distanceMiles <= 1.2) {
                            "${mealResult.walkingMinutes} min walk • ${fulfillmentMode.label} ~${mealResult.estimatedMinutes} min"
                        } else {
                            "${fulfillmentMode.label} ~${mealResult.estimatedMinutes} min"
                        }
                        Text(
                            text = "$etaPart • ${"%.1f".format(mealResult.distanceMiles)} mi • ★ ${mealResult.vendor.rating} (${mealResult.vendor.reviewCount})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        val openLabel = if (mealResult.isOpenNow) "Open now" else "Currently closed"
                        val streetSuffix = if (mealResult.vendor.streetHint.isNotBlank()) " • ${mealResult.vendor.streetHint}" else ""
                        Text(
                            text = "$openLabel • ${mealResult.vendor.hoursLabel}$streetSuffix",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (mealResult.isOpenNow) ReefSuccess else ReefError
                        )
                        if (mealResult.matchReasons.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Why suggested: ${mealResult.matchReasons.joinToString(" • ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = mealResult.meal.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        mealResult.meal.graceKennedyProductTag?.let { tag ->
                            Spacer(Modifier.height(8.dp))
                            SponsoredProductTag(label = tag)
                        }
                        if (mealResult.meal.tags.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                mealResult.meal.tags.take(4).forEach { tag ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = tag.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                        mealResult.vendor.socialPromoHandle?.let { handle ->
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Vendor updates: $handle",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    launchGoogleMapsDirections(
                                        context = context,
                                        vendor = mealResult.vendor,
                                        walking = mealResult.distanceMiles <= 1.2
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("directions_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Directions", style = MaterialTheme.typography.labelMedium)
                            }
                            if (mealResult.vendor.phoneNumber.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val telIntent = Intent(
                                            Intent.ACTION_DIAL,
                                            Uri.parse("tel:${mealResult.vendor.phoneNumber}")
                                        )
                                        runCatching { context.startActivity(telIntent) }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("call_vendor_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Call", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        TextButton(
                            onClick = { showReportForm = !showReportForm },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("report_listing_toggle"),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (reportSent) "Issue reported — thank you" else "Report wrong price, hours, or sold out",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        AnimatedVisibility(visible = showReportForm) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Sold Out Today", "Wrong Price", "Closed Today", "Wrong Hours").forEach { issue ->
                                        FilterChip(
                                            selected = selectedIssue == issue,
                                            onClick = { selectedIssue = issue },
                                            label = { Text(issue, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = reportNote,
                                    onValueChange = { reportNote = it },
                                    label = { Text("Optional quick note") },
                                    placeholder = { Text("e.g., Price is BZ$14 today or closes at 3 PM") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        onReportIssue(selectedIssue, reportNote)
                                        reportSent = true
                                        showReportForm = false
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("submit_report_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Submit Report")
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Quantity", style = MaterialTheme.typography.titleSmall)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    IconButton(
                                        onClick = { if (quantity > 1) quantity-- },
                                        enabled = quantity > 1,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text(
                                    text = "$quantity",
                                    style = TabularPriceStyle,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    IconButton(
                                        onClick = { if (quantity < 20) quantity++ },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Increase quantity", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total (BZD)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "BZ$${"%.2f".format(totalBzd)}",
                                style = TabularPriceStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Payment Method", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))

            BelizeBankMethod.entries.forEach { method ->
                val isSelected = selectedBank == method
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedBank = method },
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.AccountBalance,
                            contentDescription = method.displayName,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(method.displayName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = method.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onConfirmOrder(selectedBank, quantity) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("confirm_order_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Place Order • BZ$${"%.2f".format(totalBzd)}")
            }
        }
    }
}
