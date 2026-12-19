package com.ami.inventory.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ami.inventory.data.models.RawMaterial
import com.ami.inventory.data.models.UserRole
import com.ami.inventory.ui.theme.BrandGreen
import com.ami.inventory.ui.theme.BrandGreenContainer
import com.ami.inventory.ui.theme.InkBlack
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
    var showBulkMaterialStockSheet by remember { mutableStateOf(false) }

    val groupTabs = listOf("All", "Liquids", "Packaging", "Low")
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search materials...", fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = InkBlack,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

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
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = InkBlack,
                            activeContentColor = Color.White,
                            inactiveContainerColor = Color.White,
                            inactiveContentColor = InkBlack
                        ),
                        label = {
                            val text = if (index == 3) "Low ($lowStockCount)" else label
                            Text(text, fontSize = 11.sp, maxLines = 1, fontWeight = FontWeight.SemiBold)
                        }
                    )
                }
            }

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
                            label = { Text(cat, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = InkBlack,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            actionMessage?.let { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandGreenContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = msg, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), color = Color(0xFF14532D))
                        TextButton(onClick = { inventoryViewModel.clearActionMessage() }) {
                            Text("Dismiss", color = Color(0xFF14532D), fontWeight = FontWeight.Bold)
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

        // Dribbble-style Bottom Black Action Bar: ADD STOCK | NEW MATERIAL
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.94f))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (rawMaterials.isNotEmpty()) {
                Button(
                    onClick = { showBulkMaterialStockSheet = true },
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InkBlack, contentColor = Color.White)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ADD STOCK", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            if (userRole == UserRole.ADMIN || userRole == UserRole.INVENTORY) {
                OutlinedButton(
                    onClick = { showAddMaterialDialog = true },
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, InkBlack)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = InkBlack)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("NEW MATERIAL", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = InkBlack)
                }
            }
        }
    }

    // --- DRIBBBLE BLACK-HEADER MODAL BOTTOM SHEET: STOCK ADJUSTMENT ---
    materialForStockIn?.let { mat ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var qtyText by remember { mutableStateOf("100") }
        var isAddition by remember { mutableStateOf(true) }
        var remarksText by remember { mutableStateOf("Supplier Delivery / Stock adjustment") }

        val isLow = mat.isLowStock
        val statusColor = if (isLow) MaterialTheme.colorScheme.error else BrandGreen
        val statusBg = if (isLow) MaterialTheme.colorScheme.errorContainer else BrandGreenContainer

        ModalBottomSheet(
            onDismissRequest = { materialForStockIn = null },
            sheetState = sheetState,
            containerColor = Color.White,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkBlack)
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Text(mat.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(20.dp), color = Color.White.copy(alpha = 0.16f)) {
                                Text(
                                    text = mat.category,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Surface(shape = RoundedCornerShape(20.dp), color = statusBg) {
                                Text(
                                    text = if (isLow) "LOW STOCK" else "OK",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    color = statusColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(shape = RoundedCornerShape(20.dp), color = Color.White) {
                            Text(
                                text = "${mat.currentStock} ${mat.unit}",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                color = InkBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .padding(bottom = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = isAddition,
                            onClick = { isAddition = true },
                            label = { Text("+ Add Stock") },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = InkBlack,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = !isAddition,
                            onClick = { isAddition = false },
                            label = { Text("- Deduct Stock") },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = InkBlack,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { materialForStockIn = null },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, InkBlack)
                        ) {
                            Text("CANCEL", fontWeight = FontWeight.Bold, color = InkBlack, fontSize = 12.sp)
                        }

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
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InkBlack, contentColor = Color.White)
                        ) {
                            Text("SAVE STOCK", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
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
            containerColor = Color.White,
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
                    enabled = name.isNotBlank() && !isOperating,
                    colors = ButtonDefaults.buttonColors(containerColor = InkBlack, contentColor = Color.White)
                ) {
                    Text("Save Material")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMaterialDialog = false }) {
                    Text("Cancel", color = InkBlack)
                }
            }
        )
    }

    // --- MULTI-MATERIAL ADD STOCK SHEET ---
    if (showBulkMaterialStockSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var bulkSearch by remember { mutableStateOf("") }
        var bulkCat by remember { mutableStateOf("All") }
        val qtyMap = remember { mutableStateMapOf<String, String>() }

        val sheetCats = listOf(
            "All",
            "Raw Material Base",
            "Fragrance Concentrate",
            "Ready-Made Liquid",
            "Bottle",
            "Bottle Cap",
            "Box",
            "Packaging",
            "Roll"
        )

        val sheetMaterials = remember(rawMaterials, bulkCat, bulkSearch) {
            rawMaterials.filter {
                (bulkCat == "All" || it.category.equals(bulkCat, ignoreCase = true)) &&
                        (it.name.contains(bulkSearch, ignoreCase = true) || it.category.contains(bulkSearch, ignoreCase = true))
            }
        }

        val pendingUpdates = remember(qtyMap.toMap(), rawMaterials) {
            rawMaterials.mapNotNull { mat ->
                val q = qtyMap[mat.id]?.toDoubleOrNull() ?: 0.0
                if (q != 0.0) mat to q else null
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showBulkMaterialStockSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkBlack)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Add Raw Material Stock",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (pendingUpdates.isNotEmpty()) BrandGreen else Color.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "${pendingUpdates.size} items",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enter received quantity per material and save all together.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    OutlinedTextField(
                        value = bulkSearch,
                        onValueChange = { bulkSearch = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search materials...", fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (bulkSearch.isNotEmpty()) {
                                IconButton(onClick = { bulkSearch = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sheetCats.forEach { cat ->
                            FilterChip(
                                selected = bulkCat == cat,
                                onClick = { bulkCat = cat },
                                label = { Text(cat, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = InkBlack,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    items(sheetMaterials, key = { it.id }) { mat ->
                        val qtyStr = qtyMap[mat.id] ?: ""
                        val qtyVal = qtyStr.toDoubleOrNull() ?: 0.0
                        val hasChange = qtyVal != 0.0

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (hasChange) BrandGreen else MaterialTheme.colorScheme.outline
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (hasChange) BrandGreenContainer.copy(alpha = 0.25f) else Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mat.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${mat.category} • Now: ${mat.currentStock} ${mat.unit}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val step = if (mat.unit.equals("ml", ignoreCase = true)) 100.0 else 10.0
                                    FilledIconButton(
                                        onClick = {
                                            val next = qtyVal - step
                                            qtyMap[mat.id] = if (next == 0.0) "" else next.toInt().toString()
                                        },
                                        modifier = Modifier.size(32.dp),
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = Color(0xFFF3F4F6),
                                            contentColor = InkBlack
                                        )
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                    }

                                    OutlinedTextField(
                                        value = qtyStr,
                                        onValueChange = { input ->
                                            if (input.isEmpty() || input == "-" || input.toDoubleOrNull() != null) {
                                                qtyMap[mat.id] = input
                                            }
                                        },
                                        placeholder = { Text("0", fontSize = 13.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.width(70.dp),
                                        textStyle = LocalTextStyle.current.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    )

                                    FilledIconButton(
                                        onClick = {
                                            val next = qtyVal + step
                                            qtyMap[mat.id] = if (next == 0.0) "" else next.toInt().toString()
                                        },
                                        modifier = Modifier.size(32.dp),
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = InkBlack,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showBulkMaterialStockSheet = false },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, InkBlack)
                    ) {
                        Text("CANCEL", fontWeight = FontWeight.Bold, color = InkBlack, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            if (pendingUpdates.isNotEmpty()) {
                                inventoryViewModel.bulkStockIn(
                                    updates = pendingUpdates,
                                    remarks = "Multi-material stock receipt"
                                )
                                showBulkMaterialStockSheet = false
                            }
                        },
                        enabled = pendingUpdates.isNotEmpty() && !isOperating,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InkBlack, contentColor = Color.White)
                    ) {
                        Text(
                            text = if (pendingUpdates.isEmpty()) "ENTER QTY" else "SAVE (${pendingUpdates.size} ITEMS)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = material.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "${material.category} • Min: ${material.minStockThreshold} ${material.unit} • Lead: ${material.leadTimeDays}d",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = statusBg, shape = RoundedCornerShape(20.dp)) {
                    Text(
                        text = if (isLow) "LOW STOCK" else "IN STOCK",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${material.currentStock} ${material.unit}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
            }
        }
    }
}
