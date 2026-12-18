package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.ui.DashboardSummary
import com.example.ui.components.BakeryStatCard
import com.example.ui.components.InAppReminderBanner
import com.example.ui.components.OrderStatusPill
import com.example.ui.components.PaymentStatusPill
import com.example.ui.theme.BakerySuccess
import com.example.ui.theme.BakerySuccessContainer
import com.example.ui.theme.BakeryWarning
import com.example.ui.theme.BakeryWarningContainer
import com.example.ui.theme.JetBrainsMonoFont
import com.example.util.FormatUtils
import com.example.util.NotificationHelper

@Composable
fun DashboardScreen(
    summary: DashboardSummary,
    notificationsEnabled: Boolean,
    isWideScreen: Boolean,
    onEnableNotificationsClick: () -> Unit,
    onTriggerRemindersClick: () -> Unit,
    onOpenNewBill: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenExpenses: () -> Unit,
    onOpenOrderDetails: (OrderEntity) -> Unit,
    onMarkOrderStatus: (OrderEntity, OrderStatus) -> Unit,
    onOpenRemindersSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 920.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeroBakeryCard(
                        todaySales = summary.todaySales,
                        pendingCakes = summary.pendingCakesTodayCount,
                        notificationsEnabled = notificationsEnabled,
                        onEnableNotificationsClick = onEnableNotificationsClick,
                        onTriggerRemindersClick = onTriggerRemindersClick
                    )

                    if (summary.activeReminderAlerts.isNotEmpty()) {
                        InAppReminderBanner(
                            count = summary.activeReminderAlerts.size,
                            firstMessage = summary.activeReminderAlerts.first().message,
                            onClick = onOpenRemindersSheet
                        )
                    }

                    // Summary KPIs
                    if (isWideScreen) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SummaryCardsContent(summary, Modifier.weight(1f))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BakeryStatCard(
                                    title = "Today's Sales",
                                    value = FormatUtils.formatRupees(summary.todaySales),
                                    subtitle = "All bills booked today",
                                    icon = Icons.Rounded.CurrencyRupee,
                                    containerColor = BakerySuccessContainer,
                                    accentColor = BakerySuccess,
                                    modifier = Modifier.weight(1f)
                                )
                                BakeryStatCard(
                                    title = "Today's Expenses",
                                    value = FormatUtils.formatRupees(summary.todayExpenses),
                                    subtitle = "Stock & raw materials",
                                    icon = Icons.Rounded.ShoppingBag,
                                    containerColor = BakeryWarningContainer,
                                    accentColor = BakeryWarning,
                                    modifier = Modifier.weight(1f),
                                    onClick = onOpenExpenses
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BakeryStatCard(
                                    title = "Net Profit",
                                    value = FormatUtils.formatRupees(summary.todayNetProfit),
                                    subtitle = if (summary.todayNetProfit >= 0) "Positive margin" else "Expenses > Sales",
                                    icon = Icons.Rounded.TrendingUp,
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    accentColor = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.weight(1f)
                                )
                                BakeryStatCard(
                                    title = "Pending Cakes",
                                    value = summary.pendingCakesTodayCount.toString(),
                                    subtitle = "Deliveries due today",
                                    icon = Icons.Rounded.Cake,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f),
                                    onClick = onOpenRemindersSheet
                                )
                            }
                        }
                    }

                    // Quick Action Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenNewBill,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_new_bill_button")
                        ) {
                            Icon(Icons.Rounded.PointOfSale, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("New Bill", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onOpenScanner,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_scan_button")
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Scan", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenExpenses,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_expense_button")
                        ) {
                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Expense", maxLines = 1)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Today's Delivery Reminders",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "Cakes scheduled for ${FormatUtils.formatDisplayDate(FormatUtils.todayIso())}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (summary.todayCakeDeliveries.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cake,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text("No Cake Deliveries Due Today", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Create a custom cake order in Buy & Sell and it will automatically appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            items(summary.todayCakeDeliveries, key = { it.id }) { order ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TodayCakeReminderCard(
                        order = order,
                        onOpenDetails = { onOpenOrderDetails(order) },
                        onMarkReady = { onMarkOrderStatus(order, OrderStatus.READY) },
                        onMarkDelivered = { onMarkOrderStatus(order, OrderStatus.DELIVERED) },
                        modifier = Modifier.widthIn(max = 920.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryCardsContent(
    summary: DashboardSummary,
    cardModifier: Modifier
) {
    BakeryStatCard(
        title = "Today's Sales",
        value = FormatUtils.formatRupees(summary.todaySales),
        subtitle = "All bills booked today",
        icon = Icons.Rounded.CurrencyRupee,
        containerColor = BakerySuccessContainer,
        accentColor = BakerySuccess,
        modifier = cardModifier
    )
    BakeryStatCard(
        title = "Today's Expenses",
        value = FormatUtils.formatRupees(summary.todayExpenses),
        subtitle = "Stock & raw materials",
        icon = Icons.Rounded.ShoppingBag,
        containerColor = BakeryWarningContainer,
        accentColor = BakeryWarning,
        modifier = cardModifier
    )
    BakeryStatCard(
        title = "Net Profit",
        value = FormatUtils.formatRupees(summary.todayNetProfit),
        subtitle = if (summary.todayNetProfit >= 0) "Positive margin" else "Expenses > Sales",
        icon = Icons.Rounded.TrendingUp,
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        accentColor = MaterialTheme.colorScheme.tertiary,
        modifier = cardModifier
    )
    BakeryStatCard(
        title = "Pending Cakes",
        value = summary.pendingCakesTodayCount.toString(),
        subtitle = "Deliveries due today",
        icon = Icons.Rounded.Cake,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        accentColor = MaterialTheme.colorScheme.primary,
        modifier = cardModifier
    )
}

@Composable
private fun HeroBakeryCard(
    todaySales: Double,
    pendingCakes: Int,
    notificationsEnabled: Boolean,
    onEnableNotificationsClick: () -> Unit,
    onTriggerRemindersClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_bakery_banner),
                contentDescription = "Poonam Cake bakery display counter",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xEC2E1811),
                                Color(0xBA442319),
                                Color(0x552E1811)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Poonam Cake",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color(0xFFFFF8F3)
                    )
                    Text(
                        text = "Fresh Celebration Cakes & Daily Snack Counter",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFE5D9)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (pendingCakes > 0) "$pendingCakes cake(s) due today" else "All cakes on track",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFFD9E2)
                    )
                    if (!notificationsEnabled) {
                        Button(
                            onClick = onEnableNotificationsClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("enable_notifications_button")
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Enable Notifications")
                        }
                    } else {
                        FilledTonalButton(
                            onClick = onTriggerRemindersClick,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("trigger_reminders_button")
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Send Alerts")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayCakeReminderCard(
    order: OrderEntity,
    onOpenDetails: () -> Unit,
    onMarkReady: () -> Unit,
    onMarkDelivered: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = OrderStatus.fromName(order.orderStatus)
    val paymentStatus = PaymentStatus.fromName(order.paymentStatus)
    val cakeSummary = NotificationHelper.extractCakeSummary(order)

    Card(
        onClick = onOpenDetails,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (order.customerPhone.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Phone,
                                contentDescription = "Phone",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = order.customerPhone,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaymentStatusPill(paymentStatus)
                    OrderStatusPill(status)
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.small
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cake,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = cakeSummary,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Delivery time",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = order.deliveryTime.ifBlank { "Today" },
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFont),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.id} • Total ${FormatUtils.formatRupees(order.totalAmount)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFont),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (order.advancePaid > 0 && order.totalAmount > order.advancePaid) {
                        Text(
                            text = "Balance Due: ${FormatUtils.formatRupees(order.totalAmount - order.advancePaid)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (status == OrderStatus.PENDING) {
                        OutlinedButton(onClick = onMarkReady) {
                            Text("Ready")
                        }
                    }
                    if (status != OrderStatus.DELIVERED) {
                        Button(
                            onClick = onMarkDelivered,
                            colors = ButtonDefaults.buttonColors(containerColor = BakerySuccess)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Deliver")
                        }
                    } else {
                        OutlinedButton(onClick = onOpenDetails) {
                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Bill")
                        }
                    }
                }
            }
        }
    }
}
