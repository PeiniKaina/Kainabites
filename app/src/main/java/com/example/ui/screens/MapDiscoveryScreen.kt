package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.model.FulfillmentMode
import com.example.data.model.MealSearchResult
import com.example.ui.KainaUiState
import com.example.ui.components.SponsoredProductTag
import com.example.ui.components.launchGoogleMapsDirections
import com.example.ui.theme.ReefError
import com.example.ui.theme.ReefSuccess
import com.example.ui.theme.TabularPriceStyle
import kotlin.math.roundToInt

@Composable
fun MapDiscoveryScreen(
    uiState: KainaUiState,
    onToggleClosestMatch: () -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onSetRadius: (Int) -> Unit,
    onSetFulfillment: (FulfillmentMode) -> Unit,
    onSelectVendor: (String?) -> Unit,
    onRequestGps: () -> Unit,
    onOrderMeal: (MealSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vendorGroups = remember(uiState.mealResults) {
        uiState.mealResults.groupBy { it.vendor.id }
    }
    val pinnedVendors = remember(vendorGroups) {
        vendorGroups.values.map { list -> list.first() }.sortedBy { it.distanceMiles }
    }
    val selectedResult = remember(pinnedVendors, uiState.selectedMapVendorId) {
        pinnedVendors.find { it.vendor.id == uiState.selectedMapVendorId } ?: pinnedVendors.firstOrNull()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Editorial Top Map Controls
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 0.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Nearby Map", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                text = "${uiState.currentZone.townOrCity} • ${pinnedVendors.size} kitchens within ${uiState.radiusMiles} mi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilterChip(
                            selected = uiState.closestMatchMode,
                            onClick = onToggleClosestMatch,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("map_closest_match_btn"),
                            shape = RoundedCornerShape(999.dp),
                            label = { Text("Closest") },
                            leadingIcon = {
                                Icon(Icons.Filled.NearMe, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${uiState.radiusMiles} mi",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Slider(
                            value = uiState.radiusMiles.toFloat(),
                            onValueChange = { onSetRadius(it.roundToInt()) },
                            valueRange = 1f..10f,
                            steps = 8,
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = uiState.favoritesOnly,
                            onClick = onToggleFavoritesOnly,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("map_saved_only_chip"),
                            shape = RoundedCornerShape(999.dp),
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = if (uiState.favoritesOnly) MaterialTheme.colorScheme.onPrimaryContainer else ReefError,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            label = { Text("Saved (${uiState.favoriteMealIds.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                        FilterChip(
                            selected = uiState.fulfillmentMode == FulfillmentMode.PICKUP_NEARBY,
                            onClick = {
                                val next = if (uiState.fulfillmentMode == FulfillmentMode.DELIVERY) {
                                    FulfillmentMode.PICKUP_NEARBY
                                } else {
                                    FulfillmentMode.DELIVERY
                                }
                                onSetFulfillment(next)
                            },
                            shape = RoundedCornerShape(999.dp),
                            label = {
                                Text(if (uiState.fulfillmentMode == FulfillmentMode.DELIVERY) "Delivery" else "Pickup")
                            }
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        // Architectural Coastal Cartography Canvas
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(14.dp)
        ) {
            val mapWidthPx = constraints.maxWidth.toFloat()
            val mapHeightPx = constraints.maxHeight.toFloat()
            val centerX = mapWidthPx * 0.48f
            val centerY = mapHeightPx * 0.52f

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 2.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val landColor = Color(0xFFF6F4EE)
                    val seaColor = Color(0xFFDCE8EC)
                    val arterialRoad = Color(0xFFE7E2D6)
                    val localStreet = Color(0xFFEDE9DF)
                    val ringColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = landColor)

                        val seaPath = Path().apply {
                            moveTo(size.width * 0.74f, 0f)
                            cubicTo(
                                size.width * 0.86f, size.height * 0.30f,
                                size.width * 0.68f, size.height * 0.65f,
                                size.width * 0.83f, size.height
                            )
                            lineTo(size.width, size.height)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path = seaPath, color = seaColor)

                        // Fine local grid streets
                        for (i in 1..7) {
                            val y = size.height * (i * 0.125f)
                            drawLine(localStreet, Offset(0f, y), Offset(size.width * 0.78f, y + 10f), strokeWidth = 1.5f)
                        }
                        for (j in 1..6) {
                            val x = size.width * (j * 0.13f)
                            drawLine(localStreet, Offset(x, 0f), Offset(x - 10f, size.height), strokeWidth = 1.5f)
                        }
                        // Primary coastal & inland arteries
                        drawLine(arterialRoad, Offset(0f, size.height * 0.45f), Offset(size.width * 0.76f, size.height * 0.50f), strokeWidth = 5f)
                        drawLine(arterialRoad, Offset(size.width * 0.42f, 0f), Offset(size.width * 0.36f, size.height), strokeWidth = 5f)

                        val maxRadiusPx = size.minDimension * 0.42f
                        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        drawCircle(
                            color = ringColor,
                            radius = maxRadiusPx,
                            center = Offset(centerX, centerY),
                            style = Stroke(width = 2.5f, pathEffect = dash)
                        )
                        drawCircle(
                            color = ringColor,
                            radius = maxRadiusPx * 0.55f,
                            center = Offset(centerX, centerY),
                            style = Stroke(width = 2f, pathEffect = dash)
                        )

                        // User anchor dot
                        drawCircle(
                            color = Color(0x33D99000),
                            radius = 28f,
                            center = Offset(centerX, centerY)
                        )
                        drawCircle(
                            color = Color(0xFF16161A),
                            radius = 11f,
                            center = Offset(centerX, centerY)
                        )
                        drawCircle(
                            color = Color(0xFFF5B700),
                            radius = 4.5f,
                            center = Offset(centerX, centerY)
                        )
                    }

                    // 48dp-compliant GPS Refresh Pill
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(999.dp),
                        shadowElevation = 2.dp,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onRequestGps() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Filled.MyLocation,
                                contentDescription = "Use approximate location",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (uiState.isGpsActive) "GPS Active" else "Use GPS",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    // Compact Legend Pill
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.95f),
                        shape = RoundedCornerShape(999.dp),
                        shadowElevation = 1.dp,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendDot(color = MaterialTheme.colorScheme.primary, label = "Kitchen")
                            LegendDot(color = MaterialTheme.colorScheme.secondary, label = "Partner")
                        }
                    }

                    // Price Pin Markers
                    val scaleFactor = (mapWidthPx.coerceAtMost(mapHeightPx) * 0.36f) / (uiState.radiusMiles.coerceAtLeast(1) * 0.015f)
                    pinnedVendors.forEach { item ->
                        val dLat = (item.vendor.latitude - uiState.userLat).toFloat()
                        val dLon = (item.vendor.longitude - uiState.userLng).toFloat()
                        val pinX = (centerX + dLon * scaleFactor).coerceIn(48f, mapWidthPx - 144f)
                        val pinY = (centerY - dLat * scaleFactor).coerceIn(72f, mapHeightPx - 96f)
                        val isSelected = selectedResult?.vendor?.id == item.vendor.id
                        val pinColor = when {
                            isSelected -> MaterialTheme.colorScheme.tertiary
                            item.vendor.isGraceKennedyPartner -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.primary
                        }
                        val pinContentColor = if (isSelected || !item.vendor.isGraceKennedyPartner) {
                            Color.White
                        } else {
                            Color(0xFF141416)
                        }

                        Surface(
                            modifier = Modifier
                                .offset { IntOffset((pinX - 36).roundToInt(), (pinY - 22).roundToInt()) }
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("map_pin_${item.vendor.id}")
                                .clickable { onSelectVendor(item.vendor.id) },
                            color = pinColor,
                            shape = RoundedCornerShape(999.dp),
                            shadowElevation = if (isSelected) 6.dp else 2.dp,
                            border = BorderStroke(1.5.dp, Color.White)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (item.vendor.isGraceKennedyPartner) Icons.Filled.Verified else Icons.Filled.Restaurant,
                                    contentDescription = item.vendor.name,
                                    tint = pinContentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "BZ$${item.meal.priceBzd.roundToInt()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = pinContentColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Cohesive Warm Charcoal Service Pin Preview
                    uiState.serviceResults.take(1).forEach { srv ->
                        val dLat = (srv.provider.latitude - uiState.userLat).toFloat()
                        val dLon = (srv.provider.longitude - uiState.userLng).toFloat()
                        val pinX = (centerX + dLon * scaleFactor).coerceIn(48f, mapWidthPx - 120f)
                        val pinY = (centerY - dLat * scaleFactor).coerceIn(72f, mapHeightPx - 96f)
                        Surface(
                            modifier = Modifier.offset { IntOffset((pinX - 24).roundToInt(), (pinY + 14).roundToInt()) },
                            color = MaterialTheme.colorScheme.tertiary,
                            shape = CircleShape,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.5.dp, Color.White)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Build,
                                contentDescription = srv.provider.name,
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Selected Vendor Floating Card with Dish Thumbnails
        if (selectedResult != null) {
            val vendorDishes = vendorGroups[selectedResult.vendor.id].orEmpty()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 2.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = selectedResult.vendor.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (selectedResult.vendor.isGraceKennedyPartner) {
                                    SponsoredProductTag(label = "Partner")
                                }
                            }
                            val walkPrefix = if (selectedResult.distanceMiles <= 1.2) {
                                "${selectedResult.walkingMinutes} min walk • "
                            } else {
                                "${selectedResult.estimatedMinutes} min • "
                            }
                            Text(
                                text = "$walkPrefix${"%.1f".format(selectedResult.distanceMiles)} mi • ${selectedResult.vendor.hoursLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (selectedResult.isOpenNow) "Open now • ${selectedResult.vendor.townOrCity}" else "Closed right now • ${selectedResult.vendor.townOrCity}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selectedResult.isOpenNow) ReefSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = {
                                launchGoogleMapsDirections(
                                    context = context,
                                    vendor = selectedResult.vendor,
                                    walking = selectedResult.distanceMiles <= 1.2
                                )
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("map_directions_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Directions, contentDescription = "Start navigation", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Go", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(vendorDishes, key = { it.meal.id }) { dish ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier
                                    .width(248.dp)
                                    .clickable { onOrderMeal(dish) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = dish.meal.imageRes),
                                        contentDescription = dish.meal.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dish.meal.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "BZ$${"%.2f".format(dish.meal.priceBzd)}",
                                            style = TabularPriceStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Button(
                                        onClick = { onOrderMeal(dish) },
                                        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Order", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "No kitchens within ${uiState.radiusMiles} miles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { onSetRadius(10) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Expand to 10 mi", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
