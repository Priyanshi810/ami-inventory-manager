package com.ami.inventory.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ami.inventory.data.models.UserProfile
import com.ami.inventory.ui.theme.BrandGreen
import com.ami.inventory.ui.theme.BrandGreenContainer
import com.ami.inventory.ui.theme.InkBlack
import com.ami.inventory.ui.viewmodel.InventoryViewModel

@Composable
fun AdminDashboardScreen(
    userProfile: UserProfile,
    inventoryViewModel: InventoryViewModel,
    onNavigateToProducts: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToProduction: () -> Unit,
    onNavigateToBomConfig: () -> Unit,
    onNavigateToLogs: () -> Unit
) {
    val rawMaterials by inventoryViewModel.rawMaterials.collectAsState()
    val finishedProducts by inventoryViewModel.finishedProducts.collectAsState()
    val lowStockMaterials by inventoryViewModel.lowStockMaterials.collectAsState()
    val stockLogs by inventoryViewModel.stockLogs.collectAsState()
    val isOperating by inventoryViewModel.isOperating.collectAsState()

    val totalReadyUnits = remember(finishedProducts) { finishedProducts.sumOf { it.currentStock } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Clean White Header + Ready Units Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "OVERVIEW",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Hello, ${userProfile.name}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = InkBlack
            ) {
                Text(
                    text = "$totalReadyUnits READY",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Compact White KPI Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KpiMiniPill(
                label = "SKUs",
                value = "${finishedProducts.size}",
                modifier = Modifier.weight(1f),
                onClick = onNavigateToProducts
            )
            KpiMiniPill(
                label = "Materials",
                value = "${rawMaterials.size}",
                modifier = Modifier.weight(1f),
                onClick = onNavigateToInventory
            )
            KpiMiniPill(
                label = "Low Stock",
                value = "${lowStockMaterials.size}",
                isAlert = lowStockMaterials.isNotEmpty(),
                modifier = Modifier.weight(1f),
                onClick = onNavigateToInventory
            )
        }

        // Dribbble-style White Action Boxes (Icon centered above uppercase label)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DribbbleActionBox(
                title = "PRODUCTS",
                subtitle = "${finishedProducts.size} items",
                icon = Icons.Default.Category,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToProducts
            )
            DribbbleActionBox(
                title = "RAW MATERIALS",
                subtitle = "${rawMaterials.size} items",
                icon = Icons.Default.Inventory2,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToInventory
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DribbbleActionBox(
                title = "SALES ORDERS",
                subtitle = "Dispatch stock",
                icon = Icons.Default.LocalShipping,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToOrders
            )
            DribbbleActionBox(
                title = "ASSEMBLE & MIX",
                subtitle = "Production",
                icon = Icons.Default.PrecisionManufacturing,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToProduction
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DribbbleActionBox(
                title = "BOM CONFIG",
                subtitle = "Recipes",
                icon = Icons.Default.SettingsSuggest,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToBomConfig
            )
            DribbbleActionBox(
                title = "AUDIT LOGS",
                subtitle = "${stockLogs.size} entries",
                icon = Icons.Default.History,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToLogs
            )
        }

        // Master Catalog Sync Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudSync, contentDescription = null, tint = BrandGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("AMI Master Catalog", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "120 SKUs • 25 Materials • 30 Oils • 120 BOMs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { inventoryViewModel.seedSampleAmiData() },
                    enabled = !isOperating,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InkBlack, contentColor = Color.White)
                ) {
                    if (isOperating) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (finishedProducts.isEmpty()) "POPULATE CATALOG" else "SYNC MASTER CATALOG",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }

        // Low-Stock Attention List
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "REORDER ALERTS (${lowStockMaterials.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (lowStockMaterials.isNotEmpty()) {
                TextButton(onClick = onNavigateToInventory) {
                    Text("View All", color = InkBlack, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp), tint = InkBlack)
                }
            }
        }

        if (lowStockMaterials.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = BrandGreenContainer)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandGreen)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "All raw materials have healthy stock levels",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF14532D),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lowStockMaterials.forEach { mat ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onNavigateToInventory,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mat.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    "Stock: ${mat.currentStock} ${mat.unit} • Min: ${mat.minStockThreshold}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Text(
                                    "LOW • +${mat.reorderQty}",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DribbbleActionBox(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BrandGreenContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun KpiMiniPill(
    label: String,
    value: String,
    isAlert: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isAlert) MaterialTheme.colorScheme.error else InkBlack
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
