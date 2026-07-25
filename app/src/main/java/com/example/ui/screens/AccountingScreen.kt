package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.example.data.model.FinancialTransaction
import com.example.ui.theme.*
import com.example.ui.viewmodel.FactoryViewModel

@Composable
fun AccountingScreen(
    viewModel: FactoryViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.allTransactions.collectAsState()
    val invoices by viewModel.allInvoices.collectAsState()
    val paymentGatewayState by viewModel.paymentGatewayState.collectAsState()

    var filterType by remember { mutableStateOf("الكل") }
    var showAddTransDialog by remember { mutableStateOf(false) }

    val totalRevenues = transactions.filter { it.type.contains("إيراد") || it.type.contains("تحصيل") }.sumOf { it.amount }
    val totalExpenses = transactions.filter { it.type.contains("مصروف") || it.type.contains("رواتب") }.sumOf { it.amount }
    val netProfit = totalRevenues - totalExpenses

    val filteredList = when (filterType) {
        "إيرادات" -> transactions.filter { it.type.contains("إيراد") || it.type.contains("تحصيل") }
        "مصروفات" -> transactions.filter { it.type.contains("مصروف") || it.type.contains("رواتب") }
        "تحصيل إلكتروني" -> transactions.filter { it.paymentGateway != "نقداً" }
        else -> transactions
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddTransDialog = true },
                containerColor = EmeraldProfit,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "تسجيل معاملة")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "المحاسبة والتقارير المالية 💰",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "متابعة الأرباح والخسائر والتحصيل الإلكتروني اللحظي",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // Real-time Profit & Loss Statement Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Navy900),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "تقرير الأرباح والخسائر اللحظي (P&L)",
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("إجمالي المبيعات والتحصيل", fontSize = 11.sp, color = Color.LightGray)
                                Text(
                                    text = "${String.format("%,.0f", totalRevenues)} ج.م",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldProfit
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("المصروفات والأجور", fontSize = 11.sp, color = Color.LightGray)
                                Text(
                                    text = "${String.format("%,.0f", totalExpenses)} ج.م",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralExpense
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color.Gray.copy(alpha = 0.3f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "صافي الأرباح التشغيلية:",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (netProfit >= 0) EmeraldProfit else CoralExpense
                            ) {
                                Text(
                                    text = "${String.format("%,.0f", netProfit)} ج.م",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Payment Gateways Integration Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberGold100),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = "Gateway",
                                tint = AmberGold600,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "بوابات التحصيل الإلكتروني المباشر 💳",
                                fontWeight = FontWeight.Bold,
                                color = AmberGold600
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "تحصيل مستحقات الفواتير والشحنات فورياً عبر فوري، فودافون كاش، أمان، والبطاقات البنكية مع إشعار إلكتروني تلقائي.",
                            fontSize = 12.sp,
                            color = Navy900
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GatewayBadge(name = "فوري Fawry")
                            GatewayBadge(name = "فودافون كاش")
                            GatewayBadge(name = "فيزا / ماستركارد")
                            GatewayBadge(name = "أمان Pay")
                        }
                    }
                }
            }

            // Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filters = listOf("الكل", "إيرادات", "مصروفات", "تحصيل إلكتروني")
                    items(filters) { f ->
                        FilterChip(
                            selected = filterType == f,
                            onClick = { filterType = f },
                            label = { Text(f) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Navy800,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Transactions Ledger
            items(filteredList) { trans ->
                TransactionCardRow(trans)
            }
        }
    }

    // Add Transaction Dialog
    if (showAddTransDialog) {
        AddTransactionDialog(
            onDismiss = { showAddTransDialog = false },
            onConfirm = { type, title, amount, category, gateway ->
                viewModel.addFinancialTransaction(type, title, amount, category, gateway)
                showAddTransDialog = false
            }
        )
    }

    // Electronic Payment Gateway Simulator Modal
    if (paymentGatewayState.showModal) {
        val invoice = paymentGatewayState.invoiceToPay
        if (invoice != null) {
            ElectronicPaymentModal(
                invoice = invoice,
                referenceNumber = paymentGatewayState.referenceNumber,
                onDismiss = { viewModel.closePaymentGatewayModal() },
                onConfirm = { selectedGateway ->
                    viewModel.confirmElectronicPayment(selectedGateway, paymentGatewayState.referenceNumber)
                }
            )
        }
    }
}

@Composable
fun GatewayBadge(name: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Navy800
    ) {
        Text(
            text = name,
            fontSize = 10.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TransactionCardRow(trans: FinancialTransaction) {
    val isRevenue = trans.type.contains("إيراد") || trans.type.contains("تحصيل")
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isRevenue) EmeraldProfit.copy(alpha = 0.15f) else CoralExpense.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRevenue) Icons.Default.AddCard else Icons.Default.MoneyOff,
                        contentDescription = "Type",
                        tint = if (isRevenue) EmeraldProfit else CoralExpense
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = trans.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "${trans.type} • ${trans.paymentGateway} • ${trans.dateString}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Text(
                text = "${if (isRevenue) "+" else "-"}${String.format("%,.0f", trans.amount)} ج.م",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (isRevenue) EmeraldProfit else CoralExpense
            )
        }
    }
}

@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onConfirm: (type: String, title: String, amount: Double, category: String, gateway: String) -> Unit
) {
    var type by remember { mutableStateOf("إيراد مبيعات") }
    var title by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("مبيعات جملة") }
    var gateway by remember { mutableStateOf("فوري Fawry Pay") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل حركة مالية جديدة", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("بيان / عنوان الحركة") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("المبلغ (ج.م)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = type,
                    onValueChange = { type = it },
                    label = { Text("نوع الحركة (إيراد, مصروف خامات, رواتب)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = gateway,
                    onValueChange = { gateway = it },
                    label = { Text("طريقة التحصيل / الدفع (فوري, فودافون كاش, نقداً)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (title.isNotEmpty() && amt > 0) {
                        onConfirm(type, title, amt, category, gateway)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldProfit)
            ) {
                Text("تأكيد التسجيل")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun ElectronicPaymentModal(
    invoice: com.example.data.model.Invoice,
    referenceNumber: String,
    onDismiss: () -> Unit,
    onConfirm: (selectedGateway: String) -> Unit
) {
    var selectedGateway by remember { mutableStateOf("فوري Fawry Pay") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("بوابة التحصيل المالي الإلكتروني 💳", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("تحصيل الفاتورة: ${invoice.invoiceNumber}", fontSize = 13.sp, color = Color.Gray)
                Text("العميل / المشتري: ${invoice.partyName}", fontWeight = FontWeight.Bold)
                Text("إجمالي المبلغ المطلوب: ${invoice.totalAmount} ج.م", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EmeraldProfit)
                Text("رقم العملية المرجعي: $referenceNumber", fontSize = 11.sp, color = Navy800)

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Text("اختر طريقة التحصيل الإلكترونية:", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                val options = listOf("فوري Fawry Pay", "فودافون كاش Vodafone Cash", "بطاقة بنكية Visa/Mastercard", "أمان Pay")
                options.forEach { opt ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    ) {
                        RadioButton(
                            selected = selectedGateway == opt,
                            onClick = { selectedGateway = opt }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(opt, fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedGateway) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldProfit)
            ) {
                Text("تأكيد التحصيل الآن 🟢")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
