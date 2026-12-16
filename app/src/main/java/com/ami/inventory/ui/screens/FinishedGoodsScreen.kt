package com.ami.inventory.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ViewAgenda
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
import com.ami.inventory.data.models.FinishedProduct
import com.ami.inventory.data.models.UserRole
import com.ami.inventory.ui.theme.BrandAmber
import com.ami.inventory.ui.theme.BrandAmberContainer
import com.ami.inventory.ui.theme.BrandGreen
import com.ami.inventory.ui.theme.BrandGreenContainer
import com.ami.inventory.ui.theme.InkBlack
import com.ami.inventory.ui.viewmodel.InventoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinishedGoodsScreen(
    inventoryViewModel: InventoryViewModel,
    userRole: UserRole,
    onNavigateToProduce: (String) -> Unit
) {
    val finishedProducts by inventoryViewModel.finishedProducts.collectAsState()
    val isOperating by inventoryViewModel.isOperating.collectAsState()
    val actionMessage by inventoryViewModel.actionMessage.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showLowStockOnly by remember { mutableStateOf(false) }
    var sortAscending by remember { mutableStateOf(true) }
    var sortByStock by remember { mutableStateOf(false) }
    var isGridView by remember { mutableStateOf(false) }
    var selectedProductSheet by remember { mutableStateOf<FinishedProduct?>(null) }

    val categories = listOf(
        "All",
        "Air Freshener (AF)",
        "Air Freshener Refill (AFR)",
        "Car Perfume (CF)",
        "Car Perfume Refill (CFR)"
    )

    val lowStockCount = remember(finishedProducts) { finishedProducts.count { it.currentStock <= 10 } }

    val filteredList = remember(finishedProducts, selectedCategory, showLowStockOnly, searchQuery, sortAscending, sortByStock) {
        val base = finishedProducts.filter {
            (selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true)) &&
                    (!showLowStockOnly || it.currentStock <= 10) &&
                    (it.name.contains(searchQuery, ignoreCase = true) || it.sku.contains(searchQuery, ignoreCase = true))
        }
        when {
            sortByStock && sortAscending -> base.sortedBy { it.currentStock }
            sortByStock && !sortAscending -> base.sortedByDescending { it.currentStock }
            sortAscending -> base.sortedBy { it.name }
            else -> base.sortedByDescending { it.name }
        }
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

            // Search Bar + Grid/List Toggle (Dribbble top style)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search by product or SKU", fontSize = 14.sp) },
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

                Surface(
                    onClick = { isGridView = !isGridView },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    color = Color.White,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isGridView) Icons.Default.ViewAgenda else Icons.Default.GridView,
                            contentDescription = "Toggle View",
                            tint = InkBlack
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Category Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val shortLabel = when (cat) {
                        "Air Freshener (AF)" -> "AF (200ml)"
                        "Air Freshener Refill (AFR)" -> "AF Refill"
                        "Car Perfume (CF)" -> "Car (35ml)"
                        "Car Perfume Refill (CFR)" -> "Car Refill"
                        else -> "All (${finishedProducts.size})"
                    }
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(shortLabel, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkBlack,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        )
                    )
                }
            }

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
                            Icons.Default.Inventory2,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No finished products match your filter.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else if (isGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 78.dp)
                ) {
                    items(filteredList, key = { it.id }) { product ->
                        FinishedProductGridTile(
                            product = product,
                            onClick = { selectedProductSheet = product }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 78.dp)
                ) {
                    items(filteredList, key = { it.id }) { product ->
                        FinishedProductDribbbleCard(
                            product = product,
                            onClick = { selectedProductSheet = product }
                        )
                    }
                }
            }
        }

        // Dribbble-style Bottom Black Action Bar: FILTER | SORT BY
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.94f))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { showLowStockOnly = !showLowStockOnly },
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (showLowStockOnly) BrandGreen else InkBlack,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (showLowStockOnly) "LOW ONLY ($lowStockCount)" else "FILTER: ALL",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = {
                    if (!sortByStock) {
                        sortByStock = true
                        sortAscending = true
                    } else if (sortAscending) {
                        sortAscending = false
                    } else {
                        sortByStock = false
                        sortAscending = true
                    }
                },
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = InkBlack, contentColor = Color.White)
            ) {
                Icon(Icons.Default.SwapVert, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                val sortLabel = when {
                    sortByStock && sortAscending -> "SORT: LOWEST"
                    sortByStock && !sortAscending -> "SORT: HIGHEST"
                    else -> "SORT: A-Z"
                }
                Text(sortLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // --- DRIBBBLE-INSPIRED BLACK HEADER + WHITE BODY MODAL SHEET ---
    selectedProductSheet?.let { prod ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var qtyChangeText by remember { mutableStateOf("10") }
        var isAddition by remember { mutableStateOf(true) }
        var remarksText by remember { mutableStateOf("Manual physical inventory count") }

        val isOut = prod.currentStock <= 0
        val isLow = prod.currentStock in 1..10
        val statusColor = when {
            isOut -> MaterialTheme.colorScheme.error
            isLow -> BrandAmber
            else -> BrandGreen
        }
        val statusBg = when {
            isOut -> MaterialTheme.colorScheme.errorContainer
            isLow -> BrandAmberContainer
            else -> BrandGreenContainer
        }
        val statusText = when {
            isOut -> "OUT OF STOCK"
            isLow -> "LOW STOCK"
            else -> "READY"
        }

        ModalBottomSheet(
            onDismissRequest = { selectedProductSheet = null },
            sheetState = sheetState,
            containerColor = Color.White,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Dark Header (matching Dribbble right screen)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkBlack)
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = prod.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = prod.sku,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Surface(shape = RoundedCornerShape(20.dp), color = statusBg) {
                                Text(
                                    text = statusText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    color = statusColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(shape = RoundedCornerShape(20.dp), color = Color.White) {
                            Text(
                                text = "${prod.currentStock} UNITS",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                color = InkBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Crisp White Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .padding(bottom = 14.dp)
                ) {
                    Text("Adjust Finished Stock", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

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
                        listOf("1", "5", "10", "25", "50").forEach { preset ->
                            SuggestionChip(
                                onClick = { qtyChangeText = preset },
                                label = { Text(preset, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = qtyChangeText,
                            onValueChange = { qtyChangeText = it },
                            label = { Text("Qty") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = remarksText,
                            onValueChange = { remarksText = it },
                            label = { Text("Remarks") },
                            singleLine = true,
                            modifier = Modifier.weight(2f)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Bottom SAVE / ASSEMBLE action pair (Dribbble style)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (userRole != UserRole.INVENTORY) {
                            OutlinedButton(
                                onClick = {
                                    val id = prod.id
                                    selectedProductSheet = null
                                    onNavigateToProduce(id)
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, InkBlack)
                            ) {
                                Icon(Icons.Default.PrecisionManufacturing, contentDescription = null, modifier = Modifier.size(16.dp), tint = InkBlack)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ASSEMBLE", fontWeight = FontWeight.Bold, color = InkBlack, fontSize = 12.sp)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { selectedProductSheet = null },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, InkBlack)
                            ) {
                                Text("CANCEL", fontWeight = FontWeight.Bold, color = InkBlack, fontSize = 12.sp)
                            }
                        }

                        Button(
                            onClick = {
                                val qty = qtyChangeText.toIntOrNull() ?: 0
                                if (qty > 0) {
                                    val finalQty = if (isAddition) qty else -qty
                                    inventoryViewModel.updateFinishedStock(prod.id, finalQty, remarksText)
                                    selectedProductSheet = null
                                }
                            },
                            enabled = (qtyChangeText.toIntOrNull() ?: 0) > 0 && !isOperating,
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
}

@Composable
private fun FinishedProductDribbbleCard(
    product: FinishedProduct,
    onClick: () -> Unit
) {
    val isOut = product.currentStock <= 0
    val isLow = product.currentStock in 1..10
    val statusColor = when {
        isOut -> MaterialTheme.colorScheme.error
        isLow -> BrandAmber
        else -> BrandGreen
    }
    val statusBg = when {
        isOut -> MaterialTheme.colorScheme.errorContainer
        isLow -> BrandAmberContainer
        else -> BrandGreenContainer
    }
    val statusLabel = when {
        isOut -> "OUT OF STOCK"
        isLow -> "LOW STOCK"
        else -> "READY"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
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
                    text = product.name,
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
                text = "${product.sku} • ${product.category}",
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
                        text = statusLabel,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }

                Text(
                    text = "${product.currentStock} units",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
            }
        }
    }
}

@Composable
private fun FinishedProductGridTile(
    product: FinishedProduct,
    onClick: () -> Unit
) {
    val isOut = product.currentStock <= 0
    val isLow = product.currentStock in 1..10
    val statusColor = when {
        isOut -> MaterialTheme.colorScheme.error
        isLow -> BrandAmber
        else -> BrandGreen
    }
    val statusBg = when {
        isOut -> MaterialTheme.colorScheme.errorContainer
        isLow -> BrandAmberContainer
        else -> BrandGreenContainer
    }
    val typeTag = when {
        product.category.contains("AFR") -> "AFR"
        product.category.contains("AF") -> "AF"
        product.category.contains("CFR") -> "CFR"
        product.category.contains("CF") -> "CF"
        else -> "SKU"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = statusBg, shape = RoundedCornerShape(20.dp)) {
                    Text(
                        text = typeTag,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )

            Text(
                text = product.sku,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${product.currentStock} units",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = InkBlack
            )
        }
    }
}
