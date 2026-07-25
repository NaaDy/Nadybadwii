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
import com.example.data.model.WorkerTask
import com.example.ui.theme.*
import com.example.ui.viewmodel.FactoryViewModel

@Composable
fun WorkerPortalScreen(
    viewModel: FactoryViewModel,
    modifier: Modifier = Modifier
) {
    val workers by viewModel.allWorkers.collectAsState()
    val workerTasks by viewModel.allWorkerTasks.collectAsState()

    var selectedWorkerName by remember { mutableStateOf(workers.firstOrNull()?.name ?: "إبراهيم العربي") }
    var selectedTaskType by remember { mutableStateOf("تمليح الأسماك") }
    var batchNumber by remember { mutableStateOf("BATCH-" + (800..899).random()) }
    var quantityStr by remember { mutableStateOf("2.5") }
    var unitStr by remember { mutableStateOf("طن أسماك") }
    var notes by remember { mutableStateOf("تمت الملاحظة وتأكيد معايير الجودة") }

    val taskTypes = listOf("تمليح الأسماك", "أفران التدخين", "التغليف الحراري", "تنظيف وجرف", "تعبئة الصناديق")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Navy800),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "تطبيق العمال للشيفت اليومي 👷‍♂️",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "واجهة مخصصة لتسجيل الدُفعات والمهام المباشرة من أرض المصنع",
                                fontSize = 12.sp,
                                color = Color.LightGray
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = EmeraldProfit
                        ) {
                            Text(
                                text = "الشيفت: نشط 🟢",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Direct Task Logger Form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "تسجيل مهمة إنتاج جديدة 📝",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    // Select Worker
                    Text("اختر اسم العامل / الفني:", fontSize = 12.sp, color = Color.Gray)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(workers) { wrk ->
                            FilterChip(
                                selected = selectedWorkerName == wrk.name,
                                onClick = { selectedWorkerName = wrk.name },
                                label = { Text("${wrk.name} (${wrk.roleTitle})") }
                            )
                        }
                    }

                    // Task Type Chips
                    Text("نوع العملية في الخط الإنتاجي:", fontSize = 12.sp, color = Color.Gray)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(taskTypes) { tType ->
                            FilterChip(
                                selected = selectedTaskType == tType,
                                onClick = { selectedTaskType = tType },
                                label = { Text(tType) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberGold500,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // Batch and Quantity
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = batchNumber,
                            onValueChange = { batchNumber = it },
                            label = { Text("رقم الدُفعة (Batch)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = quantityStr,
                            onValueChange = { quantityStr = it },
                            label = { Text("الكمية المنجزة") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = unitStr,
                        onValueChange = { unitStr = it },
                        label = { Text("وحدة القياس (طن, صندوق, برطمان)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("ملاحظات خط الإنتاج والجودة") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val qty = quantityStr.toDoubleOrNull() ?: 1.0
                            viewModel.logWorkerTask(
                                workerName = selectedWorkerName,
                                taskType = selectedTaskType,
                                batchNumber = batchNumber,
                                quantity = qty,
                                unit = unitStr,
                                notes = notes
                            )
                            // Reset batch number for next entry
                            batchNumber = "BATCH-" + (800..899).random()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldProfit),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("حفظ وتسجيل المهمة فورياً 🟢", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Recent Logged Tasks Header
        item {
            Text(
                text = "سجل المهام اليومية في صالة المصنع 📋",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        // List of Logged Tasks
        items(workerTasks) { task ->
            WorkerTaskRow(task = task)
        }
    }
}

@Composable
fun WorkerTaskRow(task: WorkerTask) {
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
                        .background(AmberGold500.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PrecisionManufacturing,
                        contentDescription = "Task",
                        tint = AmberGold600
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "${task.taskType} - ${task.workerName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "دُفعة: ${task.batchNumber} • ${task.quantity} ${task.unit}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (task.notes.isNotEmpty()) {
                        Text(
                            text = task.notes,
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = EmeraldProfit.copy(alpha = 0.15f)
            ) {
                Text(
                    text = task.status,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldProfit,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
