package com.ami.inventory.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ami.inventory.ui.theme.BrandAmber
import com.ami.inventory.ui.theme.BrandGreen
import com.ami.inventory.ui.theme.BrandGreenContainer
import com.ami.inventory.ui.theme.BrandRed
import com.ami.inventory.ui.theme.InkBlack
import com.ami.inventory.ui.viewmodel.InventoryViewModel
import java.text.SimpleDateFormat
import java.util.*

private enum class ReportType(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
) {
    TOP_PRODUCTS("Top Selling Products", "Most sold finished goods by units", Icons.Default.TrendingUp),
    CATEGORY_SPLIT("Sales by Category", "AF vs AFR vs CF vs CFR share", Icons.Default.PieChart),
    SEVEN_DAY_TREND("7-Day Sales vs Production", "Daily units dispatched vs made", Icons.Default.BarChart),
    INVENTORY_HEALTH("Inventory Health", "Healthy vs Low vs Out of stock", Icons.Default.HealthAndSafety),
    TOP_CUSTOMERS("Top Customers", "Highest ordering stores & buyers", Icons.Default.People),
    MATERIAL_USAGE("Fastest Used Materials", "Most consumed raw materials & bottles", Icons.Default.Science)
}

@Composable
fun ReportsScreen(inventoryViewModel: InventoryViewModel) {
    val salesOrders by inventoryViewModel.salesOrders.collectAsState()
    val finishedProducts by inventoryViewModel.finishedProducts.collectAsState()
    val rawMaterials by inventoryViewModel.rawMaterials.collectAsState()
    val stockLogs by inventoryViewModel.stockLogs.collectAsState()

    var selectedReport by remember { mutableStateOf<ReportType?>(null) }

    // Precompute key metrics for list previews
    val productSalesMap = remember(salesOrders) {
        val map = mutableMapOf<String, Int>()
        salesOrders.forEach { order ->
            order.items.forEach { item ->
                map[item.finishedProductName] = (map[item.finishedProductName] ?: 0) + item.quantity
            }
        }
        map.entries.sortedByDescending { it.value }
    }

    val totalUnitsSold = remember(productSalesMap) { productSalesMap.sumOf { it.value } }

    val categorySalesMap = remember(salesOrders, finishedProducts) {
        val prodById = finishedProducts.associateBy { it.id }
        val counts = mutableMapOf("AF" to 0, "AFR" to 0, "CF" to 0, "CFR" to 0)
        salesOrders.forEach { order ->
            order.items.forEach { item ->
                val prod = prodById[item.finishedProductId]
                val tag = prod?.shortTag ?: when {
                    item.finishedProductName.contains("(AFR)") -> "AFR"
                    item.finishedProductName.contains("(AF)") -> "AF"
                    item.finishedProductName.contains("(CFR)") -> "CFR"
                    item.finishedProductName.contains("(CF)") -> "CF"
                    else -> "AF"
                }
                counts[tag] = (counts[tag] ?: 0) + item.quantity
            }
        }
        counts
    }

    val customerSales = remember(salesOrders) {
        val map = mutableMapOf<String, Pair<Int, Int>>() // customer -> (orders, units)
        salesOrders.forEach { order ->
            val name = order.customerName.ifBlank { "Customer" }
            val units = order.items.sumOf { it.quantity }
            val prev = map[name] ?: (0 to 0)
            map[name] = (prev.first + 1) to (prev.second + units)
        }
        map.entries.sortedByDescending { it.value.second }
    }

    val materialUsage = remember(stockLogs) {
        val map = mutableMapOf<String, Double>()
        stockLogs.filter { it.type == "BOM_ASSEMBLY_DEDUCT" || (it.type == "MANUAL_ADJUST" && it.changeQty < 0) }
            .forEach { log ->
                map[log.materialName] = (map[log.materialName] ?: 0.0) + kotlin.math.abs(log.changeQty)
            }
        map.entries.sortedByDescending { it.value }
    }

    if (selectedReport == null) {
        // ==========================
        // REPORTS DIRECTORY LIST
        // ==========================
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ANALYTICS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Reports & Graphs",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(shape = RoundedCornerShape(20.dp), color = InkBlack) {
                        Text(
                            text = "${salesOrders.size} ORDERS • $totalUnitsSold SOLD",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(ReportType.values().size) { index ->
                val report = ReportType.values()[index]
                val previewBadge = when (report) {
                    ReportType.TOP_PRODUCTS -> productSalesMap.firstOrNull()?.let { "${it.key} (${it.value} u)" } ?: "No sales yet"
                    ReportType.CATEGORY_SPLIT -> "$totalUnitsSold total units"
                    ReportType.SEVEN_DAY_TREND -> "Last 7 days"
                    ReportType.INVENTORY_HEALTH -> "${finishedProducts.size + rawMaterials.size} tracked items"
                    ReportType.TOP_CUSTOMERS -> customerSales.firstOrNull()?.let { "${it.key} (${it.value.second} u)" } ?: "No orders yet"
                    ReportType.MATERIAL_USAGE -> materialUsage.firstOrNull()?.let { "${it.key}" } ?: "No usage yet"
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { selectedReport = report },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandGreenContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(report.icon, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(22.dp))
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(report.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(report.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color(0xFFF3F4F6)
                            ) {
                                Text(
                                    text = previewBadge,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    } else {
        // ==========================
        // SELECTED REPORT CHART VIEW
        // ==========================
        val report = selectedReport!!
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { selectedReport = null },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(16.dp), tint = InkBlack)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reports", fontSize = 12.sp, color = InkBlack, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(report.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            item {
                when (report) {
                    ReportType.TOP_PRODUCTS -> TopProductsChart(productSalesMap.take(8))
                    ReportType.CATEGORY_SPLIT -> CategoryDonutChart(categorySalesMap, totalUnitsSold)
                    ReportType.SEVEN_DAY_TREND -> SevenDayTrendChart(salesOrders, stockLogs)
                    ReportType.INVENTORY_HEALTH -> InventoryHealthChart(finishedProducts, rawMaterials)
                    ReportType.TOP_CUSTOMERS -> TopCustomersChart(customerSales.take(8))
                    ReportType.MATERIAL_USAGE -> MaterialUsageChart(materialUsage.take(8))
                }
            }
        }
    }
}

@Composable
private fun TopProductsChart(items: List<Map.Entry<String, Int>>) {
    ReportCardShell(title = "Top Selling Finished Products", subtitle = "Ranked by total units dispatched") {
        if (items.isEmpty()) {
            EmptyChartNote("Dispatch orders in the Orders tab to see top selling products.")
        } else {
            val maxVal = items.maxOf { it.value }.coerceAtLeast(1)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEachIndexed { idx, entry ->
                    HorizontalBarRow(
                        rank = idx + 1,
                        label = entry.key,
                        valueText = "${entry.value} u",
                        fraction = entry.value.toFloat() / maxVal.toFloat(),
                        barColor = if (idx == 0) BrandGreen else InkBlack
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryDonutChart(counts: Map<String, Int>, total: Int) {
    val colors = mapOf(
        "AF" to InkBlack,
        "AFR" to BrandGreen,
        "CF" to Color(0xFF3B82F6),
        "CFR" to BrandAmber
    )

    ReportCardShell(title = "Sales Share by Product Line", subtitle = "AF, AFR, CF & CFR breakdown") {
        if (total <= 0) {
            EmptyChartNote("No dispatched sales yet.")
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        var startAngle = -90f
                        listOf("AF", "AFR", "CF", "CFR").forEach { key ->
                            val count = counts[key] ?: 0
                            if (count > 0) {
                                val sweep = (count.toFloat() / total.toFloat()) * 360f
                                drawArc(
                                    color = colors[key] ?: InkBlack,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    style = Stroke(width = 28.dp.toPx(), cap = StrokeCap.Butt)
                                )
                                startAngle += sweep
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$total", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = InkBlack)
                        Text("Units", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("AF", "AFR", "CF", "CFR").forEach { key ->
                        val count = counts[key] ?: 0
                        val pct = ((count * 100f) / total).toInt()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(colors[key] ?: InkBlack)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(key, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Text("$count u ($pct%)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SevenDayTrendChart(
    salesOrders: List<com.ami.inventory.data.models.SalesOrder>,
    stockLogs: List<com.ami.inventory.data.models.StockLog>
) {
    val dayFormat = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
    val days = remember(salesOrders, stockLogs) {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)

        (6 downTo 0).map { daysAgo ->
            val startCal = cal.clone() as Calendar
            startCal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            val startMs = startCal.timeInMillis
            val endMs = startMs + 24L * 60 * 60 * 1000

            val sold = salesOrders
                .filter { it.timestamp in startMs until endMs }
                .sumOf { order -> order.items.sumOf { it.quantity } }

            val produced = stockLogs
                .filter { it.type == "FINISHED_GOODS_PRODUCED" && it.timestamp in startMs until endMs }
                .sumOf { it.changeQty.toInt() }

            Triple(dayFormat.format(Date(startMs)), sold, produced)
        }
    }

    val maxVal = days.maxOf { maxOf(it.second, it.third) }.coerceAtLeast(1)

    ReportCardShell(title = "Last 7 Days: Sold vs Made", subtitle = "Black = Sold (Dispatched) • Green = Made (Production)") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendDot("Sold", InkBlack)
                LegendDot("Made", BrandGreen)
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .padding(top = 8.dp)
            ) {
                val barGroupWidth = size.width / days.size
                val barWidth = (barGroupWidth * 0.28f).coerceAtLeast(8f)
                val maxBarHeight = size.height - 10f

                days.forEachIndexed { idx, (_, sold, produced) ->
                    val centerX = idx * barGroupWidth + barGroupWidth / 2f
                    val soldH = (sold.toFloat() / maxVal.toFloat()) * maxBarHeight
                    val prodH = (produced.toFloat() / maxVal.toFloat()) * maxBarHeight

                    drawRect(
                        color = InkBlack,
                        topLeft = Offset(centerX - barWidth - 2f, size.height - soldH),
                        size = Size(barWidth, soldH)
                    )
                    drawRect(
                        color = BrandGreen,
                        topLeft = Offset(centerX + 2f, size.height - prodH),
                        size = Size(barWidth, prodH)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                days.forEach { (label, _, _) ->
                    Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            days.reversed().forEach { (label, sold, produced) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("Sold: $sold u  •  Made: $produced u", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun InventoryHealthChart(
    finishedProducts: List<com.ami.inventory.data.models.FinishedProduct>,
    rawMaterials: List<com.ami.inventory.data.models.RawMaterial>
) {
    val fgHealthy = finishedProducts.count { it.currentStock >= it.minStockThreshold }
    val fgLow = finishedProducts.count { it.currentStock in 1 until it.minStockThreshold }
    val fgOut = finishedProducts.count { it.currentStock <= 0 }

    val rmHealthy = rawMaterials.count { !it.isLowStock }
    val rmLow = rawMaterials.count { it.isLowStock && it.currentStock > 0 }
    val rmOut = rawMaterials.count { it.currentStock <= 0 }

    ReportCardShell(title = "Inventory Health Overview", subtitle = "Finished Products & Raw Materials") {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            HealthStackedSection(
                title = "Finished Goods (${finishedProducts.size} SKUs)",
                healthy = fgHealthy,
                low = fgLow,
                out = fgOut
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            HealthStackedSection(
                title = "Raw Materials (${rawMaterials.size} items)",
                healthy = rmHealthy,
                low = rmLow,
                out = rmOut
            )
        }
    }
}

@Composable
private fun HealthStackedSection(title: String, healthy: Int, low: Int, out: Int) {
    val total = (healthy + low + out).coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color(0xFFF3F4F6))
        ) {
            if (healthy > 0) Box(modifier = Modifier.weight(healthy.toFloat()).fillMaxHeight().background(BrandGreen))
            if (low > 0) Box(modifier = Modifier.weight(low.toFloat()).fillMaxHeight().background(BrandAmber))
            if (out > 0) Box(modifier = Modifier.weight(out.toFloat()).fillMaxHeight().background(BrandRed))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            LegendDot("Ready: $healthy", BrandGreen)
            LegendDot("Low: $low", BrandAmber)
            LegendDot("Out: $out", BrandRed)
        }
    }
}

@Composable
private fun TopCustomersChart(customers: List<Map.Entry<String, Pair<Int, Int>>>) {
    ReportCardShell(title = "Top Customers / Stores", subtitle = "Ranked by total units ordered") {
        if (customers.isEmpty()) {
            EmptyChartNote("No customer orders dispatched yet.")
        } else {
            val maxUnits = customers.maxOf { it.value.second }.coerceAtLeast(1)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                customers.forEachIndexed { idx, entry ->
                    val (ordersCount, units) = entry.value
                    HorizontalBarRow(
                        rank = idx + 1,
                        label = "${entry.key} ($ordersCount orders)",
                        valueText = "$units u",
                        fraction = units.toFloat() / maxUnits.toFloat(),
                        barColor = if (idx == 0) BrandGreen else InkBlack
                    )
                }
            }
        }
    }
}

@Composable
private fun MaterialUsageChart(usage: List<Map.Entry<String, Double>>) {
    ReportCardShell(title = "Most Consumed Raw Materials", subtitle = "Total quantity deducted in production") {
        if (usage.isEmpty()) {
            EmptyChartNote("Make products in the Produce tab to track material consumption.")
        } else {
            val maxVal = usage.maxOf { it.value }.coerceAtLeast(1.0)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                usage.forEachIndexed { idx, entry ->
                    HorizontalBarRow(
                        rank = idx + 1,
                        label = entry.key,
                        valueText = "${entry.value.toInt()}",
                        fraction = (entry.value / maxVal).toFloat(),
                        barColor = if (idx == 0) BrandAmber else InkBlack
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportCardShell(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun HorizontalBarRow(
    rank: Int,
    label: String,
    valueText: String,
    fraction: Float,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$rank $label",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(valueText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkBlack)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFF3F4F6))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.03f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EmptyChartNote(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
