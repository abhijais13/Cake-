package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.ui.ReminderAlert
import com.example.ui.theme.BakerySuccess
import com.example.ui.theme.JetBrainsMonoFont
import com.example.util.FormatUtils
import com.example.util.ReceiptPrinter

@Composable
fun ReceiptPreviewDialog(
    order: OrderEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val items = ReceiptPrinter.parseItems(order)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Poonam Cake",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Tax & Retail Invoice",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close receipt")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Bill No", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(order.id, style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFont))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(FormatUtils.formatDisplayDate(order.orderDate), style = MaterialTheme.typography.labelLarge)
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.small
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Customer: ${order.customerName}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        if (order.customerPhone.isNotBlank()) {
                            Text(
                                text = "Phone: ${order.customerPhone}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (order.deliveryDate.isNotBlank()) {
                            Text(
                                text = "Cake Delivery: ${FormatUtils.formatDisplayDate(order.deliveryDate)} at ${order.deliveryTime}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.name} × ${item.quantity}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            if (item.customNote.isNotBlank()) {
                                Text(
                                    text = "Note: ${item.customNote}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = FormatUtils.formatRupees(item.lineTotal),
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFont)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtotal", style = MaterialTheme.typography.bodyMedium)
                    Text(FormatUtils.formatRupees(order.subtotal), style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFont))
                }

                if (order.discountAmount > 0) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Discount", style = MaterialTheme.typography.bodyMedium, color = BakerySuccess)
                        Text(
                            text = "-${FormatUtils.formatRupees(order.discountAmount)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFont),
                            color = BakerySuccess
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Final Total", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = FormatUtils.formatRupees(order.totalAmount),
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFont),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Payment", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        PaymentStatusPill(PaymentStatus.fromName(order.paymentStatus))
                        if (order.advancePaid > 0 && order.totalAmount > order.advancePaid) {
                            Text(
                                text = "Bal: ${FormatUtils.formatRupees(order.totalAmount - order.advancePaid)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFont),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                BarcodeVisualStrip(
                    code = order.barcode,
                    modifier = Modifier.fillMaxWidth(),
                    heightDp = 48
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { ReceiptPrinter.shareReceiptText(context, order) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_receipt_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                        Text("Share")
                    }
                    Button(
                        onClick = { ReceiptPrinter.printOrSavePdfReceipt(context, order) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("print_receipt_button")
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                        Text("Print / PDF")
                    }
                }
            }
        }
    }
}

@Composable
fun OrderDetailsActionDialog(
    order: OrderEntity,
    onDismiss: () -> Unit,
    onUpdateStatus: (OrderStatus) -> Unit,
    onMarkPaid: () -> Unit,
    onOpenReceipt: () -> Unit
) {
    val currentStatus = OrderStatus.fromName(order.orderStatus)
    val paymentStatus = PaymentStatus.fromName(order.paymentStatus)
    val items = ReceiptPrinter.parseItems(order)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Order ${order.id}",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFont)
                        )
                        Text(
                            text = order.customerName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OrderStatusPill(currentStatus)
                }

                if (order.customerPhone.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        Text(order.customerPhone, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                if (order.deliveryDate.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Due: ${FormatUtils.formatDisplayDate(order.deliveryDate)} • ${order.deliveryTime}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                items.forEach { item ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${item.name} × ${item.quantity}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text(FormatUtils.formatRupees(item.lineTotal), style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFont))
                    }
                }

                if (order.notes.isNotBlank()) {
                    Text(
                        text = "Note: ${order.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                BarcodeVisualStrip(code = order.barcode, modifier = Modifier.fillMaxWidth(), heightDp = 46)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total: ${FormatUtils.formatRupees(order.totalAmount)}", style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFont))
                    PaymentStatusPill(paymentStatus)
                }

                if (paymentStatus != PaymentStatus.PAID) {
                    OutlinedButton(
                        onClick = onMarkPaid,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mark Payment Full Paid")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (currentStatus == OrderStatus.PENDING) {
                        OutlinedButton(
                            onClick = { onUpdateStatus(OrderStatus.READY) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Mark Ready")
                        }
                    }
                    if (currentStatus != OrderStatus.DELIVERED) {
                        Button(
                            onClick = { onUpdateStatus(OrderStatus.DELIVERED) },
                            colors = ButtonDefaults.buttonColors(containerColor = BakerySuccess),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mark_delivered_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                            Text("Deliver")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onOpenReceipt) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text("View Receipt")
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

@Composable
fun ProductBarcodeDialog(
    title: String,
    subtitle: String,
    barcode: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                BarcodeVisualStrip(code = barcode, modifier = Modifier.fillMaxWidth(), heightDp = 82)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Done")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersBottomSheet(
    alerts: List<ReminderAlert>,
    notificationsEnabled: Boolean,
    onEnableNotifications: () -> Unit,
    onSelectOrder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Today's Delivery Alerts", style = MaterialTheme.typography.headlineSmall)
                if (!notificationsEnabled) {
                    TextButton(onClick = onEnableNotifications) {
                        Text("Enable Alerts")
                    }
                }
            }

            if (alerts.isEmpty()) {
                Text(
                    text = "All cake deliveries for today are completed! Great job.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                alerts.forEach { alert ->
                    Surface(
                        onClick = { onSelectOrder(alert.orderId) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(alert.customerName, style = MaterialTheme.typography.titleSmall)
                                OrderStatusPill(alert.status)
                            }
                            Text(alert.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
