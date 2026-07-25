package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.FactoryViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: FactoryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val language by viewModel.language.collectAsState()
            val layoutDirection = if (language == "AR") LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                RengaawyTheme {
                    MainAppContent(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: FactoryViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val notifications by viewModel.allNotifications.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    val context = LocalContext.current
    val unreadNotifsCount = notifications.count { !it.isRead }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = TealPrimary,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("ر", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                        Column {
                            Text(
                                text = "رنجاوي",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = TextPrimaryDark
                            )
                            Text(
                                text = "إدارة المصنع الذكية • $userRole",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = SlateSecondary
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.setTab(AppTab.NOTIFICATIONS) }) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifsCount > 0) {
                                    Badge(containerColor = CoralExpense) {
                                        Text("$unreadNotifsCount", color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = TextPrimaryDark
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceCardLight
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceCardLight,
                contentColor = TextPrimaryDark,
                tonalElevation = 4.dp
            ) {
                NavItem(
                    label = "الرئيسية",
                    icon = Icons.Default.Home,
                    selected = currentTab == AppTab.DASHBOARD,
                    onClick = { viewModel.setTab(AppTab.DASHBOARD) }
                )
                NavItem(
                    label = "المخزون",
                    icon = Icons.Default.Inventory2,
                    selected = currentTab == AppTab.INVENTORY,
                    onClick = { viewModel.setTab(AppTab.INVENTORY) }
                )
                NavItem(
                    label = "الإنتاج",
                    icon = Icons.Default.PrecisionManufacturing,
                    selected = currentTab == AppTab.PRODUCTION_TRACKING,
                    onClick = { viewModel.setTab(AppTab.PRODUCTION_TRACKING) }
                )
                NavItem(
                    label = "المحاسبة",
                    icon = Icons.Default.AccountBalanceWallet,
                    selected = currentTab == AppTab.ACCOUNTING,
                    onClick = { viewModel.setTab(AppTab.ACCOUNTING) }
                )
                NavItem(
                    label = "الفواتير",
                    icon = Icons.Default.ReceiptLong,
                    selected = currentTab == AppTab.INVOICES,
                    onClick = { viewModel.setTab(AppTab.INVOICES) }
                )
                NavItem(
                    label = "العمال",
                    icon = Icons.Default.Engineering,
                    selected = currentTab == AppTab.WORKER_PORTAL,
                    onClick = { viewModel.setTab(AppTab.WORKER_PORTAL) }
                )
                NavItem(
                    label = "الشحنات",
                    icon = Icons.Default.LocalShipping,
                    selected = currentTab == AppTab.SHIPMENTS,
                    onClick = { viewModel.setTab(AppTab.SHIPMENTS) }
                )
                NavItem(
                    label = "العملاء CRM",
                    icon = Icons.Default.SupportAgent,
                    selected = currentTab == AppTab.CONTACTS,
                    onClick = { viewModel.setTab(AppTab.CONTACTS) }
                )
            }
        }
    ) { paddingValues ->
        Crossfade(
            targetState = currentTab,
            modifier = Modifier.padding(paddingValues),
            label = "ScreenTransition"
        ) { tab ->
            when (tab) {
                AppTab.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                AppTab.INVENTORY -> InventoryScreen(viewModel = viewModel)
                AppTab.PRODUCTION_TRACKING -> ProductionScreen(viewModel = viewModel)
                AppTab.ACCOUNTING -> AccountingScreen(viewModel = viewModel)
                AppTab.INVOICES -> InvoiceScreen(viewModel = viewModel)
                AppTab.WORKER_PORTAL -> WorkerPortalScreen(viewModel = viewModel)
                AppTab.SHIPMENTS -> ShipmentsScreen(viewModel = viewModel)
                AppTab.CONTACTS -> ContactsScreen(viewModel = viewModel)
                AppTab.NOTIFICATIONS -> NotificationsScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun RowScope.NavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = TealPrimary,
            selectedTextColor = TealPrimary,
            indicatorColor = TealContainer,
            unselectedIconColor = SlateSecondary,
            unselectedTextColor = SlateSecondary
        )
    )
}
