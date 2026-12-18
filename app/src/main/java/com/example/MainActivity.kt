package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.OrderEntity
import com.example.ui.BakeryUiEvent
import com.example.ui.BakeryViewModel
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.OrderDetailsActionDialog
import com.example.ui.components.ReceiptPreviewDialog
import com.example.ui.components.RemindersBottomSheet
import com.example.ui.screens.BackupAndSettingsScreen
import com.example.ui.screens.BuyAndSellScreen
import com.example.ui.screens.BuySellTab
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.OrderHistoryScreen
import com.example.ui.theme.PoonamCakeTheme
import com.example.util.NotificationHelper
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable object DashboardRoute
@Serializable object BuySellRoute
@Serializable object OrdersRoute
@Serializable object BackupRoute

private data class NavItem(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_ITEMS = listOf(
    NavItem(DashboardRoute, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItem(BuySellRoute, "Buy & Sell", Icons.Rounded.PointOfSale, Icons.Outlined.PointOfSale, "nav_pos"),
    NavItem(OrdersRoute, "Orders", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_orders"),
    NavItem(BackupRoute, "Backup", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_backup")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)
        setContent {
            PoonamCakeTheme {
                PoonamCakeApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoonamCakeApp(
    viewModel: BakeryViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val products by viewModel.products.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val cartState by viewModel.cartState.collectAsStateWithLifecycle()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsStateWithLifecycle()

    var selectedBuySellTab by remember { mutableStateOf(BuySellTab.POS) }
    var showGlobalScanner by remember { mutableStateOf(false) }
    var showRemindersSheet by remember { mutableStateOf(false) }
    var receiptOrder by remember { mutableStateOf<OrderEntity?>(null) }
    var detailOrder by remember { mutableStateOf<OrderEntity?>(null) }
    var unmatchedBarcodeDialog by remember { mutableStateOf<String?>(null) }
    var prefillBarcodeForNewItem by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.enableNotificationsAndTriggerNow()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Notification permission denied; in-app alerts remain active.")
            }
        }
    }

    val requestEnableNotifications = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.enableNotificationsAndTriggerNow()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is BakeryUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is BakeryUiEvent.OpenReceipt -> receiptOrder = event.order
                is BakeryUiEvent.OpenOrderDetails -> detailOrder = event.order
                is BakeryUiEvent.UnmatchedBarcode -> unmatchedBarcodeDialog = event.code
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val navigateToRoute: (Any) -> Unit = { target ->
        navController.navigate(target) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Poonam Cake",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    actions = {
                        IconButton(
                            onClick = { showGlobalScanner = true },
                            modifier = Modifier.testTag("topbar_scan_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCodeScanner,
                                contentDescription = "Scan barcode"
                            )
                        }
                        IconButton(
                            onClick = { showRemindersSheet = true },
                            modifier = Modifier.testTag("topbar_bell_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (summary.pendingCakesTodayCount > 0) {
                                        Badge {
                                            Text(summary.pendingCakesTodayCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Today's delivery reminders"
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToRoute(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToRoute(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = DashboardRoute
                    ) {
                        composable<DashboardRoute> {
                            DashboardScreen(
                                summary = summary,
                                notificationsEnabled = notificationsEnabled,
                                isWideScreen = isWideScreen,
                                onEnableNotificationsClick = requestEnableNotifications,
                                onTriggerRemindersClick = { viewModel.triggerReminderNotificationsNow() },
                                onOpenNewBill = {
                                    selectedBuySellTab = BuySellTab.POS
                                    navigateToRoute(BuySellRoute)
                                },
                                onOpenScanner = { showGlobalScanner = true },
                                onOpenExpenses = {
                                    selectedBuySellTab = BuySellTab.EXPENSES
                                    navigateToRoute(BuySellRoute)
                                },
                                onOpenOrderDetails = { detailOrder = it },
                                onMarkOrderStatus = { order, status ->
                                    viewModel.updateOrderStatus(order, status)
                                },
                                onOpenRemindersSheet = { showRemindersSheet = true }
                            )
                        }

                        composable<BuySellRoute> {
                            BuyAndSellScreen(
                                selectedTab = selectedBuySellTab,
                                onSelectTab = { selectedBuySellTab = it },
                                products = products,
                                expenses = expenses,
                                cartState = cartState,
                                isWideScreen = isWideScreen,
                                prefillBarcodeForNewProduct = prefillBarcodeForNewItem,
                                onClearPrefillBarcode = { prefillBarcodeForNewItem = null },
                                onAddProductToCart = { product ->
                                    viewModel.addProductToCart(product)
                                },
                                onAddCustomCakeToCart = { name, weight, price, note ->
                                    viewModel.addCustomCakeToCart(name, weight, price, note)
                                },
                                onUpdateCartItemQty = { id, delta ->
                                    viewModel.updateCartItemQuantity(id, delta)
                                },
                                onUpdateCartCustomer = { name, phone ->
                                    viewModel.updateCartCustomer(name, phone)
                                },
                                onUpdateCartDiscount = { type, input ->
                                    viewModel.updateCartDiscount(type, input)
                                },
                                onUpdateCartPayment = { status, adv ->
                                    viewModel.updateCartPayment(status, adv)
                                },
                                onUpdateCartDates = { ord, del, time, sched ->
                                    viewModel.updateCartDates(ord, del, time, sched)
                                },
                                onUpdateCartNotes = { viewModel.updateCartNotes(it) },
                                onClearCart = { viewModel.clearCart() },
                                onCheckoutCart = { viewModel.checkoutCart() },
                                onOpenScanner = { showGlobalScanner = true },
                                onSaveProduct = { id, name, cat, price, stock, barcode, unit, custom ->
                                    viewModel.saveProduct(id, name, cat, price, stock, barcode, unit, custom)
                                },
                                onDeleteProduct = { viewModel.deleteProduct(it) },
                                onAddExpense = { item, cat, sup, cost, date, notes ->
                                    viewModel.addExpense(item, cat, sup, cost, date, notes)
                                },
                                onDeleteExpense = { viewModel.deleteExpense(it) }
                            )
                        }

                        composable<OrdersRoute> {
                            OrderHistoryScreen(
                                orders = orders,
                                onOpenOrderDetails = { detailOrder = it },
                                onOpenReceipt = { receiptOrder = it },
                                onOpenScanner = { showGlobalScanner = true }
                            )
                        }

                        composable<BackupRoute> {
                            BackupAndSettingsScreen(
                                productCount = products.size,
                                orderCount = orders.size,
                                expenseCount = expenses.size,
                                notificationsEnabled = notificationsEnabled,
                                onEnableNotifications = requestEnableNotifications,
                                onTriggerReminders = { viewModel.triggerReminderNotificationsNow() },
                                onExportBackupJson = { viewModel.exportBackupJson() },
                                onRestoreBackupJson = { viewModel.restoreBackupJson(it) },
                                onLoadSampleData = { viewModel.loadSampleData() },
                                onClearAllData = { viewModel.clearAllData() },
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGlobalScanner) {
        BarcodeScannerDialog(
            onCodeDetected = { code ->
                viewModel.handleScannedOrEnteredBarcode(code)
            },
            onDismiss = { showGlobalScanner = false }
        )
    }

    if (showRemindersSheet) {
        RemindersBottomSheet(
            alerts = summary.activeReminderAlerts,
            notificationsEnabled = notificationsEnabled,
            onEnableNotifications = requestEnableNotifications,
            onSelectOrder = { orderId ->
                showRemindersSheet = false
                orders.firstOrNull { it.id == orderId }?.let { detailOrder = it }
            },
            onDismiss = { showRemindersSheet = false }
        )
    }

    receiptOrder?.let { order ->
        ReceiptPreviewDialog(
            order = order,
            onDismiss = { receiptOrder = null }
        )
    }

    detailOrder?.let { order ->
        val freshOrder = orders.firstOrNull { it.id == order.id } ?: order
        OrderDetailsActionDialog(
            order = freshOrder,
            onDismiss = { detailOrder = null },
            onUpdateStatus = { newStatus ->
                viewModel.updateOrderStatus(freshOrder, newStatus)
            },
            onMarkPaid = {
                viewModel.markOrderPaid(freshOrder)
            },
            onOpenReceipt = {
                detailOrder = null
                receiptOrder = freshOrder
            }
        )
    }

    unmatchedBarcodeDialog?.let { unknownCode ->
        AlertDialog(
            onDismissRequest = { unmatchedBarcodeDialog = null },
            title = { Text("Barcode Not Found") },
            text = {
                Text("No inventory item or cake order matched \"$unknownCode\". Would you like to register this barcode as a new product?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        unmatchedBarcodeDialog = null
                        prefillBarcodeForNewItem = unknownCode
                        selectedBuySellTab = BuySellTab.INVENTORY
                        navigateToRoute(BuySellRoute)
                    }
                ) {
                    Text("Add to Inventory")
                }
            },
            dismissButton = {
                TextButton(onClick = { unmatchedBarcodeDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
