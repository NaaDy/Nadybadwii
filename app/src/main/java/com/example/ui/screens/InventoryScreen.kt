package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.data.model.Product
import com.example.ui.theme.*
import com.example.ui.viewmodel.FactoryViewModel

@Composable
fun InventoryScreen(
    viewModel: FactoryViewModel,
    modifier: Modifier = Modifier
) {
    val products by viewModel.allProducts.collectAsState()
    val lowStock by viewModel.lowStockProducts.collectAsState()
    val warehouses by viewModel.allWarehouses.collectAsState()
    val selectedWarehouseId by viewModel.selectedWarehouseId.collectAsState()

    var selectedCategory by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val categories = listOf("الكل", "رنجة فاخرة", "بطارخ", "منتجات خاصة", "مواد خام", "تعبئة وتغليف")

    val filteredProducts = products.filter { product ->
        val matchesWarehouse = selectedWarehouseId == 0 || product.warehouseId == selectedWarehouseId
        val matchesCategory = selectedCategory == "الكل" || product.category == selectedCategory
        val matchesSearch = searchQuery.isEmpty() ||
                product.name.contains(searchQuery, ignoreCase = true) ||
                product.code.contains(searchQuery, ignoreCase = true)
        matchesWarehouse && matchesCategory && matchesSearch
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = TealPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة صنف")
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
            // Header & Auto Audit Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "المخزون وتعدد الفروع والمخازن 📦",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                    )
                    Text(
                        text = "إجمالي الأصناف: ${products.size} • تحذيرات المخزون: ${lowStock.size}",
                        fontSize = 11.sp,
                        color = SlateSecondary
                    )
                }

                Button(
                    onClick = { viewModel.runAutoInventoryCheck() },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FactCheck,
                        contentDescription = "Audit",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("جرد تلقائي", fontSize = 11.sp)
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("بحث عن صنف بالاسم أو الكود...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                } else null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Warehouses / Branches Filter
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedWarehouseId == 0,
                        onClick = { viewModel.setSelectedWarehouse(0) },
                        label = { Text("جميع الفروع والمخازن") }
                    )
                }
                items(warehouses) { warehouse ->
                    FilterChip(
                        selected = selectedWarehouseId == warehouse.id,
                        onClick = { viewModel.setSelectedWarehouse(warehouse.id) },
                        label = { Text(warehouse.name) }
                    )
                }
            }

            // Categories Filter
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberGold500,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Products Grid
            if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("لا توجد أصناف مطابقة للبحث", color = Color.Gray)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredProducts) { product ->
                        ProductCard(
                            product = product,
                            warehouseName = warehouses.find { it.id == product.warehouseId }?.name ?: "المصنع"
                        )
                    }
                }
            }
        }
    }

    // Add Product Dialog
    if (showAddDialog) {
        AddProductDialog(
            warehouses = warehouses,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, cat, unit, price, cost, stock, threshold, wId ->
                viewModel.addProduct(name, cat, unit, price, cost, stock, threshold, wId)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun ProductCard(product: Product, warehouseName: String) {
    val isLowStock = product.stockQuantity <= product.minStockThreshold

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isLowStock) AlertContainer else SurfaceCardLight
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isLowStock) CoralExpense else BorderSlate),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = TealPrimary
                ) {
                    Text(
                        text = product.code,
                        fontSize = 10.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                if (isLowStock) {
                    Surface(
                        shape = CircleShape,
                        color = CoralExpense
                    ) {
                        Text(
                            text = "منخفض جداً!",
                            fontSize = 9.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${product.category} • $warehouseName",
                fontSize = 11.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("الكمية بالمخزن", fontSize = 10.sp, color = Color.Gray)
                    Text(
                        text = "${product.stockQuantity} ${product.unit}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isLowStock) CoralExpense else MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("سعر البيع", fontSize = 10.sp, color = Color.Gray)
                    Text(
                        text = "${product.unitPrice} ج.م",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = AmberGold600
                    )
                }
            }
        }
    }
}

@Composable
fun AddProductDialog(
    warehouses: List<com.example.data.model.Warehouse>,
    onDismiss: () -> Unit,
    onConfirm: (name: String, category: String, unit: String, price: Double, cost: Double, stock: Int, threshold: Int, warehouseId: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("رنجة فاخرة") }
    var unit by remember { mutableStateOf("صندوق 5 كجم") }
    var priceStr by remember { mutableStateOf("450") }
    var costStr by remember { mutableStateOf("320") }
    var stockStr by remember { mutableStateOf("100") }
    var thresholdStr by remember { mutableStateOf("30") }
    var selectedWarehouseId by remember { mutableStateOf(warehouses.firstOrNull()?.id ?: 1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة صنف جديد للمخزون", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الصنف / المنتج") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("التصنيف (مثال: رنجة سوبر, بطارخ, خامات)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("وحدة القياس (صندوق, كيلو, برطمان)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("سعر البيع") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = costStr,
                        onValueChange = { costStr = it },
                        label = { Text("سعر التكلفة") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockStr,
                        onValueChange = { stockStr = it },
                        label = { Text("الكمية") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = thresholdStr,
                        onValueChange = { thresholdStr = it },
                        label = { Text("حد التنبيه الأدنى") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotEmpty()) {
                        onConfirm(
                            name,
                            category,
                            unit,
                            priceStr.toDoubleOrNull() ?: 0.0,
                            costStr.toDoubleOrNull() ?: 0.0,
                            stockStr.toIntOrNull() ?: 0,
                            thresholdStr.toIntOrNull() ?: 10,
                            selectedWarehouseId
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold600)
            ) {
                Text("حفظ الصنف")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
