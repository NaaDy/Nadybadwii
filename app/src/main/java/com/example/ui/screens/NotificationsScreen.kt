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
import com.example.data.model.AppNotification
import com.example.ui.theme.*
import com.example.ui.viewmodel.FactoryViewModel

@Composable
fun NotificationsScreen(
    viewModel: FactoryViewModel,
    modifier: Modifier = Modifier
) {
    val notifications by viewModel.allNotifications.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val language by viewModel.language.collectAsState()
    val isSyncing by viewModel.isCloudSyncing.collectAsState()
    val lastSync by viewModel.lastSyncTime.collectAsState()

    val roles = listOf("مدير المصنع", "محاسب", "مندوب مبيعات", "عامل مصنع")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Text(
                text = "الإشعارات والصلاحيات والإعدادات 🔔",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        // Roles & Permissions Switcher Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "Role", tint = AmberGold600)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "إدارة صلاحيات المستخدمين والمسؤوليات 🔑",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "الدور الحالي النشط: $userRole",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        roles.forEach { r ->
                            FilterChip(
                                selected = userRole == r,
                                onClick = { viewModel.setUserRole(r) },
                                label = { Text(r, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Navy800,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Cloud Sync Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Navy800),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "نظام المزامنة السحابية ☁️",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "تحديث البيانات عبر الأجهزة أونلاين وأوفلاين (آخر مزامنة: $lastSync)",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }

                    Button(
                        onClick = { viewModel.triggerCloudSync() },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold500),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("مزامنة الآن", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Language Switcher Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = "Lang", tint = AmberGold600)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("تعدد اللغات (Multi-language Support)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("اللغة الحالية: ${if (language == "AR") "العربية (RTL)" else "English"}", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Switch(
                        checked = language == "AR",
                        onCheckedChange = { isAr ->
                            viewModel.setLanguage(if (isAr) "AR" else "EN")
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = AmberGold600)
                    )
                }
            }
        }

        // Notifications List Header
        item {
            Text(
                text = "مركز الإشعارات الفورية اللحظية 🔔",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        // Notification Rows
        items(notifications) { notif ->
            NotificationCardItem(
                notification = notif,
                onReadClick = { viewModel.markNotificationRead(notif.id) }
            )
        }
    }
}

@Composable
fun NotificationCardItem(
    notification: AppNotification,
    onReadClick: () -> Unit
) {
    val icon = when (notification.type) {
        "INVENTORY" -> Icons.Default.Inventory
        "FINANCE" -> Icons.Default.Payments
        "SHIPMENT" -> Icons.Default.LocalShipping
        else -> Icons.Default.Task
    }

    val iconColor = when (notification.type) {
        "INVENTORY" -> CoralExpense
        "FINANCE" -> EmeraldProfit
        "SHIPMENT" -> AmberGold600
        else -> Navy800
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) MaterialTheme.colorScheme.surface else iconColor.copy(alpha = 0.08f)
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onReadClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = "Icon", tint = iconColor)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(notification.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(notification.dateString, fontSize = 10.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(notification.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
