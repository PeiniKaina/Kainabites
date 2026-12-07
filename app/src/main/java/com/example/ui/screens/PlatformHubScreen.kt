package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.SeedCatalog
import com.example.data.model.AvailabilityStatus
import com.example.data.model.BelizeBankMethod
import com.example.data.model.SupplierCategory
import com.example.data.model.SupplierPlanTier
import com.example.ui.KainaUiState
import com.example.ui.PlatformSection
import com.example.ui.theme.GarifunaFlagBlack
import com.example.ui.theme.GarifunaFlagYellow
import com.example.ui.theme.ReefError
import com.example.ui.theme.ReefSuccess
import com.example.ui.theme.ReefWarning
import com.example.ui.theme.WhatsAppGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlatformHubScreen(
    uiState: KainaUiState,
    onSelectSection: (PlatformSection) -> Unit,
    onUpdateAvailability: (mealId: String, status: AvailabilityStatus, isSpecial: Boolean) -> Unit,
    onSelectVendorDate: (String) -> Unit,
    onPublishDailyMenuText: (vendorId: String, rawText: String) -> Unit,
    onImportDailyMenuUrl: (vendorId: String, rawUrl: String) -> Unit,
    onSubmitFreeSupplierProduct: (
        supplierName: String,
        productName: String,
        category: SupplierCategory,
        district: String,
        unitLabel: String,
        priceBzd: Double,
        contactNote: String
    ) -> Unit,
    onUpgradeSupplierPlan: (productId: Long, tier: SupplierPlanTier) -> Unit,
    onSelectWhatsAppLang: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSection = uiState.platformSection
    val context = LocalContext.current

    if (activeSection != PlatformSection.VENDOR_CMS) {
        BackHandler { onSelectSection(PlatformSection.VENDOR_CMS) }
    }

    val dateOptions = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val today = fmt.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val tomorrow = fmt.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 3)
        val weekend = fmt.format(cal.time)
        listOf("Today ($today)" to today, "Tomorrow ($tomorrow)" to tomorrow, "Weekend ($weekend)" to weekend)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text("KainaBites Platform Hub", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Text Menu Upload • Free Supplier Marketplace & Revenue • Belize Banking",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    PlatformSection.entries.forEachIndexed { idx, section ->
                        SegmentedButton(
                            selected = activeSection == section,
                            onClick = { onSelectSection(section) },
                            shape = SegmentedButtonDefaults.itemShape(idx, PlatformSection.entries.size),
                            modifier = Modifier.testTag("platform_tab_${section.name.lowercase()}")
                        ) {
                            Text(section.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
            }
        }

        when (activeSection) {
            PlatformSection.VENDOR_CMS -> {
                var selectedVendorId by remember { mutableStateOf("v_pg_walagante") }
                var menuTextInput by remember {
                    mutableStateOf("Toledo Coconut Snapper Stew - BZ$22 [SPECIAL]\nHot Fry Jacks & Beans - BZ$11\nCassava Cake Slice - BZ$8")
                }
                var menuUrlInput by remember { mutableStateOf("") }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Easy Text / SMS / Internet Menu Upload Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        color = GarifunaFlagYellow,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.CloudUpload,
                                            contentDescription = null,
                                            tint = GarifunaFlagBlack,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Easy Daily Menu Upload (Text or Web Link)",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "Paste WhatsApp/SMS text or fetch a web menu link — publishes live to Discover & Map.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                Text("Select Restaurant / Kitchen", style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SeedCatalog.vendors.take(6).forEach { vendor ->
                                        FilterChip(
                                            selected = selectedVendorId == vendor.id,
                                            onClick = { selectedVendorId = vendor.id },
                                            label = {
                                                Text(
                                                    text = "${vendor.name.substringBefore(" ")} (${vendor.townOrCity.substringBefore(" ")})",
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        )
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = menuTextInput,
                                    onValueChange = { menuTextInput = it },
                                    label = { Text("Paste Today's Menu Text (one dish per line)") },
                                    placeholder = { Text("Dish Name - BZ$15 [SPECIAL]") },
                                    minLines = 3,
                                    maxLines = 5,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("text_menu_upload_input")
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onPublishDailyMenuText(selectedVendorId, menuTextInput) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("publish_text_menu_btn"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Publish Text Menu")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            menuTextInput = "PG Lobster Hudut - BZ$26 [SPECIAL]\nStew Chicken Rice & Beans - BZ$15\nSpicy Conch Fritters - BZ$18"
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Sample")
                                    }
                                }

                                Spacer(Modifier.height(12.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Spacer(Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = menuUrlInput,
                                    onValueChange = { menuUrlInput = it },
                                    label = { Text("Or Import via Internet Menu Link (URL)") },
                                    placeholder = { Text("https://example.com/daily-menu.txt") },
                                    leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { onImportDailyMenuUrl(selectedVendorId, menuUrlInput) },
                                    enabled = !uiState.isImportingMenuUrl && menuUrlInput.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    if (uiState.isImportingMenuUrl) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text("Fetch & Publish from Web Link")
                                }
                            }
                        }
                    }

                    // Dynamic Availability Header
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Inventory,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Live Kitchen Availability (${uiState.allMealsWithVendor.size} dishes)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Mark any dish Sold Out to immediately hide it from Discover & Map.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                                Spacer(Modifier.height(10.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    dateOptions.forEach { (label, dateVal) ->
                                        FilterChip(
                                            selected = uiState.vendorDate == dateVal,
                                            onClick = { onSelectVendorDate(dateVal) },
                                            leadingIcon = {
                                                Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp))
                                            },
                                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(uiState.allMealsWithVendor, key = { it.meal.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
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
                                        Text(item.meal.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${item.vendor.name} (${item.vendor.townOrCity}) • BZ$${"%.2f".format(item.meal.priceBzd)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Special", style = MaterialTheme.typography.labelSmall)
                                        Spacer(Modifier.width(6.dp))
                                        Switch(
                                            checked = item.isDailySpecial,
                                            onCheckedChange = { checked ->
                                                onUpdateAvailability(item.meal.id, item.effectiveAvailability, checked)
                                            }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AvailabilityStatus.entries.forEach { status ->
                                        val selected = item.effectiveAvailability == status
                                        val activeColor = when (status) {
                                            AvailabilityStatus.AVAILABLE_TODAY -> ReefSuccess
                                            AvailabilityStatus.ONLY_WEEKENDS -> ReefWarning
                                            AvailabilityStatus.SOLD_OUT -> ReefError
                                        }
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onUpdateAvailability(item.meal.id, status, item.isDailySpecial) },
                                            modifier = Modifier.testTag("avail_${item.meal.id}_${status.name.lowercase()}"),
                                            label = { Text(status.label, style = MaterialTheme.typography.labelSmall) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = activeColor.copy(alpha = 0.16f),
                                                selectedLabelColor = activeColor
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            PlatformSection.SUPPLIER_HUB -> {
                var supplierName by remember { mutableStateOf("") }
                var productName by remember { mutableStateOf("") }
                var selectedCategory by remember { mutableStateOf(SupplierCategory.SEASONINGS) }
                var selectedDistrict by remember { mutableStateOf("Toledo District") }
                var unitLabel by remember { mutableStateOf("5 lb Pack") }
                var priceInput by remember { mutableStateOf("18.00") }
                var contactNote by remember { mutableStateOf("") }
                var filterCategory by remember { mutableStateOf<SupplierCategory?>(null) }

                val districts = remember {
                    listOf(
                        "Toledo District",
                        "Belize District",
                        "Stann Creek District",
                        "Cayo District",
                        "Orange Walk District",
                        "Corozal District"
                    )
                }

                val displayedSuppliers = remember(uiState.supplierProducts, filterCategory) {
                    if (filterCategory == null) {
                        uiState.supplierProducts
                    } else {
                        uiState.supplierProducts.filter { it.category == filterCategory?.name }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Revenue & Freemium Strategy Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.TrendingUp,
                                            contentDescription = null,
                                            tint = GarifunaFlagYellow,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Belize Supplier Portal • Free to Paid Revenue",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "Upload food, seasonings & vegetables free — upgrade anytime to boost district visibility.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                SupplierPlanTier.entries.forEach { tier ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(tier.label, style = MaterialTheme.typography.labelLarge)
                                                Text(
                                                    text = tier.recommendationNote,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Surface(
                                                color = if (tier == SupplierPlanTier.FREE_STARTER) {
                                                    ReefSuccess.copy(alpha = 0.14f)
                                                } else {
                                                    GarifunaFlagYellow.copy(alpha = 0.35f)
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = tier.priceLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (tier == SupplierPlanTier.FREE_STARTER) ReefSuccess else GarifunaFlagBlack,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Free Supplier Product Upload Form
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.AddBusiness, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("Upload Product Free (Food, Seasonings, Veggies)", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = supplierName,
                                    onValueChange = { supplierName = it },
                                    label = { Text("Farm / Supplier Business Name") },
                                    placeholder = { Text("e.g., Toledo Fresh Farms PG") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("supplier_name_input")
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = productName,
                                    onValueChange = { productName = it },
                                    label = { Text("Product Name (Food, Seasoning, or Veggies)") },
                                    placeholder = { Text("e.g., Red Recado Paste & Habanero Crate") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("supplier_product_input")
                                )
                                Spacer(Modifier.height(10.dp))

                                Text("Product Category", style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(4.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SupplierCategory.entries.forEach { cat ->
                                        FilterChip(
                                            selected = selectedCategory == cat,
                                            onClick = { selectedCategory = cat },
                                            label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                Text("Belize District", style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(4.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    districts.forEach { dist ->
                                        FilterChip(
                                            selected = selectedDistrict == dist,
                                            onClick = { selectedDistrict = dist },
                                            label = { Text(dist.removeSuffix(" District"), style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = unitLabel,
                                        onValueChange = { unitLabel = it },
                                        label = { Text("Pack / Unit") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = priceInput,
                                        onValueChange = { priceInput = it },
                                        label = { Text("Price (BZD)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = contactNote,
                                    onValueChange = { contactNote = it },
                                    label = { Text("WhatsApp / Delivery Note") },
                                    placeholder = { Text("e.g., WhatsApp +501-615-0022 • PG Town drop-off") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        val parsedPrice = priceInput.toDoubleOrNull() ?: 15.0
                                        onSubmitFreeSupplierProduct(
                                            supplierName,
                                            productName,
                                            selectedCategory,
                                            selectedDistrict,
                                            unitLabel,
                                            parsedPrice,
                                            contactNote
                                        )
                                        supplierName = ""
                                        productName = ""
                                        contactNote = ""
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("submit_free_supplier_btn"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Upload Product Free (BZ$0)")
                                }
                            }
                        }
                    }

                    // Live Supplier Marketplace Listings with Boost Recommendations
                    item {
                        Column {
                            Text(
                                text = "Live Supplier Stock (${displayedSuppliers.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = filterCategory == null,
                                    onClick = { filterCategory = null },
                                    label = { Text("All", style = MaterialTheme.typography.labelSmall) }
                                )
                                SupplierCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = filterCategory == cat,
                                        onClick = { filterCategory = cat },
                                        label = { Text(cat.label.substringBefore(" "), style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }

                    items(displayedSuppliers, key = { it.id }) { prod ->
                        val cat = enumValues<SupplierCategory>().firstOrNull { it.name == prod.category } ?: SupplierCategory.FOOD
                        val tier = enumValues<SupplierPlanTier>().firstOrNull { it.name == prod.planTier } ?: SupplierPlanTier.FREE_STARTER
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(
                                width = if (tier != SupplierPlanTier.FREE_STARTER) 1.5.dp else 1.dp,
                                color = if (tier != SupplierPlanTier.FREE_STARTER) GarifunaFlagYellow else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            color = if (tier == SupplierPlanTier.FREE_STARTER) {
                                                MaterialTheme.colorScheme.surfaceContainerLow
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer
                                            },
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "${cat.label} • ${tier.label}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(prod.productName, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${prod.supplierName} • ${prod.district}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${prod.unitLabel} • ${prod.contactNote}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "BZ$${"%.2f".format(prod.priceBzd)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                if (tier == SupplierPlanTier.FREE_STARTER) {
                                    Spacer(Modifier.height(10.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    Icons.Filled.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.tertiary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Recommended: Boost in ${prod.district.removeSuffix(" District")} (BZ$25/wk)",
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                            TextButton(
                                                onClick = { onUpgradeSupplierPlan(prod.id, SupplierPlanTier.FEATURED_BOOST) }
                                            ) {
                                                Text("Boost", style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            PlatformSection.WHATSAPP_BANK -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Bilingual Belizean WhatsApp Demo Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = WhatsAppGreen)
                                    Text("WhatsApp Belize Business Ordering & Menu Bot", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Low-bandwidth multilingual ordering & text-based restaurant menu updates in English, Kriol & Español.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("English", "Kriol", "Español").forEach { lang ->
                                        FilterChip(
                                            selected = uiState.whatsAppLanguage == lang,
                                            onClick = { onSelectWhatsAppLang(lang) },
                                            label = { Text(lang) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                val (userMsg, botMsg) = when (uiState.whatsAppLanguage) {
                                    "Kriol" -> "Wa time! Mi waan wan crunchy conch fritters & fry jacks near mi da Fort George." to
                                        "Big up! Harbour Conch Shack (0.3 mi) gat Conch Fritters (BZ$18.50) ready ina 14 min. Tap fi pay wid Belize Bank!"
                                    "Español" -> "Hola! Busco comida vegana o tamales cerca de Punta Gorda." to
                                        "¡Con gusto! Walagante Bay Kitchen PG tiene Hudut & Cacao Chicken frescos hoy. ¿Entrega o recoger?"
                                    else -> "Hi KainaBites! Find me spicy conch fritters or rice and beans nearby." to
                                        "Found 2 live kitchens within 0.4 mi: Harbour Conch Shack (14 min) & Nerie's Creole Kitchen (BZ$15.00). Reply 1 to order!"
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = "Customer: $userMsg",
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                        Surface(
                                            color = WhatsAppGreen.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = "KainaBites Bot: $botMsg",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        val encoded = Uri.encode(userMsg)
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$encoded"))
                                        runCatching { context.startActivity(intent) }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Launch WhatsApp Order Demo")
                                }
                            }
                        }
                    }

                    // Belize Banking Integration Showcase
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("Belize Banking & Local Settlement", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(Modifier.height(8.dp))
                                BelizeBankMethod.entries.forEach { method ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(method.displayName, style = MaterialTheme.typography.titleSmall)
                                            Text(method.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Icon(
                                            Icons.Filled.Verified,
                                            contentDescription = "Supported",
                                            tint = ReefSuccess,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }

            PlatformSection.SCHEMA_HISTORY -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Extensible Belize Architecture", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "• Geohash Indexing (${uiState.userGeohash}) across all 6 Belize Districts (Belize, Toledo, Stann Creek, Cayo, Orange Walk, Corozal)\n" +
                                        "• Free-to-Paid Supplier Hub for food, seasonings, and produce with Featured Boost (BZ$25/wk) & Partner (BZ$75/mo) monetization\n" +
                                        "• Text / SMS & Web-Link Daily Menu Parser (${uiState.customDailyMealsCount} live uploaded dish(es))\n" +
                                        "• Offline Room SQLite Persistence for preferences, vendor stock, suppliers, and orders",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Persisted Order History (${uiState.orderHistory.size})", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    items(uiState.orderHistory, key = { it.id }) { order ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(order.mealTitle, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${order.vendorName} • ${order.fulfillmentMode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = order.paymentMethod,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "BZ$${"%.2f".format(order.priceBzd)}",
                                    style = MaterialTheme.typography.titleMedium,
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
