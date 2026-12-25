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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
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
import com.ami.inventory.data.models.OrderItem
import com.ami.inventory.data.models.SalesOrder
import com.ami.inventory.data.models.UserRole
import com.ami.inventory.ui.theme.BrandGreen
import com.ami.inventory.ui.theme.BrandGreenContainer
import com.ami.inventory.ui.theme.InkBlack
import com.ami.inventory.ui.viewmodel.InventoryViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    inventoryViewModel: InventoryViewModel,
    userRole: UserRole
) {
    val finishedProducts by inventoryViewModel.finishedProducts.collectAsState()
    val salesOrders by inventoryViewModel.salesOrders.collectAsState()
    val isOperating by inventoryViewModel.isOperating.collectAsState()
    val actionMessage by inventoryViewModel.actionMessage.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Create Order, 1: Recent Orders
    var selectedOrderForDetail by remember { mutableStateOf<SalesOrder?>(null) }

    // Create Order State
    var orderNumber by remember { mutableStateOf("Order 1") }
    var hasEditedOrderNumber by remember { mutableStateOf(false) }
    var customerName by remember { mutableStateOf("") }

    LaunchedEffect(salesOrders) {
        if (!hasEditedOrderNumber) {
            orderNumber = computeNextOrderNumber(salesOrders)
        }
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val qtyMap = remember { mutableStateMapOf<String, String>() }

    // Recent Orders Search
    var historySearch by remember { mutableStateOf("") }

    val categories = listOf(
        "All",
        "Air Freshener (AF)",
        "Air Freshener Refill (AFR)",
        "Car Perfume (CF)",
        "Car Perfume Refill (CFR)"
    )
    val sdf = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    val filteredProducts = remember(finishedProducts, selectedCategory, searchQuery) {
        finishedProducts.filter {
            (selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true)) &&
                    (it.shortDisplayName.contains(searchQuery, ignoreCase = true) ||
                            it.sku.contains(searchQuery, ignoreCase = true))
        }
    }

    val cartItems = remember(qtyMap.toMap(), finishedProducts) {
        finishedProducts.mapNotNull { prod ->
            val q = qtyMap[prod.id]?.toIntOrNull() ?: 0
            if (q > 0) {
                OrderItem(
                    finishedProductId = prod.id,
                    finishedProductName = prod.shortDisplayName,
                    quantity = q
                )
            } else null
        }
    }
    val totalCartUnits = cartItems.sumOf { it.quantity }

    val filteredOrders = remember(salesOrders, historySearch) {
        salesOrders.filter {
            historySearch.isBlank() ||
                    it.orderNumber.contains(historySearch, ignoreCase = true) ||
                    it.customerName.contains(historySearch, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Top Segmented Tab Switcher
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = InkBlack,
                    activeContentColor = Color.White,
                    inactiveContainerColor = Color.White,
                    inactiveContentColor = InkBlack
                ),
                label = { Text("Create Order", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            )
            SegmentedButton(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = InkBlack,
                    activeContentColor = Color.White,
                    inactiveContainerColor = Color.White,
                    inactiveContentColor = InkBlack
                ),
                label = { Text("Recent Orders (${salesOrders.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            )
        }

        // Action Message Banner
        actionMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            val isErr = msg.contains("Insufficient") || msg.contains("Error") || msg.contains("Failed")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isErr) MaterialTheme.colorScheme.errorContainer else BrandGreenContainer
                )
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isErr) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (isErr) MaterialTheme.colorScheme.error else BrandGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                        color = if (isErr) MaterialTheme.colorScheme.error else Color(0xFF14532D)
                    )
                    TextButton(onClick = { inventoryViewModel.clearActionMessage() }) {
                        Text("OK", fontWeight = FontWeight.Bold, color = InkBlack)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedTab == 0) {
            // ==========================
            // TAB 1: CREATE ORDER
            // ==========================
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Order & Customer Card
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = orderNumber,
                            onValueChange = {
                                orderNumber = it
                                hasEditedOrderNumber = true
                            },
                            label = { Text("Order #", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Customer / Store", fontSize = 12.sp) },
                            modifier = Modifier.weight(1.3f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Fragrance Search
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Search fragrance...",
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Category Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            val shortLabel = when (cat) {
                                "Air Freshener (AF)" -> "AF"
                                "Air Freshener Refill (AFR)" -> "AFR"
                                "Car Perfume (CF)" -> "CF"
                                "Car Perfume Refill (CFR)" -> "CFR"
                                else -> "All"
                            }
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(shortLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = InkBlack,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White
                                )
                            )
                        }
                    }

                    // Multi-Product List with +/-/Qty
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 92.dp)
                    ) {
                        items(filteredProducts, key = { it.id }) { prod ->
                            val qtyStr = qtyMap[prod.id] ?: ""
                            val qtyVal = qtyStr.toIntOrNull() ?: 0
                            val inCart = qtyVal > 0

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (inCart) BrandGreen else MaterialTheme.colorScheme.outline
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (inCart) BrandGreenContainer.copy(alpha = 0.22f) else Color.White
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
                                            text = prod.shortDisplayName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${prod.sku} • Stock: ${prod.currentStock} u",
                                            fontSize = 11.sp,
                                            color = if (prod.currentStock > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        FilledIconButton(
                                            onClick = {
                                                val next = (qtyVal - 1).coerceAtLeast(0)
                                                qtyMap[prod.id] = if (next == 0) "" else next.toString()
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
                                                if (input.isEmpty() || (input.toIntOrNull() != null && input.toInt() >= 0)) {
                                                    qtyMap[prod.id] = input
                                                }
                                            },
                                            placeholder = { Text("0", fontSize = 13.sp) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.width(60.dp),
                                            textStyle = LocalTextStyle.current.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        )

                                        FilledIconButton(
                                            onClick = {
                                                val next = qtyVal + 1
                                                qtyMap[prod.id] = next.toString()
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
                }

                // Bottom Sticky Cart & Dispatch Bar
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 6.dp
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${cartItems.size} SKUs • $totalCartUnits units",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = InkBlack
                                )
                                Text(
                                    text = if (cartItems.isEmpty()) "Enter quantities above" else "Ready to dispatch",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = {
                                    inventoryViewModel.fulfillSalesOrder(
                                        orderNumber = orderNumber.trim(),
                                        customerName = if (customerName.isNotBlank()) customerName.trim() else "Customer",
                                        items = cartItems
                                    ) { success, _ ->
                                        if (success) {
                                            qtyMap.clear()
                                            hasEditedOrderNumber = false
                                            orderNumber = computeNextOrderNumber(salesOrders, justCreatedOrderNumber = orderNumber.trim())
                                            customerName = ""
                                        }
                                    }
                                },
                                enabled = cartItems.isNotEmpty() && !isOperating,
                                modifier = Modifier.height(46.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = InkBlack, contentColor = Color.White)
                            ) {
                                if (isOperating) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("DISPATCH", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // ==========================
            // TAB 2: RECENT ORDERS
            // ==========================
            OutlinedTextField(
                value = historySearch,
                onValueChange = { historySearch = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search order # or customer...", fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (historySearch.isNotEmpty()) {
                        IconButton(onClick = { historySearch = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredOrders.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.LocalShipping,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No customer orders dispatched yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        val totalQty = order.items.sumOf { it.quantity }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { selectedOrderForDetail = order },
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
                                    Text(order.orderNumber, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkBlack)
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${order.customerName} • ${sdf.format(Date(order.timestamp))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                val isCancelled = order.status == "CANCELLED"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = if (isCancelled) MaterialTheme.colorScheme.errorContainer else BrandGreenContainer,
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text(
                                            text = if (isCancelled) "CANCELLED" else "DISPATCHED",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCancelled) MaterialTheme.colorScheme.error else BrandGreen
                                        )
                                    }
                                    Text(
                                        text = "${order.items.size} SKUs • $totalQty units",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = InkBlack
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- ORDER RECEIPT DETAIL SHEET ---
    selectedOrderForDetail?.let { order ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val totalQty = order.items.sumOf { it.quantity }

        ModalBottomSheet(
            onDismissRequest = { selectedOrderForDetail = null },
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
                    Text(order.orderNumber, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${order.customerName} • ${sdf.format(Date(order.timestamp))}",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Surface(shape = RoundedCornerShape(20.dp), color = BrandGreenContainer) {
                            Text(
                                text = "$totalQty UNITS",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = BrandGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .padding(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    order.items.forEach { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.finishedProductName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                Text("${item.quantity} units", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkBlack)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    var showCancelConfirm by remember { mutableStateOf(false) }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (order.status != "CANCELLED") {
                            OutlinedButton(
                                onClick = { showCancelConfirm = true },
                                enabled = !isOperating,
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                            ) {
                                Text(
                                    text = "CANCEL ORDER",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        Button(
                            onClick = { selectedOrderForDetail = null },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InkBlack, contentColor = Color.White)
                        ) {
                            Text("CLOSE", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    if (showCancelConfirm) {
                        AlertDialog(
                            onDismissRequest = { showCancelConfirm = false },
                            containerColor = Color.White,
                            title = { Text("Cancel ${order.orderNumber}?") },
                            text = {
                                Text("This will mark the order as CANCELLED and add all $totalQty units back to Finished Goods stock.")
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        showCancelConfirm = false
                                        inventoryViewModel.cancelSalesOrder(order.id) { success, _ ->
                                            if (success) {
                                                selectedOrderForDetail = null
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text("Restore Stock & Cancel")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showCancelConfirm = false }) {
                                    Text("Keep Order", color = InkBlack)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun computeNextOrderNumber(
    orders: List<SalesOrder>,
    justCreatedOrderNumber: String? = null
): String {
    val latest = justCreatedOrderNumber ?: orders.firstOrNull()?.orderNumber ?: return "Order 1"
    val match = Regex("^(.*?)(\\d+)$").find(latest.trim())
    if (match != null) {
        val prefix = match.groupValues[1]
        val numStr = match.groupValues[2]
        val num = numStr.toLongOrNull()
        if (num != null && num < 10000L) {
            return "$prefix${num + 1}"
        }
    }
    return "Order ${orders.size + (if (justCreatedOrderNumber != null) 2 else 1)}"
}
