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
import com.example.data.model.ProductionBatch
import com.example.data.model.ProductionStageLog
import com.example.data.model.RawMaterialIntake
import com.example.ui.theme.*
import com.example.ui.viewmodel.FactoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductionScreen(
    viewModel: FactoryViewModel,
    modifier: Modifier = Modifier
) {
    val rawMaterials by viewModel.allRawMaterialIntakes.collectAsState()
    val productionBatches by viewModel.allProductionBatches.collectAsState()
    val stageLogs by viewModel.allProductionStageLogs.collectAsState()

    var selectedTab by remember { mutableStateOf("دفعات الإنتاج والربط") } // دفعات الإنتاج والربط, استلام المواد الخام, مراحل المعالجة والكفاءة

    var showAddRawMaterialDialog by remember { mutableStateOf(false) }
    var showAddBatchDialog by remember { mutableStateOf(false) }
    var showAddStageLogDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        "استلام المواد الخام" -> showAddRawMaterialDialog = true
                        "دفعات الإنتاج والربط" -> showAddBatchDialog = true
                        else -> showAddStageLogDialog = true
                    }
                },
                containerColor = TealPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة")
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
            // Screen Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "نظام تتبع الإنتاج وكفاءة المراحل 🏭",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    )
                    Text(
                        text = "ربط المنتج النهائي بالخام وتتبع كفاءة التمليح والتدخين والتعبئة",
                        fontSize = 11.sp,
                        color = SlateSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TealContainer
                ) {
                    Text(
                        text = "كفاءة المصنع: 96.5%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnTealContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // High Density KPI Summary Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiMiniSummaryCard(
                    title = "خام الأسماك",
                    value = "${rawMaterials.filter { it.category.contains("أسماك") }.sumOf { it.quantity }} طن",
                    icon = Icons.Default.SetMeal,
                    color = TealPrimary,
                    modifier = Modifier.weight(1f)
                )

                KpiMiniSummaryCard(
                    title = "دُفعات الإنتاج",
                    value = "${productionBatches.size} دُفعة",
                    icon = Icons.Default.PrecisionManufacturing,
                    color = BlueIconText,
                    modifier = Modifier.weight(1f)
                )

                KpiMiniSummaryCard(
                    title = "مراحل المسجلة",
                    value = "${stageLogs.size} مرحلة",
                    icon = Icons.Default.Timeline,
                    color = EmeraldProfit,
                    modifier = Modifier.weight(1f)
                )
            }

            // Tabs Selector
            TabRow(
                selectedTabIndex = when (selectedTab) {
                    "دفعات الإنتاج والربط" -> 0
                    "استلام المواد الخام" -> 1
                    else -> 2
                },
                containerColor = SurfaceCardLight,
                contentColor = TealPrimary
            ) {
                Tab(
                    selected = selectedTab == "دفعات الإنتاج والربط",
                    onClick = { selectedTab = "دفعات الإنتاج والربط" },
                    text = { Text("الدُفعات والربط (${productionBatches.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == "استلام المواد الخام",
                    onClick = { selectedTab = "استلام المواد الخام" },
                    text = { Text("المواد الخام (${rawMaterials.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == "مراحل المعالجة والكفاءة",
                    onClick = { selectedTab = "مراحل المعالجة والكفاءة" },
                    text = { Text("مراحل المعالجة (${stageLogs.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }

            // Tab Contents
            when (selectedTab) {
                "دفعات الإنتاج والربط" -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Custom Stage Efficiency Chart Card
                        item {
                            StageEfficiencyChartCard(stageLogs = stageLogs)
                        }

                        item {
                            Text(
                                text = "دُفعات الإنتاج وربط المنتج النهائي بالخام 🔗",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                        }

                        items(productionBatches) { batch ->
                            ProductionBatchCard(batch = batch)
                        }
                    }
                }

                "استلام المواد الخام" -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(rawMaterials) { material ->
                            RawMaterialIntakeCard(material = material)
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        item {
                            ProductionProcessPipelineHeader()
                        }

                        items(stageLogs) { log ->
                            ProductionStageLogCard(log = log)
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (showAddRawMaterialDialog) {
        AddRawMaterialDialog(
            onDismiss = { showAddRawMaterialDialog = false },
            onConfirm = { bNum, name, cat, supplier, qty, unit, grade, notes ->
                viewModel.addRawMaterialIntake(bNum, name, cat, supplier, qty, unit, grade, notes)
                showAddRawMaterialDialog = false
            }
        )
    }

    if (showAddBatchDialog) {
        AddBatchDialog(
            rawMaterials = rawMaterials,
            onDismiss = { showAddBatchDialog = false },
            onConfirm = { bCode, prodName, fishRef, saltRef, spiceRef, fishQty, saltQty, finishedQty, expYield, actYield, eff ->
                viewModel.addProductionBatch(bCode, prodName, fishRef, saltRef, spiceRef, fishQty, saltQty, finishedQty, expYield, actYield, eff)
                showAddBatchDialog = false
            }
        )
    }

    if (showAddStageLogDialog) {
        AddStageLogDialog(
            batches = productionBatches,
            onDismiss = { showAddStageLogDialog = false },
            onConfirm = { bCode, stage, operator, start, end, inQty, outQty, eff, loss, temp, salting, status, notes ->
                viewModel.addProductionStageLog(bCode, stage, operator, start, end, inQty, outQty, eff, loss, temp, salting, status, notes)
                showAddStageLogDialog = false
            }
        )
    }
}

@Composable
fun KpiMiniSummaryCard(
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
                Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
            }
        }
    }
}

@Composable
fun StageEfficiencyChartCard(stageLogs: List<ProductionStageLog>) {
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
                Column {
                    Text(
                        text = "مؤشر كفاءة مراحل الإنتاج والتصنيع 📊",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                    Text(
                        text = "قياس كفاءة كل مرحلة ونسبة الهدر المسموح بها",
                        fontSize = 10.sp,
                        color = SlateSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmeraldLight
                ) {
                    Text(
                        text = "نسبة الهدر العامة: 2.1%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldProfit,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Custom High-Density Stage Efficiency Visual Bar Chart
            val stages = listOf(
                "فحص الخام" to 99.0f,
                "التنظيف" to 96.5f,
                "التمليح" to 98.4f,
                "التدخين" to 96.2f,
                "التعبئة" to 99.4f
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                stages.forEach { (stageName, eff) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stageName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimaryDark,
                            modifier = Modifier.width(70.dp)
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(BorderSlate)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(eff / 100f)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(
                                        if (eff >= 97f) TealPrimary else AmberGold500
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "${String.format("%.1f", eff)}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealPrimary,
                            modifier = Modifier.width(42.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductionBatchCard(batch: ProductionBatch) {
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
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TealContainer
                    ) {
                        Text(
                            text = batch.batchCode,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnTealContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = batch.targetProductName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldLight
                ) {
                    Text(
                        text = "الكفاءة: ${batch.overallEfficiency}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldProfit,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Raw Material Linkage Box (ربط المواد الخام)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SurfaceLight,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "ربط وتتبع المواد الخام المستخدمة 🔗",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RawChip(label = "🐟 أسماك: ${batch.fishBatchRef} (${batch.usedFishQty} طن)")
                        RawChip(label = "🧂 ملح: ${batch.saltBatchRef} (${batch.usedSaltQty} كجم)")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    RawChip(label = "🌿 بهارات وتوابل: ${batch.spicesBatchRef}")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "كمية الإنتاج النهائي: ${batch.finishedQuantity} ${batch.finishedUnit}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )
                Text(
                    text = "العائد المتوقع: ${batch.expectedYield}% • الفعلي: ${batch.actualYield}%",
                    fontSize = 11.sp,
                    color = SlateSecondary
                )
            }
        }
    }
}

@Composable
fun RawChip(label: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = BlueIconBg
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = BlueIconText,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun RawMaterialIntakeCard(material: RawMaterialIntake) {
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
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(TealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                material.category.contains("أسماك") -> Icons.Default.SetMeal
                                material.category.contains("ملح") -> Icons.Default.Grain
                                material.category.contains("بهارات") -> Icons.Default.Category
                                else -> Icons.Default.Inventory2
                            },
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(material.materialName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                        Text("${material.category} • المورد: ${material.supplierName}", fontSize = 10.sp, color = SlateSecondary)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = IndigoContainer
                ) {
                    Text(
                        text = material.qualityGrade,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnIndigoContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "رقم الدفعة الخام: ${material.batchNumber}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealPrimary
                )
                Text(
                    text = "الكمية المستلمة: ${material.quantity} ${material.unit}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )
            }

            if (material.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("ملاحظات الجودة: ${material.notes}", fontSize = 10.sp, color = SlateSecondary)
            }
        }
    }
}

@Composable
fun ProductionProcessPipelineHeader() {
    Card(
        colors = CardDefaults.cardColors(containerColor = IndigoContainer),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "خطوات مرحلة المعالجة بمصنع الرنجة 🔄",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = OnIndigoContainer
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PipelineStepItem("1. فحص الخام")
                Text("➔", fontSize = 10.sp, color = OnIndigoContainer)
                PipelineStepItem("2. التنظيف")
                Text("➔", fontSize = 10.sp, color = OnIndigoContainer)
                PipelineStepItem("3. التمليح")
                Text("➔", fontSize = 10.sp, color = OnIndigoContainer)
                PipelineStepItem("4. التدخين")
                Text("➔", fontSize = 10.sp, color = OnIndigoContainer)
                PipelineStepItem("5. التعبئة")
            }
        }
    }
}

@Composable
fun PipelineStepItem(title: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color.White
    ) {
        Text(
            text = title,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = OnIndigoContainer,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ProductionStageLogCard(log: ProductionStageLog) {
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
                            text = log.stageName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnTealContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("الدفعة: ${log.batchCode}", fontSize = 11.sp, color = SlateSecondary)
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmeraldLight
                ) {
                    Text(
                        text = "كفاءة: ${log.stageEfficiency}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldProfit,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("المسؤول: ${log.operatorName}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                Text("التوقيت: ${log.startTime} - ${log.endTime}", fontSize = 10.sp, color = SlateSecondary)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("المدخلات: ${log.inputQty} كجم • المخرجات: ${log.outputQty} كجم", fontSize = 11.sp, color = TextPrimaryDark)
                Text("نسبة الهدر: ${log.lossPercent}%", fontSize = 11.sp, color = CoralExpense, fontWeight = FontWeight.Bold)
            }

            if (log.temperature > 0 || log.saltingLevel.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (log.temperature > 0) {
                        RawChip(label = "🌡️ الحرارة: ${log.temperature}°C")
                    }
                    if (log.saltingLevel.isNotEmpty()) {
                        RawChip(label = "🧂 الملوحة: ${log.saltingLevel}")
                    }
                }
            }

            if (log.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("ملاحظات: ${log.notes}", fontSize = 10.sp, color = SlateSecondary)
            }
        }
    }
}

@Composable
fun AddRawMaterialDialog(
    onDismiss: () -> Unit,
    onConfirm: (bNum: String, name: String, cat: String, supplier: String, qty: Double, unit: String, grade: String, notes: String) -> Unit
) {
    var bNum by remember { mutableStateOf("RAW-FISH-2026-${(10..99).random()}") }
    var name by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("أسماك خام") }
    var supplier by remember { mutableStateOf("شركة النور للاستيراد") }
    var qty by remember { mutableStateOf("2.5") }
    var unit by remember { mutableStateOf("طن") }
    var grade by remember { mutableStateOf("ممتاز A+") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("استلام شحنة مواد خام جديدة", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = bNum, onValueChange = { bNum = it }, label = { Text("رقم الدفعة الخام") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم المادة الخام (أسماك, ملح, بهارات)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("الفئة (أسماك خام, ملح, تغليف)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = supplier, onValueChange = { supplier = it }, label = { Text("المورد") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("الكمية") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("الوحدة (طن, كجم)") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = grade, onValueChange = { grade = it }, label = { Text("درجة الجودة (A+, A, B)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("ملاحظات الاستلام") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotEmpty()) {
                        onConfirm(bNum, name, cat, supplier, qty.toDoubleOrNull() ?: 1.0, unit, grade, notes)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("حفظ الشحنة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun AddBatchDialog(
    rawMaterials: List<RawMaterialIntake>,
    onDismiss: () -> Unit,
    onConfirm: (bCode: String, prodName: String, fishRef: String, saltRef: String, spiceRef: String, fishQty: Double, saltQty: Double, finishedQty: Int, expYield: Double, actYield: Double, eff: Double) -> Unit
) {
    var bCode by remember { mutableStateOf("BATCH-2026-${(811..999).random()}") }
    var prodName by remember { mutableStateOf("رنجة سوبر جامبو (بطارخ مرملة)") }
    var fishRef by remember { mutableStateOf(rawMaterials.firstOrNull { it.category.contains("أسماك") }?.batchNumber ?: "RAW-FISH-2026-04") }
    var saltRef by remember { mutableStateOf(rawMaterials.firstOrNull { it.category.contains("ملح") }?.batchNumber ?: "SALT-MAR-302") }
    var spiceRef by remember { mutableStateOf("SPICE-MIX-101") }
    var fishQty by remember { mutableStateOf("2.0") }
    var saltQty by remember { mutableStateOf("120.0") }
    var finishedQty by remember { mutableStateOf("380") }
    var expYield by remember { mutableStateOf("95.0") }
    var actYield by remember { mutableStateOf("94.5") }
    var eff by remember { mutableStateOf("97.2") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اعتماد وتتبع دُفعة إنتاج جديدة", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = bCode, onValueChange = { bCode = it }, label = { Text("كود الدفعة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = prodName, onValueChange = { prodName = it }, label = { Text("المنتج النهائي") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = fishRef, onValueChange = { fishRef = it }, label = { Text("دفعة أسماك الخام المرتبطة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = saltRef, onValueChange = { saltRef = it }, label = { Text("دفعة الملح المرتبطة") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fishQty, onValueChange = { fishQty = it }, label = { Text("أسماك (طن)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = finishedQty, onValueChange = { finishedQty = it }, label = { Text("الإنتاج (صندوق)") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = actYield, onValueChange = { actYield = it }, label = { Text("العائد الفعلي %") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = eff, onValueChange = { eff = it }, label = { Text("الكفاءة العامة %") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(bCode, prodName, fishRef, saltRef, spiceRef, fishQty.toDoubleOrNull() ?: 2.0, saltQty.toDoubleOrNull() ?: 100.0, finishedQty.toIntOrNull() ?: 300, expYield.toDoubleOrNull() ?: 95.0, actYield.toDoubleOrNull() ?: 94.0, eff.toDoubleOrNull() ?: 96.0)
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("اعتماد الدفعة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun AddStageLogDialog(
    batches: List<ProductionBatch>,
    onDismiss: () -> Unit,
    onConfirm: (bCode: String, stage: String, operator: String, start: String, end: String, inQty: Double, outQty: Double, eff: Double, loss: Double, temp: Double, salting: String, status: String, notes: String) -> Unit
) {
    var bCode by remember { mutableStateOf(batches.firstOrNull()?.batchCode ?: "BATCH-2026-809") }
    var stage by remember { mutableStateOf("3. التمليح والكبس") }
    var operator by remember { mutableStateOf("إبراهيم العربي") }
    var start by remember { mutableStateOf("09:00 ص") }
    var end by remember { mutableStateOf("12:00 م") }
    var inQty by remember { mutableStateOf("1000.0") }
    var outQty by remember { mutableStateOf("970.0") }
    var eff by remember { mutableStateOf("97.0") }
    var loss by remember { mutableStateOf("3.0") }
    var temp by remember { mutableStateOf("6.0") }
    var salting by remember { mutableStateOf("دلعة (3.5%)") }
    var notes by remember { mutableStateOf("فحص درجة الملوحة والكبس المائي") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل كفاءة مرحلة معالجة", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = bCode, onValueChange = { bCode = it }, label = { Text("كود الدفعة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = stage, onValueChange = { stage = it }, label = { Text("اسم المرحلة (تنظيف, تمليح, تدخين, تعبئة)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = operator, onValueChange = { operator = it }, label = { Text("المسؤول / العامل") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = inQty, onValueChange = { inQty = it }, label = { Text("المدخلات (كجم)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = outQty, onValueChange = { outQty = it }, label = { Text("المخرجات (كجم)") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = eff, onValueChange = { eff = it }, label = { Text("الكفاءة %") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = temp, onValueChange = { temp = it }, label = { Text("الحرارة °C") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = salting, onValueChange = { salting = it }, label = { Text("درجة الملوحة") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("ملاحظات التشغيل") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(bCode, stage, operator, start, end, inQty.toDoubleOrNull() ?: 1000.0, outQty.toDoubleOrNull() ?: 970.0, eff.toDoubleOrNull() ?: 97.0, loss.toDoubleOrNull() ?: 3.0, temp.toDoubleOrNull() ?: 0.0, salting, "مطابقة للمواصفات", notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
            ) {
                Text("حفظ المرحلة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
