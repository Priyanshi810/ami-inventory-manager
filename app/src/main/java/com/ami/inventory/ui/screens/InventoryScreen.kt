package com.ami.inventory.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ami.inventory.data.models.RawMaterial
import com.ami.inventory.data.models.UserRole
import com.ami.inventory.ui.theme.BrandGreen
import com.ami.inventory.ui.theme.BrandGreenContainer
import com.ami.inventory.ui.viewmodel.InventoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    inventoryViewModel: InventoryViewModel,
    userRole: UserRole
) {
    val rawMaterials by inventoryViewModel.rawMaterials.collectAsState()
    val isOperating by inventoryViewModel.isOperating.collectAsState()
    val actionMessage by inventoryViewModel.actionMessage.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedGroupTab by remember { mutableIntStateOf(0) } // 0: All, 1: Liquids & Oils, 2: Packaging, 3: Low Stock
    var selectedCategory by remember { mutableStateOf("All") }
    var materialForStockIn by remember { mutableStateOf<RawMaterial?>(null) }
    var showAddMaterialDialog by remember { mutableStateOf(false) }

    val groupTabs = listOf("All", "Liquids & Oils", "Packaging", "Low Stock")
    val packagingCats = setOf("Bottle", "Bottle Cap", "Box", "Packaging", "Roll")
    val liquidCats = setOf("Raw Material Base", "Fragrance Concentrate", "Ready-Made Liquid")

    val subCategories = remember(selectedGroupTab) {
        when (selectedGroupTab) {
            1 -> listOf("All", "Raw Material Base", "Fragrance Concentrate", "Ready-Made Liquid")
            2 -> listOf("All", "Bottle", "Bottle Cap", "Box", "Packaging", "Roll")
            else -> emptyList()
        }
    }

    val lowStockCount = remember(rawMaterials) { rawMaterials.count { it.isLowStock } }

    val filteredList = rawMaterials.filter { mat ->
        val matchesGroup = when (selectedGroupTab) {
            1 -> mat.category in liquidCats
            2 -> mat.category in packagingCats
            3 -> mat.isLowStock
            else -> true
        }
        val matchesSubCat = selectedCategory == "All" || mat.category.equals(selectedCategory, ignoreCase = true)
        val matchesSearch = mat.name.contains(searchQuery, ignoreCase = true) || mat.category.contains(searchQuery, ignoreCase = true)
        matchesGroup && matchesSubCat && matchesSearch
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Raw Materials",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${filteredList.size} items shown • $lowStockCount low stock",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Segmented Group Tabs
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                groupTabs.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedGroupTab == index,
                        onClick = {
                            selectedGroupTab = index
                            selectedCategory = "All"
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = groupTabs.size),
                        label = {
                            val text = if (index == 3) "Low ($lowStockCount)" else label
                            Text(text, fontSize = 11.sp, maxLines = 1)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search oils, bottles, caps, liquids...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            // Sub-category filter chips when inside Liquids or Packaging
            if (subCategories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subCategories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 12.sp) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            actionMessage?.let { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = msg, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        TextButton(onClick = { inventoryViewModel.clearActionMessage() }) {
                            Text("Dismiss")
                        }
                    }
                }
            }

            if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Science,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No raw materials found", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 84.dp)
                ) {
                    items(filteredList, key = { it.id }) { material ->
                        RawMaterialCard(
                            material = material,
                            onStockInClick = { materialForStockIn = material }
                        )
                    }
                }
            }
        }

        if (userRole == UserRole.ADMIN || userRole == UserRole.INVENTORY) {
            ExtendedFloatingActionButton(
                onClick = { showAddMaterialDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Material") }
            )
        }
    }

    // --- INTERACTIVE MODAL BOTTOM SHEET: STOCK ADJUSTMENT ---
    materialForStockIn?.let { mat ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var qtyText by remember { mutableStateOf("100") }
        var isAddition by remember { mutableStateOf(true) }
        var remarksText by remember { mutableStateOf("Supplier Delivery / Stock adjustment") }

        ModalBottomSheet(
            onDismissRequest = { materialForStockIn = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(mat.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "${mat.category} • Current: ${mat.currentStock} ${mat.unit} (Min: ${mat.minStockThreshold})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isAddition,
                        onClick = { isAddition = true },
                        label = { Text("+ Add Stock") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !isAddition,
                        onClick = { isAddition = false },
                        label = { Text("- Deduct Stock") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick amount chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("50", "100", "500", "1000").forEach { preset ->
                        SuggestionChip(
                            onClick = { qtyText = preset },
                            label = { Text(preset, fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text("Quantity (${mat.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = remarksText,
                    onValueChange = { remarksText = it },
                    label = { Text("Remarks / PO# / Reason") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val qty = qtyText.toDoubleOrNull() ?: 0.0
                        if (qty > 0) {
                            val finalQty = if (isAddition) qty else -qty
                            inventoryViewModel.stockIn(mat.id, finalQty, remarksText)
                            materialForStockIn = null
                        }
                    },
                    enabled = (qtyText.toDoubleOrNull() ?: 0.0) > 0 && !isOperating,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Stock Update", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // --- DIALOG: CREATE RAW MATERIAL ---
    if (showAddMaterialDialog) {
        var name by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("Packaging") }
        var initialStock by remember { mutableStateOf("") }
        var unit by remember { mutableStateOf("pcs") }
        var minThreshold by remember { mutableStateOf("50") }
        var reorderQty by remember { mutableStateOf("200") }
        var leadTimeDays by remember { mutableStateOf("3") }

        AlertDialog(
            onDismissRequest = { showAddMaterialDialog = false },
            title = { Text("Add Raw Material") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Material Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Category (Liquid, Packaging, etc)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = initialStock, onValueChange = { initialStock = it }, label = { Text("Initial Stock") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit (ml, pcs)") }, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = minThreshold, onValueChange = { minThreshold = it }, label = { Text("Min Level") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = leadTimeDays, onValueChange = { leadTimeDays = it }, label = { Text("Lead Time (Days)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            inventoryViewModel.addRawMaterial(
                                RawMaterial(
                                    name = name.trim(),
                                    category = cat.trim(),
                                    currentStock = initialStock.toDoubleOrNull() ?: 0.0,
                                    unit = unit.trim(),
                                    minStockThreshold = minThreshold.toDoubleOrNull() ?: 10.0,
                                    reorderQty = reorderQty.toDoubleOrNull() ?: 50.0,
                                    leadTimeDays = leadTimeDays.toIntOrNull() ?: 3
                                )
                            )
                            showAddMaterialDialog = false
                        }
                    },
                    enabled = name.isNotBlank() && !isOperating
                ) {
                    Text("Save Material")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMaterialDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun RawMaterialCard(
    material: RawMaterial,
    onStockInClick: () -> Unit
) {
    val isLow = material.isLowStock
    val statusColor = if (isLow) MaterialTheme.colorScheme.error else BrandGreen
    val statusBg = if (isLow) MaterialTheme.colorScheme.errorContainer else BrandGreenContainer

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onStockInClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isLow) MaterialTheme.colorScheme.error.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = material.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = material.category,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = "Lead: ${material.leadTimeDays}d",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isLow) "LOW STOCK" else "OK",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val targetRef = (material.minStockThreshold * 2.0).coerceAtLeast(1.0)
            val progress = (material.currentStock / targetRef).toFloat().coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${material.currentStock} ${material.unit}",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor
                    )
                    Text(
                        text = "Min: ${material.minStockThreshold} • Reorder: +${material.reorderQty}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = onStockInClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Update", fontSize = 13.sp)
                }
            }
        }
    }
}
