package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ReturnOrder
import com.example.data.model.Shipment
import com.example.ui.theme.*
import com.example.ui.viewmodel.FactoryViewModel

@Composable
fun ShipmentsScreen(
    viewModel: FactoryViewModel,
    modifier: Modifier = Modifier
) {
    val shipments by viewModel.allShipments.collectAsState()
    val salesReps by viewModel.allSalesReps.collectAsState()
    val returns by viewModel.allReturns.collectAsState()

    var selectedTab by remember { mutableStateOf("الشحنات والتسليم") } // الشحنات والتسليم, المندوبين, المرتجعات

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Text(
            text = "تتبع الشحنات والمندوبين والمرتجعات 🚚",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )

        // Sub Navigation Tabs
        TabRow(
            selectedTabIndex = when (selectedTab) {
                "الشحنات والتسليم" -> 0
                "المندوبين" -> 1
                else -> 2
            },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = AmberGold600
        ) {
            Tab(
                selected = selectedTab == "الشحنات والتسليم",
                onClick = { selectedTab = "الشحنات والتسليم" },
                text = { Text("الشحنات (${shipments.size})", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == "المندوبين",
                onClick = { selectedTab = "المندوبين" },
                text = { Text("المندوبين (${salesReps.size})", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == "المرتجعات",
                onClick = { selectedTab = "المرتجعات" },
                text = { Text("المرتجعات (${returns.size})", fontWeight = FontWeight.Bold) }
            )
        }

        when (selectedTab) {
            "الشحنات والتسليم" -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(shipments) { shp ->
                        ShipmentCardItem(
                            shipment = shp,
                            onStatusChange = { newStatus ->
                                viewModel.updateShipmentStatus(shp, newStatus)
                            }
                        )
                    }
                }
            }

            "المندوبين" -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(salesReps) { rep ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(Navy800),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Badge, contentDescription = "Rep", tint = Color.White)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(rep.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text("المنطقة: ${rep.zone} • ${rep.phone}", fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }

                                    Surface(shape = RoundedCornerShape(8.dp), color = AmberGold100) {
                                        Text(
                                            text = "عمولة: ${rep.commissionRate}%",
                                            fontSize = 11.sp,
                                            color = AmberGold600,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("إجمالي التوزيع والمبيعات المحققة:", fontSize = 12.sp, color = Color.Gray)
                                    Text(
                                        text = "${String.format("%,.0f", rep.totalSales)} ج.م",
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldProfit
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "المرتجعات" -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(returns) { ret ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CoralExpense.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("مرتجع من: ${ret.customerName}", fontWeight = FontWeight.Bold)
                                    Text("${ret.refundAmount} ج.م", fontWeight = FontWeight.Bold, color = CoralExpense)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("المنتج والكمية: ${ret.productName}", fontSize = 12.sp)
                                Text("السبب: ${ret.reason} • التاريخ: ${ret.dateString}", fontSize = 11.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(shape = RoundedCornerShape(6.dp), color = Navy800) {
                                    Text(
                                        text = ret.status,
                                        fontSize = 10.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShipmentCardItem(
    shipment: Shipment,
    onStatusChange: (newStatus: String) -> Unit
) {
    var expandedMenu by remember { mutableStateOf(false) }

    val statusColor = when (shipment.status) {
        "تم التسليم" -> EmeraldProfit
        "جاري الشحن" -> AmberGold500
        "تجهيز" -> Navy800
        else -> CoralExpense
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = Navy800) {
                    Text(
                        text = shipment.trackingNumber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Box {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusColor.copy(alpha = 0.15f),
                        modifier = Modifier.clickable { expandedMenu = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = shipment.status,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Dropdown",
                                tint = statusColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expandedMenu,
                        onDismissRequest = { expandedMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("تجهيز") },
                            onClick = {
                                onStatusChange("تجهيز")
                                expandedMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("جاري الشحن 🚚") },
                            onClick = {
                                onStatusChange("جاري الشحن")
                                expandedMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("تم التسليم 🟢") },
                            onClick = {
                                onStatusChange("تم التسليم")
                                expandedMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("مرتجع 🔴") },
                            onClick = {
                                onStatusChange("مرتجع")
                                expandedMenu = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "العميل: ${shipment.customerName}",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Text(
                text = "العنوان: ${shipment.deliveryAddress} • المندوب: ${shipment.salesRepName}",
                fontSize = 11.sp,
                color = Color.Gray
            )

            Text(
                text = "تفاصيل الشحنة: ${shipment.itemsSummary}",
                fontSize = 12.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "القيمة: ${String.format("%,.0f", shipment.totalAmount)} ج.م",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = AmberGold600
                )

                Text(
                    text = "التاريخ: ${shipment.dateString}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
