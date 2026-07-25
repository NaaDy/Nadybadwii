package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.data.model.Customer
import com.example.data.model.CustomerInteraction
import com.example.data.model.Shipment
import com.example.data.model.Supplier
import com.example.ui.theme.*
import com.example.ui.viewmodel.FactoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    viewModel: FactoryViewModel,
    modifier: Modifier = Modifier
) {
    val customers by viewModel.allCustomers.collectAsState()
    val suppliers by viewModel.allSuppliers.collectAsState()
    val interactions by viewModel.allCustomerInteractions.collectAsState()
    val shipments by viewModel.allShipments.collectAsState()

    var selectedTab by remember { mutableStateOf("قاعدة العملاء والتصنيفات") } // قاعدة العملاء والتصنيفات, سجل الطلبات السابقة, تفاعلات وتواصل العملاء, الموردين
    var selectedCategoryFilter by remember { mutableStateOf("الكل") }

    var showAddCustomerDialog by remember { mutableStateOf(false) }
    var showAddSupplierDialog by remember { mutableStateOf(false) }
    var showAddInteractionDialog by remember { mutableStateOf(false) }
    var customerToEditPreferences by remember { mutableStateOf<Customer?>(null) }
    var customerToLogInteraction by remember { mutableStateOf<Customer?>(null) }

    val filteredCustomers = if (selectedCategoryFilter == "الكل") {
        customers
    } else {
        customers.filter { it.category == selectedCategoryFilter }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        "تفاعلات وتواصل العملاء" -> showAddInteractionDialog = true
                        "الموردين" -> showAddSupplierDialog = true
                        else -> showAddCustomerDialog = true
                    }
                },
                containerColor = TealPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "إضافة")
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
                        text = "نظام إدارة علاقات العملاء (CRM) 👥",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                    Text(
                        text = "بيانات العملاء والتصنيفات والتفضيلات وسجل الطلبات والتفاعلات",
                        fontSize = 11.sp,
                        color = SlateSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TealContainer
                ) {
                    Text(
                        text = "إجمالي العملاء: ${customers.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnTealContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // High Density KPI Mini Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CrmKpiMiniCard(
                    title = "VIP دائمون",
                    value = "${customers.count { it.category.contains("VIP") }} عميل",
                    icon = Icons.Default.Star,
                    color = AmberGold500,
                    modifier = Modifier.weight(1f)
                )

                CrmKpiMiniCard(
                    title = "كبار التجار",
                    value = "${customers.count { it.category.contains("جملة") }} تجار",
                    icon = Icons.Default.Store,
                    color = TealPrimary,
                    modifier = Modifier.weight(1f)
                )

                CrmKpiMiniCard(
                    title = "تفاعلات موثقة",
                    value = "${interactions.size} تفاعل",
                    icon = Icons.Default.ConnectWithoutContact,
                    color = BlueIconText,
                    modifier = Modifier.weight(1f)
                )
            }

            // Tabs Selector
            TabRow(
                selectedTabIndex = when (selectedTab) {
                    "قاعدة العملاء والتصنيفات" -> 0
                    "سجل الطلبات السابقة" -> 1
                    "تفاعلات وتواصل العملاء" -> 2
                    else -> 3
                },
                containerColor = SurfaceCardLight,
                contentColor = TealPrimary
            ) {
                Tab(
                    selected = selectedTab == "قاعدة العملاء والتصنيفات",
                    onClick = { selectedTab = "قاعدة العملاء والتصنيفات" },
                    text = { Text("قاعدة العملاء", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == "سجل الطلبات السابقة",
                    onClick = { selectedTab = "سجل الطلبات السابقة" },
                    text = { Text("سجل الطلبات", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == "تفاعلات وتواصل العملاء",
                    onClick = { selectedTab = "تفاعلات العملاء" },
                    text = { Text("التفاعلات (${interactions.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == "الموردين",
                    onClick = { selectedTab = "الموردين" },
                    text = { Text("الموردين (${suppliers.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }

            when (selectedTab) {
                "قاعدة العملاء والتصنيفات" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Category Filter Chips
                        val categories = listOf("الكل", "VIP - دائمون", "كبار التجار - جملة", "عملاء جدد", "تجزئة ومطاعم")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { category ->
                                FilterChip(
                                    selected = selectedCategoryFilter == category,
                                    onClick = { selectedCategoryFilter = category },
                                    label = { Text(category, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TealPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(filteredCustomers) { customer ->
                                CrmCustomerCardItem(
                                    customer = customer,
                                    onEditPreferences = { customerToEditPreferences = customer },
                                    onLogInteraction = { customerToLogInteraction = customer }
                                )
                            }
                        }
                    }
                }

                "سجل الطلبات السابقة" -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(shipments) { shipment ->
                            CustomerOrderHistoryCard(shipment = shipment)
                        }
                    }
                }

                "تفاعلات وتواصل العملاء", "تفاعلات العملاء" -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(interactions) { interaction ->
                            CustomerInteractionCard(interaction = interaction)
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(suppliers) { supplier ->
                            SupplierCardItem(supplier = supplier)
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (showAddCustomerDialog) {
        AddCustomerCrmDialog(
            onDismiss = { showAddCustomerDialog = false },
            onConfirm = { name, company, phone, email, address, category, box, salting, schedule, notes ->
                viewModel.addCustomerCRM(name, company, phone, email, address, category, box, salting, schedule, notes)
                showAddCustomerDialog = false
            }
        )
    }

    if (customerToEditPreferences != null) {
        EditCustomerPreferencesDialog(
            customer = customerToEditPreferences!!,
            onDismiss = { customerToEditPreferences = null },
            onConfirm = { category, box, salting, schedule, notes ->
                viewModel.updateCustomerPreferences(customerToEditPreferences!!, category, box, salting, schedule, notes)
                customerToEditPreferences = null
            }
        )
    }

    if (customerToLogInteraction != null || showAddInteractionDialog) {
        LogInteractionDialog(
            customers = customers,
            preSelectedCustomer = customerToLogInteraction,
            onDismiss = {
                customerToLogInteraction = null
                showAddInteractionDialog = false
            },
            onConfirm = { cId, cName, type, summary, salesRep, followUp ->
                viewModel.addCustomerInteraction(cId, cName, type, summary, salesRep, followUp)
                customerToLogInteraction = null
                showAddInteractionDialog = false
            }
        )
    }

    if (showAddSupplierDialog) {
        AddSupplierDialog(
            onDismiss = { showAddSupplierDialog = false },
            onConfirm = { name, company, phone, address, supplyType ->
                viewModel.addSupplier(name, company, phone, address, supplyType)
                showAddSupplierDialog = false
            }
        )
    }
}

@Composable
fun CrmKpiMiniCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(title, fontSize = 10.sp, color = SlateSecondary)
                Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
            }
        }
    }
}

@Composable
fun CrmCustomerCardItem(
    customer: Customer,
    onEditPreferences: () -> Unit,
    onLogInteraction: () -> Unit
) {
    val isDebtor = customer.balance < 0

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Customer Header Info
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
                            .background(TealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Storefront, contentDescription = "Customer", tint = TealPrimary)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimaryDark)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("⭐ ${customer.rating}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AmberGold600)
                        }
                        Text(
                            text = if (customer.companyName.isNotEmpty()) "${customer.companyName} • ${customer.phone}" else customer.phone,
                            fontSize = 11.sp,
                            color = SlateSecondary
                        )
                    }
                }

                // Customer Classification Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        customer.category.contains("VIP") -> AmberGold100
                        customer.category.contains("جملة") -> TealContainer
                        customer.category.contains("جدد") -> IndigoContainer
                        else -> BlueIconBg
                    }
                ) {
                    Text(
                        text = customer.category,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            customer.category.contains("VIP") -> AmberGold600
                            customer.category.contains("جملة") -> OnTealContainer
                            customer.category.contains("جدد") -> OnIndigoContainer
                            else -> BlueIconText
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Contact Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("📍 العنوان: ${customer.address}", fontSize = 11.sp, color = TextPrimaryDark)
                if (customer.email.isNotEmpty()) {
                    Text("✉️ ${customer.email}", fontSize = 10.sp, color = SlateSecondary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Customer Preferences Panel (تفضيلات العميل)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SurfaceLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "تفضيلات العميل وطبيعة الطلبات 📋",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CrmPreferenceChip(label = "📦 المقاس: ${customer.preferredBoxSize}")
                        CrmPreferenceChip(label = "🧂 الملوحة: ${customer.preferredSaltingLevel}")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    CrmPreferenceChip(label = "🚚 المواعيد: ${customer.deliverySchedule}")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Balance & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isDebtor) AlertContainer else EmeraldLight
                ) {
                    Text(
                        text = if (isDebtor) "عليه: ${String.format("%,.0f", Math.abs(customer.balance))} ج.م" else "الرصيد: متزن",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDebtor) CoralExpense else EmeraldProfit,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onEditPreferences,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("التفضيلات", fontSize = 10.sp)
                    }

                    Button(
                        onClick = onLogInteraction,
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.PhoneCallback, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تسجيل تفاعل", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CrmPreferenceChip(label: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimaryDark,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun CustomerOrderHistoryCard(shipment: Shipment) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = TealContainer
                    ) {
                        Text(
                            text = shipment.trackingNumber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnTealContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(shipment.customerName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (shipment.status == "تم التسليم") EmeraldLight else AmberGold100
                ) {
                    Text(
                        text = shipment.status,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (shipment.status == "تم التسليم") EmeraldProfit else AmberGold600,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("تفاصيل المنتجات: ${shipment.itemsSummary}", fontSize = 11.sp, color = TextPrimaryDark)
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("المبلغ: ${String.format("%,.0f", shipment.totalAmount)} ج.م", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                Text("التاريخ: ${shipment.dateString} • المندوب: ${shipment.salesRepName}", fontSize = 10.sp, color = SlateSecondary)
            }
        }
    }
}

@Composable
fun CustomerInteractionCard(interaction: CustomerInteraction) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BlueIconBg
                    ) {
                        Text(
                            text = interaction.interactionType,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BlueIconText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(interaction.customerName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                }

                if (interaction.followUpRequired) {
                    Surface(shape = RoundedCornerShape(6.dp), color = AlertContainer) {
                        Text(
                            text = "مطلوب المتابعة 📌",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoralExpense,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("تفاصيل التفاعل: ${interaction.summary}", fontSize = 11.sp, color = TextPrimaryDark)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("تاريخ التفاعل: ${interaction.dateString}", fontSize = 10.sp, color = SlateSecondary)
                Text("المسؤول: ${interaction.salesRepName}", fontSize = 10.sp, color = SlateSecondary)
            }
        }
    }
}

@Composable
fun SupplierCardItem(supplier: Supplier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCardLight),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(TealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.LocalShipping, contentDescription = "Supplier", tint = TealPrimary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(supplier.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimaryDark)
                        Text("${supplier.companyName} • ${supplier.phone}", fontSize = 11.sp, color = SlateSecondary)
                    }
                }

                Surface(shape = RoundedCornerShape(8.dp), color = TealContainer) {
                    Text(
                        text = supplier.supplyType,
                        fontSize = 10.sp,
                        color = OnTealContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("المقر والتسليم: ${supplier.address}", fontSize = 11.sp, color = TextPrimaryDark)
        }
    }
}

@Composable
fun AddCustomerCrmDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, company: String, phone: String, email: String, address: String, category: String, box: String, salting: String, schedule: String, notes: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("VIP - دائمون") }
    var box by remember { mutableStateOf("صندوق 5 كجم (جامبو)") }
    var salting by remember { mutableStateOf("رنجة دلعة (ملح 3.5%)") }
    var schedule by remember { mutableStateOf("مرتان أسبوعياً") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة ملف عميل جديد بالـ CRM", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم العميل / المسؤول") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("اسم المحل / السلسلة التجارية") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("الهاتف") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("البريد الإلكتروني") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("العنوان والمدينة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("التصنيف (VIP - دائمون, كبار التجار)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = box, onValueChange = { box = it }, label = { Text("المقاس والتغليف المفضل") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = salting, onValueChange = { salting = it }, label = { Text("درجة الملوحة المفضلة") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotEmpty()) onConfirm(name, company, phone, email, address, category, box, salting, schedule, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("حفظ العميل")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun EditCustomerPreferencesDialog(
    customer: Customer,
    onDismiss: () -> Unit,
    onConfirm: (category: String, box: String, salting: String, schedule: String, notes: String) -> Unit
) {
    var category by remember { mutableStateOf(customer.category) }
    var box by remember { mutableStateOf(customer.preferredBoxSize) }
    var salting by remember { mutableStateOf(customer.preferredSaltingLevel) }
    var schedule by remember { mutableStateOf(customer.deliverySchedule) }
    var notes by remember { mutableStateOf(customer.notes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل تفضيلات وتصنيف (${customer.name})", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("تصنيف العميل") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = box, onValueChange = { box = it }, label = { Text("مقاس التعبئة المفضل") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = salting, onValueChange = { salting = it }, label = { Text("درجة الملوحة المفضلة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("جدول التسليم والتوزيع") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("ملاحظات خاصة") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(category, box, salting, schedule, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("تحديث التفضيلات")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun LogInteractionDialog(
    customers: List<Customer>,
    preSelectedCustomer: Customer?,
    onDismiss: () -> Unit,
    onConfirm: (cId: Int, cName: String, type: String, summary: String, salesRep: String, followUp: Boolean) -> Unit
) {
    var selectedCustomerName by remember { mutableStateOf(preSelectedCustomer?.name ?: customers.firstOrNull()?.name ?: "") }
    var selectedCustomerId by remember { mutableStateOf(preSelectedCustomer?.id ?: customers.firstOrNull()?.id ?: 1) }
    var type by remember { mutableStateOf("مكالمة مبيعات") }
    var summary by remember { mutableStateOf("تأكيد طلب الأوردر القادم لموسم الأعياد") }
    var salesRep by remember { mutableStateOf("كابتن/ إسلام فاروق") }
    var followUp by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("توثيق تفاعل / اتصال مع عميل", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = selectedCustomerName, onValueChange = { selectedCustomerName = it }, label = { Text("اسم العميل") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("نوع التفاعل (مكالمة, زيارة, طلب, شكوى)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("ملخص ومحتوى التواصل") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = salesRep, onValueChange = { salesRep = it }, label = { Text("مسؤول المبيعات") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = followUp, onCheckedChange = { followUp = it })
                    Text("يتطلب متابعة لاحقة 📌", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedCustomerName.isNotEmpty()) {
                        onConfirm(selectedCustomerId, selectedCustomerName, type, summary, salesRep, followUp)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("توثيق التفاعل")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun AddSupplierDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, company: String, phone: String, address: String, supplyType: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var supplyType by remember { mutableStateOf("أسماك طازجة") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة مورد جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم المورد المسؤول") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("اسم شركة التوريد") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("رقم الهاتف") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("الموقع / العنوان") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = supplyType, onValueChange = { supplyType = it }, label = { Text("نوع التوريد (أسماك خام, ملح, كرتون)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotEmpty()) onConfirm(name, company, phone, address, supplyType) },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("حفظ المورد")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
