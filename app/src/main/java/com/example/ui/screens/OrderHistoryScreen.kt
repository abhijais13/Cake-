package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.ProductCategory
import com.example.ui.components.OrderStatusPill
import com.example.ui.components.PaymentStatusPill
import com.example.ui.theme.BakerySuccess
import com.example.ui.theme.JetBrainsMonoFont
import com.example.util.FormatUtils
import com.example.util.ReceiptPrinter

enum class OrderQuickFilter(val label: String) {
    ALL("All"),
    TODAY("Today's Orders"),
    PENDING("Pending"),
    DELIVERED("Delivered")
}

@Composable
fun OrderHistoryScreen(
    orders: List<OrderEntity>,
    onOpenOrderDetails: (OrderEntity) -> Unit,
    onOpenReceipt: (OrderEntity) -> Unit,
    onOpenScanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    var search by remember { mutableStateOf("") }
    var quickFilter by remember { mutableStateOf(OrderQuickFilter.ALL) }
    var categoryFilter by remember { mutableStateOf<ProductCategory?>(null) }
    val today = FormatUtils.todayIso()

    val filteredOrders = remember(orders, search, quickFilter, categoryFilter, today) {
        orders.filter { order ->
            val items = ReceiptPrinter.parseItems(order)
            val filterMatch = when (quickFilter) {
                OrderQuickFilter.ALL -> true
                OrderQuickFilter.TODAY -> order.orderDate == today || order.deliveryDate == today
                OrderQuickFilter.PENDING -> OrderStatus.fromName(order.orderStatus) != OrderStatus.DELIVERED
                OrderQuickFilter.DELIVERED -> OrderStatus.fromName(order.orderStatus) == OrderStatus.DELIVERED
            }
            val catMatch = categoryFilter == null || items.any {
                ProductCategory.fromName(it.category) == categoryFilter
            }
            val q = search.trim()
            val queryMatch = q.isEmpty() ||
                order.id.contains(q, true) ||
                order.barcode.contains(q, true) ||
                order.customerName.contains(q, true) ||
                order.customerPhone.contains(q, true) ||
                items.any { it.name.contains(q, true) }

            filterMatch && catMatch && queryMatch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.widthIn(max = 920.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search order ID, barcode, customer, item...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (search.isNotEmpty()) {
                                IconButton(onClick = { search = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(onClick = onOpenScanner) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan order barcode")
                    }
                }

                // Status & Today filters
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OrderQuickFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = quickFilter == filter,
                            onClick = { quickFilter = filter },
                            label = { Text(filter.label) }
                        )
                    }
                }

                // Category filter row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = categoryFilter == null,
                        onClick = { categoryFilter = null },
                        label = { Text("All Categories") }
                    )
                    ProductCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = categoryFilter == cat,
                            onClick = { categoryFilter = if (categoryFilter == cat) null else cat },
                            label = { Text(cat.displayName) }
                        )
                    }
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("No orders match these filters", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredOrders, key = { it.id }) { order ->
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        OrderHistoryCard(
                            order = order,
                            onClick = { onOpenOrderDetails(order) },
                            onOpenReceipt = { onOpenReceipt(order) },
                            modifier = Modifier.widthIn(max = 920.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryCard(
    order: OrderEntity,
    onClick: () -> Unit,
    onOpenReceipt: () -> Unit,
    modifier: Modifier = Modifier
) {
    val items = remember(order.itemsJson) { ReceiptPrinter.parseItems(order) }
    val itemSummary = remember(items) {
        items.joinToString(", ") { "${it.name} ×${it.quantity}" }
    }
    val status = OrderStatus.fromName(order.orderStatus)
    val payment = PaymentStatus.fromName(order.paymentStatus)

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${order.id} • ${order.barcode}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFont),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = order.customerName + if (order.customerPhone.isNotBlank()) " (${order.customerPhone})" else "",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaymentStatusPill(payment)
                    OrderStatusPill(status)
                }
            }

            Text(
                text = itemSummary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ordered: ${FormatUtils.formatDisplayDate(order.orderDate)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (order.deliveryDate.isNotBlank()) {
                        Text(
                            text = "Delivery: ${FormatUtils.formatDisplayDate(order.deliveryDate)} ${order.deliveryTime}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (order.discountAmount > 0) {
                        Text(
                            text = "Discount: -${FormatUtils.formatRupees(order.discountAmount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BakerySuccess
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = FormatUtils.formatRupees(order.totalAmount),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFont,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    OutlinedButton(onClick = onOpenReceipt) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Receipt")
                    }
                }
            }
        }
    }
}
