package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.DiscountType
import com.example.data.model.PaymentStatus
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.ui.PosCartState
import com.example.ui.theme.BakerySuccess
import com.example.ui.theme.JetBrainsMonoFont
import com.example.util.FormatUtils

@Composable
fun PosBillingTab(
    products: List<ProductEntity>,
    cartState: PosCartState,
    isWideScreen: Boolean,
    onAddProduct: (ProductEntity) -> Unit,
    onAddCustomCake: (name: String, weight: String, price: Double, note: String) -> Unit,
    onUpdateItemQty: (String, Int) -> Unit,
    onUpdateCustomer: (String, String) -> Unit,
    onUpdateDiscount: (DiscountType, String) -> Unit,
    onUpdatePayment: (PaymentStatus, String) -> Unit,
    onUpdateDates: (String, String, String, Boolean) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onClearCart: () -> Unit,
    onCheckout: () -> Unit,
    onOpenScanner: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ProductCategory?>(null) }
    var showCustomCakeDialog by remember { mutableStateOf(false) }
    var showCartSheet by remember { mutableStateOf(false) }

    val filteredProducts = remember(products, searchQuery, selectedCategory) {
        products.filter { product ->
            val catMatch = selectedCategory == null ||
                ProductCategory.fromName(product.category) == selectedCategory
            val q = searchQuery.trim()
            val queryMatch = q.isEmpty() ||
                product.name.contains(q, ignoreCase = true) ||
                product.barcode.contains(q, ignoreCase = true)
            catMatch && queryMatch
        }
    }

    if (isWideScreen) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1.35f).fillMaxHeight()) {
                CatalogControlsBar(
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = it },
                    onOpenScanner = onOpenScanner,
                    onOpenCustomCake = { showCustomCakeDialog = true }
                )
                PosProductGrid(
                    products = filteredProducts,
                    onAddProduct = onAddProduct,
                    modifier = Modifier.weight(1f)
                )
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(bottom = 12.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                CartCheckoutForm(
                    cartState = cartState,
                    onUpdateItemQty = onUpdateItemQty,
                    onUpdateCustomer = onUpdateCustomer,
                    onUpdateDiscount = onUpdateDiscount,
                    onUpdatePayment = onUpdatePayment,
                    onUpdateDates = onUpdateDates,
                    onUpdateNotes = onUpdateNotes,
                    onClearCart = onClearCart,
                    onCheckout = onCheckout
                )
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                CatalogControlsBar(
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = it },
                    onOpenScanner = onOpenScanner,
                    onOpenCustomCake = { showCustomCakeDialog = true }
                )
                PosProductGrid(
                    products = filteredProducts,
                    onAddProduct = onAddProduct,
                    bottomPadding = if (cartState.items.isNotEmpty()) 96.dp else 16.dp,
                    modifier = Modifier.weight(1f)
                )
            }

            if (cartState.items.isNotEmpty()) {
                Surface(
                    onClick = { showCartSheet = true },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("open_cart_sheet_bar"),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Rounded.ShoppingCart,
                                contentDescription = "Cart",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                            val totalQty = cartState.items.sumOf { it.quantity }
                            Text(
                                text = "$totalQty item(s) • ${FormatUtils.formatRupees(cartState.finalTotal)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFont),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Text(
                            text = "Checkout →",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }

    if (showCartSheet) {
        CartCheckoutBottomSheet(
            cartState = cartState,
            onDismiss = { showCartSheet = false },
            onUpdateItemQty = onUpdateItemQty,
            onUpdateCustomer = onUpdateCustomer,
            onUpdateDiscount = onUpdateDiscount,
            onUpdatePayment = onUpdatePayment,
            onUpdateDates = onUpdateDates,
            onUpdateNotes = onUpdateNotes,
            onClearCart = {
                onClearCart()
                showCartSheet = false
            },
            onCheckout = {
                showCartSheet = false
                onCheckout()
            }
        )
    }

    if (showCustomCakeDialog) {
        CustomCakeOrderDialog(
            onDismiss = { showCustomCakeDialog = false },
            onConfirm = { name, weight, price, note ->
                onAddCustomCake(name, weight, price, note)
                showCustomCakeDialog = false
            }
        )
    }
}

@Composable
private fun CatalogControlsBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: ProductCategory?,
    onSelectCategory: (ProductCategory?) -> Unit,
    onOpenScanner: () -> Unit,
    onOpenCustomCake: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search item or barcode...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            FilledTonalButton(
                onClick = onOpenScanner,
                modifier = Modifier.height(54.dp)
            ) {
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan barcode")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = onOpenCustomCake,
                modifier = Modifier.testTag("custom_cake_button")
            ) {
                Icon(Icons.Rounded.Cake, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("+ Custom Cake")
            }
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onSelectCategory(null) },
                label = { Text("All") }
            )
            ProductCategory.entries.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        onSelectCategory(if (selectedCategory == category) null else category)
                    },
                    label = { Text(category.displayName) }
                )
            }
        }
    }
}

@Composable
private fun PosProductGrid(
    products: List<ProductEntity>,
    onAddProduct: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: androidx.compose.ui.unit.Dp = 16.dp
) {
    if (products.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No matching items in stock",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 158.dp),
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(products, key = { it.id }) { product ->
                val cat = ProductCategory.fromName(product.category)
                Card(
                    onClick = { onAddProduct(product) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (cat.isCake) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = cat.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (cat.isCake) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = "Stock: ${product.stock}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (product.stock <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.height(40.dp)
                        )

                        Text(
                            text = product.weightOrUnit.ifBlank { product.barcode },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = FormatUtils.formatRupees(product.price),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add ${product.name}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(6.dp).size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CartCheckoutBottomSheet(
    cartState: PosCartState,
    onDismiss: () -> Unit,
    onUpdateItemQty: (String, Int) -> Unit,
    onUpdateCustomer: (String, String) -> Unit,
    onUpdateDiscount: (DiscountType, String) -> Unit,
    onUpdatePayment: (PaymentStatus, String) -> Unit,
    onUpdateDates: (String, String, String, Boolean) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onClearCart: () -> Unit,
    onCheckout: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        CartCheckoutForm(
            cartState = cartState,
            onUpdateItemQty = onUpdateItemQty,
            onUpdateCustomer = onUpdateCustomer,
            onUpdateDiscount = onUpdateDiscount,
            onUpdatePayment = onUpdatePayment,
            onUpdateDates = onUpdateDates,
            onUpdateNotes = onUpdateNotes,
            onClearCart = onClearCart,
            onCheckout = onCheckout
        )
    }
}

@Composable
private fun CartCheckoutForm(
    cartState: PosCartState,
    onUpdateItemQty: (String, Int) -> Unit,
    onUpdateCustomer: (String, String) -> Unit,
    onUpdateDiscount: (DiscountType, String) -> Unit,
    onUpdatePayment: (PaymentStatus, String) -> Unit,
    onUpdateDates: (String, String, String, Boolean) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onClearCart: () -> Unit,
    onCheckout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Current Bill", style = MaterialTheme.typography.headlineSmall)
                if (cartState.items.isNotEmpty()) {
                    Badge { Text(cartState.items.sumOf { it.quantity }.toString()) }
                }
            }
            if (cartState.items.isNotEmpty()) {
                TextButton(onClick = onClearCart) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Clear")
                }
            }
        }

        if (cartState.items.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Cart is empty", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Tap products, scan a barcode, or add a custom cake.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            return
        }

        cartState.items.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.small)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                    Text(
                        text = "${FormatUtils.formatRupees(item.unitPrice)} × ${item.quantity} = ${FormatUtils.formatRupees(item.lineTotal)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFont),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (item.customNote.isNotBlank()) {
                        Text("Message: ${item.customNote}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onUpdateItemQty(item.productId, -1) }) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease ${item.name}", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = item.quantity.toString(),
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFont)
                    )
                    IconButton(onClick = { onUpdateItemQty(item.productId, 1) }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase ${item.name}", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Customer details
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = cartState.customerName,
                onValueChange = { onUpdateCustomer(it, cartState.customerPhone) },
                label = { Text("Customer Name") },
                placeholder = { Text("Walk-in / Name") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = cartState.customerPhone,
                onValueChange = { onUpdateCustomer(cartState.customerName, it) },
                label = { Text("Phone") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        // Discount ₹ or %
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.width(120.dp)) {
                DiscountType.entries.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = cartState.discountType == type,
                        onClick = { onUpdateDiscount(type, cartState.discountInput) },
                        shape = SegmentedButtonDefaults.itemShape(index, DiscountType.entries.size)
                    ) {
                        Text(type.symbol)
                    }
                }
            }
            OutlinedTextField(
                value = cartState.discountInput,
                onValueChange = { onUpdateDiscount(cartState.discountType, it) },
                label = { Text("Discount (${cartState.discountType.symbol})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        // Payment Status
        Text("Payment Status", style = MaterialTheme.typography.labelLarge)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            PaymentStatus.entries.forEachIndexed { index, status ->
                SegmentedButton(
                    selected = cartState.paymentStatus == status,
                    onClick = { onUpdatePayment(status, cartState.advanceInput) },
                    shape = SegmentedButtonDefaults.itemShape(index, PaymentStatus.entries.size)
                ) {
                    Text(status.displayName, maxLines = 1)
                }
            }
        }

        if (cartState.paymentStatus == PaymentStatus.ADVANCE) {
            OutlinedTextField(
                value = cartState.advanceInput,
                onValueChange = { onUpdatePayment(PaymentStatus.ADVANCE, it) },
                label = { Text("Advance Paid (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Order Date & Cake Delivery toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Schedule Cake Delivery?", style = MaterialTheme.typography.titleSmall)
                Text("Adds to Today/Upcoming Delivery Reminders", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = cartState.isCakeDeliveryScheduled,
                onCheckedChange = {
                    onUpdateDates(cartState.orderDate, cartState.deliveryDate, cartState.deliveryTime, it)
                }
            )
        }

        OutlinedTextField(
            value = cartState.orderDate,
            onValueChange = {
                onUpdateDates(it, cartState.deliveryDate, cartState.deliveryTime, cartState.isCakeDeliveryScheduled)
            },
            label = { Text("Order Date (YYYY-MM-DD)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (cartState.isCakeDeliveryScheduled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = cartState.deliveryDate,
                    onValueChange = {
                        onUpdateDates(cartState.orderDate, it, cartState.deliveryTime, true)
                    },
                    label = { Text("Delivery Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cartState.deliveryTime,
                    onValueChange = {
                        onUpdateDates(cartState.orderDate, cartState.deliveryDate, it, true)
                    },
                    label = { Text("Delivery Time") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Today" to FormatUtils.todayIso(), "Tomorrow" to FormatUtils.tomorrowIso()).forEach { (label, dateVal) ->
                    FilterChip(
                        selected = cartState.deliveryDate == dateVal,
                        onClick = { onUpdateDates(cartState.orderDate, dateVal, cartState.deliveryTime, true) },
                        label = { Text(label) }
                    )
                }
                listOf("12:00 PM", "04:00 PM", "06:00 PM", "08:00 PM").forEach { timePreset ->
                    FilterChip(
                        selected = cartState.deliveryTime == timePreset,
                        onClick = { onUpdateDates(cartState.orderDate, cartState.deliveryDate, timePreset, true) },
                        label = { Text(timePreset) }
                    )
                }
            }
        }

        OutlinedTextField(
            value = cartState.notes,
            onValueChange = onUpdateNotes,
            label = { Text("Order Notes (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Base Subtotal", style = MaterialTheme.typography.bodyMedium)
                Text(FormatUtils.formatRupees(cartState.subtotal), style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFont))
            }
            if (cartState.discountAmount > 0) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Discount", style = MaterialTheme.typography.bodyMedium, color = BakerySuccess)
                    Text("-${FormatUtils.formatRupees(cartState.discountAmount)}", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFont), color = BakerySuccess)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Final Total", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = FormatUtils.formatRupees(cartState.finalTotal),
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFont),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Button(
            onClick = onCheckout,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("complete_bill_button")
        ) {
            Icon(Icons.Rounded.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Generate Bill & Receipt")
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun CustomCakeOrderDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, weight: String, price: Double, note: String) -> Unit
) {
    var flavour by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("1 kg") }
    var priceInput by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add Custom Cake Order", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = flavour,
                    onValueChange = { flavour = it },
                    label = { Text("Cake Flavour / Design") },
                    placeholder = { Text("e.g. Black Forest / Photo Cake") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Weight") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("Price (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message on Cake") },
                    placeholder = { Text("e.g. Happy Birthday!") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val price = priceInput.toDoubleOrNull() ?: 0.0
                            if (flavour.isNotBlank() && price > 0) {
                                onConfirm(flavour.trim(), weight.trim(), price, message.trim())
                            }
                        },
                        enabled = flavour.isNotBlank() && (priceInput.toDoubleOrNull() ?: 0.0) > 0.0
                    ) {
                        Text("Add to Bill")
                    }
                }
            }
        }
    }
}
