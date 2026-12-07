package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.model.FulfillmentMode
import com.example.data.model.MealSearchResult
import com.example.domain.SmartDiscoveryEngine
import com.example.ui.KainaUiState
import com.example.ui.components.SponsoredProductTag
import kotlin.math.roundToInt

@Composable
fun MapDiscoveryScreen(
    uiState: KainaUiState,
    onToggleClosestMatch: () -> Unit,
    onSetRadius: (Int) -> Unit,
    onSetFulfillment: (FulfillmentMode) -> Unit,
    onSelectVendor: (String?) -> Unit,
    onRequestGps: () -> Unit,
    onOrderMeal: (MealSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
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
        // Top Radar Controls
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 1.dp
        ) {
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
                        Text("Nearby Geohash Map", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "${uiState.currentZone.name} • Geohash ${uiState.userGeohash}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilterChip(
                        selected = uiState.closestMatchMode,
                        onClick = onToggleClosestMatch,
                        modifier = Modifier.testTag("map_closest_match_btn"),
                        label = { Text("Closest Match") },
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
                        text = "Radius: ${uiState.radiusMiles} mi",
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
                        selected = uiState.fulfillmentMode == FulfillmentMode.PICKUP_NEARBY,
                        onClick = {
                            val next = if (uiState.fulfillmentMode == FulfillmentMode.DELIVERY) {
                                FulfillmentMode.PICKUP_NEARBY
                            } else {
                                FulfillmentMode.DELIVERY
                            }
                            onSetFulfillment(next)
                        },
                        label = {
                            Text(if (uiState.fulfillmentMode == FulfillmentMode.DELIVERY) "Delivery" else "Pickup")
                        }
                    )
                }
            }
        }

        // Interactive Coastal Belize Canvas Map with Vendor & Service Pins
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

            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val landColor = Color(0xFFFAF6EB)
                    val seaColor = Color(0xFFD7EFF5)
                    val roadColor = Color(0xFFE3DAC4)
                    val ringColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = landColor)

                        // Caribbean Sea coastline along the eastern edge
                        val seaPath = Path().apply {
                            moveTo(size.width * 0.72f, 0f)
                            cubicTo(
                                size.width * 0.85f, size.height * 0.30f,
                                size.width * 0.65f, size.height * 0.65f,
                                size.width * 0.82f, size.height
                            )
                            lineTo(size.width, size.height)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path = seaPath, color = seaColor)

                        // Subtle Belize arterial roads
                        for (i in 1..5) {
                            val y = size.height * (i * 0.17f)
                            drawLine(roadColor, Offset(0f, y), Offset(size.width * 0.76f, y + 18f), strokeWidth = 3f)
                        }
                        for (j in 1..4) {
                            val x = size.width * (j * 0.18f)
                            drawLine(roadColor, Offset(x, 0f), Offset(x - 16f, size.height), strokeWidth = 3f)
                        }

                        // Concentric Geohash Radius Rings
                        val maxRadiusPx = size.minDimension * 0.42f
                        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        drawCircle(
                            color = ringColor,
                            radius = maxRadiusPx,
                            center = Offset(centerX, centerY),
                            style = Stroke(width = 3f, pathEffect = dash)
                        )
                        drawCircle(
                            color = ringColor,
                            radius = maxRadiusPx * 0.55f,
                            center = Offset(centerX, centerY),
                            style = Stroke(width = 2.5f, pathEffect = dash)
                        )

                        // User GPS / Zone Center Pulse (Garifuna Gold halo + Obsidian core)
                        drawCircle(
                            color = Color(0x3BE6A100),
                            radius = 30f,
                            center = Offset(centerX, centerY)
                        )
                        drawCircle(
                            color = Color(0xFF18181C),
                            radius = 12f,
                            center = Offset(centerX, centerY)
                        )
                        drawCircle(
                            color = Color(0xFFF5B700),
                            radius = 5f,
                            center = Offset(centerX, centerY)
                        )
                    }

                    // GPS Refresh Pill
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clickable { onRequestGps() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Filled.MyLocation,
                                contentDescription = "Refresh GPS",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (uiState.isGpsActive) "GPS Locked" else "Recenter GPS",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    // Map Legend
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendDot(color = MaterialTheme.colorScheme.secondary, label = "Grace Partner")
                            LegendDot(color = MaterialTheme.colorScheme.primary, label = "Kitchen")
                            LegendDot(color = Color(0xFF2563EB), label = "Services")
                        }
                    }

                    // Vendor Pins projected relative to user lat/lng
                    val scaleFactor = (mapWidthPx.coerceAtMost(mapHeightPx) * 0.36f) / (uiState.radiusMiles.coerceAtLeast(1) * 0.015f)
                    pinnedVendors.forEach { item ->
                        val dLat = (item.vendor.latitude - uiState.userLat).toFloat()
                        val dLon = (item.vendor.longitude - uiState.userLng).toFloat()
                        val pinX = (centerX + dLon * scaleFactor).coerceIn(40f, mapWidthPx - 140f)
                        val pinY = (centerY - dLat * scaleFactor).coerceIn(60f, mapHeightPx - 90f)
                        val isSelected = selectedResult?.vendor?.id == item.vendor.id
                        val pinColor = if (item.vendor.isGraceKennedyPartner) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                        val pinContentColor = if (isSelected || !item.vendor.isGraceKennedyPartner) {
                            Color.White
                        } else {
                            Color(0xFF141416)
                        }

                        Surface(
                            modifier = Modifier
                                .offset { IntOffset((pinX - 36).roundToInt(), (pinY - 22).roundToInt()) }
                                .testTag("map_pin_${item.vendor.id}")
                                .clickable { onSelectVendor(item.vendor.id) },
                            color = if (isSelected) MaterialTheme.colorScheme.tertiary else pinColor,
                            shape = RoundedCornerShape(14.dp),
                            shadowElevation = if (isSelected) 6.dp else 2.dp,
                            border = BorderStroke(1.5.dp, Color.White)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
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

                    // Extensible Service Pins (Plumber / Electrician preview)
                    uiState.serviceResults.take(2).forEach { srv ->
                        val dLat = (srv.provider.latitude - uiState.userLat).toFloat()
                        val dLon = (srv.provider.longitude - uiState.userLng).toFloat()
                        val pinX = (centerX + dLon * scaleFactor).coerceIn(48f, mapWidthPx - 120f)
                        val pinY = (centerY - dLat * scaleFactor).coerceIn(70f, mapHeightPx - 90f)
                        Surface(
                            modifier = Modifier.offset { IntOffset((pinX - 24).roundToInt(), (pinY + 12).roundToInt()) },
                            color = Color(0xFF2563EB),
                            shape = CircleShape,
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

        // Selected Vendor Bottom Carousel / Preview Card
        if (selectedResult != null) {
            val vendorDishes = vendorGroups[selectedResult.vendor.id].orEmpty()
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(selectedResult.vendor.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${"%.1f".format(selectedResult.distanceMiles)} mi • ${selectedResult.estimatedMinutes} min • ${selectedResult.geohash}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selectedResult.vendor.isGraceKennedyPartner) {
                            SponsoredProductTag(label = "Grace Partner")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(vendorDishes, key = { it.meal.id }) { dish ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier
                                    .width(230.dp)
                                    .clickable { onOrderMeal(dish) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dish.meal.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "BZ$${"%.2f".format(dish.meal.priceBzd)} • ${dish.matchScore}% match",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { onOrderMeal(dish) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No open kitchens inside ${uiState.radiusMiles} miles. Expand the radius slider above.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
