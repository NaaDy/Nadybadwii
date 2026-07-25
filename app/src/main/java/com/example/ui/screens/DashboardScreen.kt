package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FinancialTransaction
import com.example.data.model.Product
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.FactoryViewModel

@Composable
fun DashboardScreen(
    viewModel: FactoryViewModel,
    modifier: Modifier = Modifier
) {
    val products by viewModel.allProducts.collectAsState()
    val lowStock by viewModel.lowStockProducts.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()
    val shipments by viewModel.allShipments.collectAsState()
    val workerTasks by viewModel.allWorkerTasks.collectAsState()
    val notifications by viewModel.allNotifications.collectAsState()
    val isSyncing by viewModel.isCloudSyncing.collectAsState()
    val lastSync by viewModel.lastSyncTime.collectAsState()

    // Financial Stats
    val totalRevenue = transactions.filter { it.type.contains("إيراد") || it.type.contains("تحصيل") }.sumOf { it.amount }
    val totalExpenses = transactions.filter { it.type.contains("مصروف") || it.type.contains("رواتب") }.sumOf { it.amount }
    val netProfit = totalRevenue - totalExpenses
    val totalStockBoxes = products.sumOf { it.stockQuantity }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High Density Factory Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TealPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "مصنع رنجة بايم رنجاوي 🐟",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "لوحة التحكم الإدارية الذكية عالية الكثافة",
                                style = MaterialTheme.typography.bodySmall.copy(color = TealContainer)
                            )
                        }

                        // Cloud Sync Badge
                        Surface(
                            shape = CircleShape,
                            color = TealDark,
                            modifier = Modifier.clickable { viewModel.triggerCloudSync() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = "Sync",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isSyncing) "مزامنة..." else "سحابي ($lastSync)",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Low Stock Alert Banner (High Density Red Alert Container)
        if (lowStock.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AlertContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = OnAlertContainer,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تنبيه المخزون الأدنى! (${lowStock.size} أصناف)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = OnAlertContainer
                            )
                            Text(
                                text = "وصلت للحد الأدنى المطلوب لخطوط الانتاج",
                                fontSize = 11.sp,
                                color = OnAlertContainer.copy(alpha = 0.8f)
                            )
                        }
                        Button(
                            onClick = { viewModel.setTab(AppTab.INVENTORY) },
                            colors = ButtonDefaults.buttonColors(containerColor = OnAlertContainer),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("الجرد", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        // Financial & Operational High Density Cards (Teal & Indigo)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "الملخص المالي والإنتاجي اللحظي ⚡",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                )

                // Row 1: High Density Primary Colored Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Teal Card - Sales / Net Profit
                    Card(
                        colors = CardDefaults.cardColors(containerColor = TealContainer),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "صافي الأرباح",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TealSubtext
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = TealPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${String.format("%,.0f", netProfit)} ج.م",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnTealContainer
                            )
                            Text(
                                text = "هامش ربح إيجابي ممتاز",
                                fontSize = 10.sp,
                                color = TealSubtext
                            )
                        }
                    }

                    // Indigo Card - Total Revenue / Active Orders
                    Card(
                        colors = CardDefaults.cardColors(containerColor = IndigoContainer),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "إجمالي الإيرادات",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = IndigoSubtext
                                )
                                Icon(
                                    imageVector = Icons.Default.AttachMoney,
                                    contentDescription = null,
                                    tint = OnIndigoContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${String.format("%,.0f", totalRevenue)} ج.م",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnIndigoContainer
                            )
                            Text(
                                text = "تحصيل مبيعات محقق",
                                fontSize = 10.sp,
                                color = IndigoSubtext
                            )
                        }
                    }
                }

                // Row 2: Secondary KPI Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(
                        title = "المصروفات",
                        value = "${String.format("%,.0f", totalExpenses)} ج.م",
                        icon = Icons.Default.MoneyOff,
                        iconColor = CoralExpense,
                        modifier = Modifier.weight(1f)
                    )

                    KpiCard(
                        title = "المخزون الكلي",
                        value = "$totalStockBoxes صندوق",
                        icon = Icons.Default.Inventory2,
                        iconColor = TealPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Custom Analytics Chart Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تحليلات الأداء المالي الأسبوعي 📊",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimaryDark
                        )
                        Text(
                            text = "المقارنة بين الإيراد والمصروف",
                            fontSize = 11.sp,
                            color = SlateSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Custom Canvas Bar Chart
                    CustomFinancialBarChart(
                        revenue = totalRevenue,
                        expenses = totalExpenses,
                        netProfit = netProfit
                    )
                }
            }
        }

        // Quick Action Buttons
        item {
            Column {
                Text(
                    text = "إجراءات سريعة ⚡",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        QuickActionButton(
                            title = "إنشاء فاتورة",
                            icon = Icons.Default.Receipt,
                            iconBgColor = AmberGold100,
                            iconColor = AmberGold600,
                            onClick = { viewModel.setTab(AppTab.INVOICES) }
                        )
                    }
                    item {
                        QuickActionButton(
                            title = "شحنة جديدة",
                            icon = Icons.Default.LocalShipping,
                            iconBgColor = BlueIconBg,
                            iconColor = BlueIconText,
                            onClick = { viewModel.setTab(AppTab.SHIPMENTS) }
                        )
                    }
                    item {
                        QuickActionButton(
                            title = "تسجيل مهمة عامل",
                            icon = Icons.Default.Engineering,
                            iconBgColor = EmeraldLight,
                            iconColor = EmeraldProfit,
                            onClick = { viewModel.setTab(AppTab.WORKER_PORTAL) }
                        )
                    }
                    item {
                        QuickActionButton(
                            title = "جرد تلقائي",
                            icon = Icons.Default.FactCheck,
                            iconBgColor = TealContainer,
                            iconColor = TealPrimary,
                            onClick = { viewModel.runAutoInventoryCheck() }
                        )
                    }
                }
            }
        }

        // Recent Financial Transactions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "أحدث العمليات المالية والتحصيل",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                TextButton(onClick = { viewModel.setTab(AppTab.ACCOUNTING) }) {
                    Text("عرض الكل", color = AmberGold600, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(transactions.take(4)) { item ->
            TransactionItemRow(item = item)
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(120.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = SlateSecondary
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
            )
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(130.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CustomFinancialBarChart(
    revenue: Double,
    expenses: Double,
    netProfit: Double
) {
    val barColorRevenue = EmeraldProfit
    val barColorExpense = CoralExpense
    val barColorProfit = AmberGold500

    val maxVal = maxOf(revenue, expenses, maxOf(netProfit, 1.0))

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            val barWidth = canvasWidth / 5f
            val spacing = barWidth / 2f

            // Baseline
            drawLine(
                color = Color.LightGray,
                start = Offset(0f, canvasHeight - 20f),
                end = Offset(canvasWidth, canvasHeight - 20f),
                strokeWidth = 2f
            )

            // Revenue Bar
            val revHeight = ((revenue / maxVal) * (canvasHeight - 50f)).toFloat()
            drawRoundRect(
                color = barColorRevenue,
                topLeft = Offset(spacing, canvasHeight - 20f - revHeight),
                size = Size(barWidth, revHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )

            // Expense Bar
            val expHeight = ((expenses / maxVal) * (canvasHeight - 50f)).toFloat()
            drawRoundRect(
                color = barColorExpense,
                topLeft = Offset(spacing * 2 + barWidth, canvasHeight - 20f - expHeight),
                size = Size(barWidth, expHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )

            // Net Profit Bar
            val profHeight = ((maxOf(netProfit, 0.0) / maxVal) * (canvasHeight - 50f)).toFloat()
            drawRoundRect(
                color = barColorProfit,
                topLeft = Offset(spacing * 3 + barWidth * 2, canvasHeight - 20f - profHeight),
                size = Size(barWidth, profHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            LegendItem(color = EmeraldProfit, text = "الإيرادات")
            LegendItem(color = CoralExpense, text = "المصروفات")
            LegendItem(color = AmberGold500, text = "صافي الأرباح")
        }
    }
}

@Composable
fun LegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun TransactionItemRow(item: FinancialTransaction) {
    val isRevenue = item.type.contains("إيراد") || item.type.contains("تحصيل")
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isRevenue) EmeraldLight else CoralLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRevenue) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                        contentDescription = "Transaction",
                        tint = if (isRevenue) EmeraldProfit else CoralExpense,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextPrimaryDark
                    )
                    Text(
                        text = "${item.category} • ${item.paymentGateway} • ${item.dateString}",
                        fontSize = 10.sp,
                        color = SlateSecondary
                    )
                }
            }

            Text(
                text = "${if (isRevenue) "+" else "-"}${String.format("%,.0f", item.amount)} ج.م",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isRevenue) EmeraldProfit else CoralExpense
            )
        }
    }
}
