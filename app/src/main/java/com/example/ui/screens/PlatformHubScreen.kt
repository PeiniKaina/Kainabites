package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.SeedCatalog
import com.example.data.local.ListingReportEntity
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.SupplierProductEntity
import com.example.data.model.AvailabilityStatus
import com.example.data.model.BelizeBankMethod
import com.example.data.model.SupplierCategory
import com.example.data.model.SupplierPlanTier
import com.example.ui.KainaUiState
import com.example.ui.PlatformSection
import com.example.ui.theme.GarifunaFlagYellow
import com.example.ui.theme.ReefError
import com.example.ui.theme.ReefSuccess
import com.example.ui.theme.ReefWarning
import com.example.ui.theme.TabularPriceStyle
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
    onRequestSupplierQuote: (SupplierProductEntity) -> Unit,
    onAdvanceOrderStatus: (OrderHistoryEntity) -> Unit,
    onResolveListingReport: (ListingReportEntity) -> Unit,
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
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 0.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 10.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text("Kitchens & Partners Hub", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "Manage daily menus, free supplier listings, and Belize payments",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    // Scrollable Pill Tab Bar (prevents label crowding on 360dp screens)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(PlatformSection.entries) { section ->
                            val selected = activeSection == section
                            val icon = when (section) {
                                PlatformSection.VENDOR_CMS -> Icons.Filled.RestaurantMenu
                                PlatformSection.SUPPLIER_HUB -> Icons.Filled.Storefront
                                PlatformSection.WHATSAPP_BANK -> Icons.Filled.AccountBalance
                                PlatformSection.SCHEMA_HISTORY -> Icons.Filled.History
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSection(section) },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("platform_tab_${section.name.lowercase()}"),
                                shape = RoundedCornerShape(999.dp),
                                leadingIcon = {
                                    Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = {
                                    Text(
                                        text = if (section == PlatformSection.SCHEMA_HISTORY) "Orders" else section.label,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        when (activeSection) {
            PlatformSection.VENDOR_CMS -> {
                var selectedVendorId by remember { mutableStateOf("v_pg_walagante") }
                var menuTextInput by remember {
                    mutableStateOf("Toledo Coconut Snapper Stew - BZ$22 [SPECIAL]\nHot Fry Jacks & Beans - BZ$11\nCassava Cake Slice - BZ$8")
                }
                var menuUrlInput by remember { mutableStateOf("") }
                var showUploadForm by remember { mutableStateOf(true) }
                var showWebImport by remember { mutableStateOf(false) }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 1.5.dp,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable { showUploadForm = !showUploadForm }
                                        .padding(16.dp),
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
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.CloudUpload,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                        Column {
                                            Text("Daily Menu Upload", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                text = "Paste text or import from a web link",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (showUploadForm) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = "Toggle menu upload"
                                    )
                                }

                                AnimatedVisibility(visible = showUploadForm) {
                                    Column(
                                        modifier = Modifier
                                            .padding(horizontal = 16.dp)
                                            .padding(bottom = 16.dp)
                                    ) {
                                        Text("Select Kitchen", style = MaterialTheme.typography.labelLarge)
                                        Spacer(Modifier.height(6.dp))
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(SeedCatalog.vendors.take(6), key = { it.id }) { vendor ->
                                                FilterChip(
                                                    selected = selectedVendorId == vendor.id,
                                                    onClick = { selectedVendorId = vendor.id },
                                                    shape = RoundedCornerShape(999.dp),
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
                                            label = { Text("Today's Dishes (one per line)") },
                                            placeholder = { Text("Dish Name - BZ$15 [SPECIAL]") },
                                            minLines = 3,
                                            maxLines = 5,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("text_menu_upload_input")
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = { onPublishDailyMenuText(selectedVendorId, menuTextInput) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .testTag("publish_text_menu_btn"),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text("Publish Menu")
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    menuTextInput = "PG Lobster Hudut - BZ$26 [SPECIAL]\nStew Chicken Rice & Beans - BZ$15\nSpicy Conch Fritters - BZ$18"
                                                },
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text("Sample")
                                            }
                                        }

                                        Spacer(Modifier.height(6.dp))
                                        TextButton(
                                            onClick = { showWebImport = !showWebImport },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (showWebImport) "Hide web link import" else "Import from a web link instead")
                                        }

                                        AnimatedVisibility(visible = showWebImport) {
                                            Column {
                                                OutlinedTextField(
                                                    value = menuUrlInput,
                                                    onValueChange = { menuUrlInput = it },
                                                    label = { Text("Menu Text URL") },
                                                    placeholder = { Text("https://example.com/daily-menu.txt") },
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Spacer(Modifier.height(8.dp))
                                                OutlinedButton(
                                                    onClick = { onImportDailyMenuUrl(selectedVendorId, menuUrlInput) },
                                                    enabled = !uiState.isImportingMenuUrl && menuUrlInput.isNotBlank(),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .defaultMinSize(minHeight = 48.dp),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    if (uiState.isImportingMenuUrl) {
                                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                        Spacer(Modifier.width(8.dp))
                                                    }
                                                    Text("Fetch & Publish URL")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Live Availability Header
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Inventory,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Live Kitchen Stock (${uiState.allMealsWithVendor.size})",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Mark dishes Sold Out to hide them from Discover & Map immediately.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(dateOptions) { (label, dateVal) ->
                                        FilterChip(
                                            selected = uiState.vendorDate == dateVal,
                                            onClick = { onSelectVendorDate(dateVal) },
                                            shape = RoundedCornerShape(999.dp),
                                            leadingIcon = {
                                                Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp))
                                            },
                                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        val activeMeals = uiState.allMealsWithVendor
                                            .filter { it.vendor.id == selectedVendorId && it.effectiveAvailability != AvailabilityStatus.SOLD_OUT }
                                        val vendor = SeedCatalog.vendors.find { it.id == selectedVendorId }
                                        val promoText = buildString {
                                            append("What's cooking today at ${vendor?.name ?: "our kitchen"}? Check KainaBites!\n")
                                            append("Location: ${vendor?.townOrCity ?: "Belize"}\n\n")
                                            activeMeals.take(6).forEach { dish ->
                                                val specialTag = if (dish.isDailySpecial) " [TODAY'S SPECIAL]" else ""
                                                append("• ${dish.meal.title} — BZ$${"%.2f".format(dish.meal.priceBzd)}$specialTag\n")
                                            }
                                            append("\nFind us on KainaBites.")
                                        }
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, promoText)
                                        }
                                        runCatching {
                                            context.startActivity(Intent.createChooser(intent, "Share Today's Menu"))
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("share_vendor_menu_btn"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Share Today's Menu Card", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    items(uiState.allMealsWithVendor, key = { it.meal.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 1.dp,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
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
                                            shape = RoundedCornerShape(999.dp),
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
                var showAddForm by remember { mutableStateOf(false) }
                var showPricingTiers by remember { mutableStateOf(false) }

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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 1.5.dp,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable { showAddForm = !showAddForm }
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.AddBusiness, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column {
                                            Text("List Farm & Spice Products Free", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                text = "Tap to add produce, food, or seasonings (BZ$0)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (showAddForm) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = "Toggle supplier form"
                                    )
                                }

                                AnimatedVisibility(visible = showAddForm) {
                                    Column(
                                        modifier = Modifier
                                            .padding(horizontal = 16.dp)
                                            .padding(bottom = 16.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = supplierName,
                                            onValueChange = { supplierName = it },
                                            label = { Text("Business Name") },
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
                                            label = { Text("Product Name") },
                                            placeholder = { Text("e.g., Red Recado Paste & Habanero Crate") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("supplier_product_input")
                                        )
                                        Spacer(Modifier.height(10.dp))

                                        Text("Category", style = MaterialTheme.typography.labelLarge)
                                        Spacer(Modifier.height(4.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            SupplierCategory.entries.forEach { cat ->
                                                FilterChip(
                                                    selected = selectedCategory == cat,
                                                    onClick = { selectedCategory = cat },
                                                    shape = RoundedCornerShape(999.dp),
                                                    label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) }
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(10.dp))
                                        Text("District", style = MaterialTheme.typography.labelLarge)
                                        Spacer(Modifier.height(4.dp))
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(districts) { dist ->
                                                FilterChip(
                                                    selected = selectedDistrict == dist,
                                                    onClick = { selectedDistrict = dist },
                                                    shape = RoundedCornerShape(999.dp),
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
                                            label = { Text("WhatsApp / Drop-off Note") },
                                            placeholder = { Text("e.g., WhatsApp +501-615-0022") },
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
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("submit_free_supplier_btn"),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Text("Publish Free Listing (BZ$0)")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable { showPricingTiers = !showPricingTiers }
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = "Supplier Boost Plans (Free to Paid)",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    Icon(
                                        imageVector = if (showPricingTiers) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = "Toggle supplier pricing"
                                    )
                                }

                                AnimatedVisibility(visible = showPricingTiers) {
                                    Column(
                                        modifier = Modifier
                                            .padding(horizontal = 14.dp)
                                            .padding(bottom = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        SupplierPlanTier.entries.forEach { tier ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                                    Text(
                                                        text = tier.priceLabel,
                                                        style = TabularPriceStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                                                        color = if (tier == SupplierPlanTier.FREE_STARTER) ReefSuccess else MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column {
                            Text(
                                text = "Supplier Directory (${displayedSuppliers.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = filterCategory == null,
                                        onClick = { filterCategory = null },
                                        shape = RoundedCornerShape(999.dp),
                                        label = { Text("All", style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                                items(SupplierCategory.entries) { cat ->
                                    FilterChip(
                                        selected = filterCategory == cat,
                                        onClick = { filterCategory = cat },
                                        shape = RoundedCornerShape(999.dp),
                                        label = { Text(cat.label.substringBefore(" "), style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }

                    items(displayedSuppliers, key = { it.id }) { prod ->
                        val cat = enumValues<SupplierCategory>().firstOrNull { it.name == prod.category } ?: SupplierCategory.FOOD
                        val tier = enumValues<SupplierPlanTier>().firstOrNull { it.name == prod.planTier } ?: SupplierPlanTier.FREE_STARTER
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 1.dp,
                            border = BorderStroke(
                                width = if (tier != SupplierPlanTier.FREE_STARTER) 1.5.dp else 0.5.dp,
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
                                        Text(
                                            text = "${cat.label} • ${tier.label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(prod.productName, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${prod.supplierName} • ${prod.district}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (prod.contactNote.isNotBlank()) {
                                            Text(
                                                text = "${prod.unitLabel} • ${prod.contactNote}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "BZ$${"%.2f".format(prod.priceBzd)}",
                                        style = TabularPriceStyle,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (tier == SupplierPlanTier.FREE_STARTER) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Pin top in ${prod.district.removeSuffix(" District")} (BZ$25/wk)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "Priority ${prod.district.removeSuffix(" District")} placement",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ReefSuccess,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (tier == SupplierPlanTier.FREE_STARTER) {
                                            TextButton(
                                                onClick = { onUpgradeSupplierPlan(prod.id, SupplierPlanTier.FEATURED_BOOST) },
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                            ) {
                                                Text("Boost", style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = { onRequestSupplierQuote(prod) },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Quote", style = MaterialTheme.typography.labelMedium)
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
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 1.5.dp,
                            border = BorderStroke(0.5.dp, WhatsAppGreen.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = WhatsAppGreen)
                                    Text("WhatsApp Ordering Bot", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Low-bandwidth ordering in English, Kriol, and Español.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("English", "Kriol", "Español").forEach { lang ->
                                        FilterChip(
                                            selected = uiState.whatsAppLanguage == lang,
                                            onClick = { onSelectWhatsAppLang(lang) },
                                            shape = RoundedCornerShape(999.dp),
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
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Open in WhatsApp")
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 1.dp,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("Supported Belize Payment Methods", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(Modifier.height(8.dp))
                                BelizeBankMethod.entries.forEach { method ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Order History (${uiState.orderHistory.size})", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    if (uiState.orderHistory.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Text(
                                    text = "No orders placed yet. Tap any dish in Discover to order.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(uiState.orderHistory, key = { it.id }) { order ->
                            val (statusLabel, statusColor) = when (order.status) {
                                "DELIVERED" -> "Delivered" to ReefSuccess
                                "READY_FOR_PICKUP_OR_EN_ROUTE" -> "Ready / En Route" to MaterialTheme.colorScheme.primary
                                else -> "Preparing" to ReefWarning
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                shadowElevation = 1.dp,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (order.quantity > 1) "${order.quantity}x ${order.mealTitle}" else order.mealTitle,
                                                style = MaterialTheme.typography.titleSmall
                                            )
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
                                            style = TabularPriceStyle,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = statusColor.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = statusLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = statusColor,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        TextButton(
                                            onClick = { onAdvanceOrderStatus(order) },
                                            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                                        ) {
                                            Text("Update Status", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        val openCount = uiState.listingReports.count { it.status == "OPEN" }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "Listing Self-Fix Queue ($openCount open)",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    if (uiState.listingReports.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Text(
                                    text = "No listing issue reports yet. Diners can flag wrong hours, prices, or sold-out dishes right from any dish card.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(uiState.listingReports, key = { "rep_${it.id}" }) { report ->
                            val isResolved = report.status == "RESOLVED"
                            Surface(
                                shape = RoundedCornerShape(14.dp),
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${report.issueType} • ${report.mealTitle}",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = if (report.note.isNotBlank()) "${report.vendorName} • ${report.note}" else report.vendorName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Surface(
                                            color = (if (isResolved) ReefSuccess else ReefError).copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = if (isResolved) "Fixed" else "Needs Review",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isResolved) ReefSuccess else ReefError,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    if (!isResolved) {
                                        Spacer(Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = { onResolveListingReport(report) },
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("resolve_report_${report.id}"),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Mark Fixed", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Coverage & Offline Sync", style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "• Covers all 6 Belize Districts (Belize, Toledo, Stann Creek, Cayo, Orange Walk, Corozal)\n" +
                                        "• ${uiState.customDailyMealsCount} live uploaded dish(es) synced locally\n" +
                                        "• Offline storage enabled for preferences, vendor stock, suppliers, orders, and self-fix listing reports",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
