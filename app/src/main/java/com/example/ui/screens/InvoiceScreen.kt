package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Invoice
import com.example.ui.theme.*
import com.example.ui.viewmodel.FactoryViewModel

@Composable
fun InvoiceScreen(
    viewModel: FactoryViewModel,
    modifier: Modifier = Modifier
) {
    val invoices by viewModel.allInvoices.collectAsState()
    val previewState by viewModel.invoicePreviewState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = AmberGold600,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.PostAdd, contentDescription = "إنشاء فاتورة")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "إدارة الفواتير والطباعة 🧾",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "يتضمن رقم الفاتورة والاسم والعنوان للعميل/المورد والطباعة والمشاركة",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Button(
                    onClick = { showCreateDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold600),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("فاتورة جديدة", fontSize = 12.sp)
                }
            }

            // Invoices List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(invoices) { inv ->
                    InvoiceCardItem(
                        invoice = inv,
                        onPreviewClick = { viewModel.openInvoicePreview(inv) },
                        onPayClick = { viewModel.openPaymentGatewayModal(inv) }
                    )
                }
            }
        }
    }

    // Create Invoice Dialog
    if (showCreateDialog) {
        CreateInvoiceDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { type, name, phone, address, itemsJson, subtotal, tax, discount, paymentMethod ->
                viewModel.createInvoice(type, name, phone, address, itemsJson, subtotal, tax, discount, paymentMethod)
                showCreateDialog = false
            }
        )
    }

    // Direct Printing & Instant Sharing Preview Modal
    if (previewState.showDialog && previewState.invoice != null) {
        val invoice = previewState.invoice!!
        InvoicePrintPreviewModal(
            invoice = invoice,
            onDismiss = { viewModel.closeInvoicePreview() },
            onShareWhatsApp = {
                val msg = "🧾 *فاتورة مصنع رنجاوي*\nرقم الفاتورة: ${invoice.invoiceNumber}\nالطرف: ${invoice.partyName}\nالإجمالي: ${invoice.totalAmount} ج.م\nالتاريخ: ${invoice.dateString}"
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("https://api.whatsapp.com/send?text=" + Uri.encode(msg))
                }
                context.startActivity(intent)
            },
            onShareEmail = {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:")
                    putExtra(Intent.EXTRA_SUBJECT, "فاتورة رقم ${invoice.invoiceNumber} - مصنع رنجاوي")
                    putExtra(Intent.EXTRA_TEXT, "عزيزي ${invoice.partyName},\n\nمرفق فاتورتكم بقيمة ${invoice.totalAmount} ج.م بتاريخ ${invoice.dateString}.\n\nمصنع رنجة بايم رنجاوي.")
                }
                context.startActivity(intent)
            }
        )
    }
}

@Composable
fun InvoiceCardItem(
    invoice: Invoice,
    onPreviewClick: () -> Unit,
    onPayClick: () -> Unit
) {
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
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Navy800
                ) {
                    Text(
                        text = invoice.invoiceNumber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (invoice.isPaid) EmeraldProfit.copy(alpha = 0.15f) else CoralExpense.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = if (invoice.isPaid) "مدفوعة 🟢" else "معلقة 🟡",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (invoice.isPaid) EmeraldProfit else CoralExpense,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${invoice.invoiceType}: ${invoice.partyName}",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Text(
                text = "العنوان: ${invoice.partyAddress} • الموبايل: ${invoice.partyPhone}",
                fontSize = 11.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("الإجمالي المستحق", fontSize = 10.sp, color = Color.Gray)
                    Text(
                        text = "${String.format("%,.0f", invoice.totalAmount)} ج.م",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = AmberGold600
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!invoice.isPaid) {
                        OutlinedButton(
                            onClick = onPayClick,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Payment, contentDescription = "Pay", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تحصيل", fontSize = 12.sp)
                        }
                    }

                    Button(
                        onClick = onPreviewClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Navy800),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = "Print", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("طباعة ومشاركة", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CreateInvoiceDialog(
    onDismiss: () -> Unit,
    onConfirm: (type: String, partyName: String, phone: String, address: String, itemsJson: String, subtotal: Double, tax: Double, discount: Double, paymentMethod: String) -> Unit
) {
    var type by remember { mutableStateOf("فاتورة مبيعات") }
    var partyName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var itemsSummary by remember { mutableStateOf("رنجة سوبر جامبو 30 صندوق") }
    var subtotalStr by remember { mutableStateOf("14400") }
    var taxStr by remember { mutableStateOf("0") }
    var discountStr by remember { mutableStateOf("400") }
    var paymentMethod by remember { mutableStateOf("فوري Fawry Pay") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إنشاء فاتورة رسمية جديدة 🧾", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = partyName,
                    onValueChange = { partyName = it },
                    label = { Text("اسم المشتري / المورد") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("رقم الهاتف") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("العنوان") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = itemsSummary,
                    onValueChange = { itemsSummary = it },
                    label = { Text("قائمة الأصناف والكميات") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subtotalStr,
                        onValueChange = { subtotalStr = it },
                        label = { Text("الإجمالي قبل الخصم") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discountStr,
                        onValueChange = { discountStr = it },
                        label = { Text("الخصم") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (partyName.isNotEmpty()) {
                        val sub = subtotalStr.toDoubleOrNull() ?: 0.0
                        val tax = taxStr.toDoubleOrNull() ?: 0.0
                        val disc = discountStr.toDoubleOrNull() ?: 0.0
                        onConfirm(type, partyName, phone, address, itemsSummary, sub, tax, disc, paymentMethod)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold600)
            ) {
                Text("تأكيد وإنشاء الفاتورة")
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
fun InvoicePrintPreviewModal(
    invoice: Invoice,
    onDismiss: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onShareEmail: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("معاينة الفاتورة للطباعة والمشاركة 🖨️", fontWeight = FontWeight.Bold) },
        text = {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("مصنع رنجة بايم رنجاوي", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AmberGold600)
                    Text("السجل التجاري: 884920 • طنطا - المنطقة الصناعية", fontSize = 10.sp, color = Color.Gray)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Text("رقم الفاتورة: ${invoice.invoiceNumber}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("التاريخ: ${invoice.dateString}", fontSize = 11.sp, color = Color.Gray)
                    Text("اسم المشتري/المورد: ${invoice.partyName}", fontWeight = FontWeight.Bold)
                    Text("العنوان: ${invoice.partyAddress}", fontSize = 11.sp)
                    Text("الهاتف: ${invoice.partyPhone}", fontSize = 11.sp)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Text("تفاصيل الطلبية:", fontSize = 12.sp, color = Color.Gray)
                    Text(invoice.itemsJson, fontSize = 13.sp, fontWeight = FontWeight.Medium)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("صافي الإجمالي:", fontWeight = FontWeight.Bold)
                        Text("${invoice.totalAmount} ج.م", fontWeight = FontWeight.Bold, color = EmeraldProfit)
                    }
                    Text("طريقة الدفع: ${invoice.paymentMethod}", fontSize = 11.sp, color = Navy800)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onShareWhatsApp,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldProfit)
                ) {
                    Text("واتساب", fontSize = 12.sp)
                }
                Button(
                    onClick = onShareEmail,
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800)
                ) {
                    Text("إيميل", fontSize = 12.sp)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
