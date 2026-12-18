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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.BarcodeVisualStrip
import com.example.ui.components.ProductBarcodeDialog
import com.example.ui.theme.JetBrainsMonoFont
import com.example.util.BarcodeUtils
import com.example.util.FormatUtils

@Composable
fun InventoryTab(
    products: List<ProductEntity>,
    prefillBarcode: String?,
    onClearPrefillBarcode: () -> Unit,
    onSaveProduct: (
        existingId: String?,
        name: String,
        category: ProductCategory,
        price: Double,
        stock: Int,
        barcode: String,
        weightOrUnit: String,
        isCustomBarcode: Boolean
    ) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var filterCategory by remember { mutableStateOf<ProductCategory?>(null) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showProductForm by remember { mutableStateOf(false) }
    var previewBarcodeProduct by remember { mutableStateOf<ProductEntity?>(null) }

    if (prefillBarcode != null && !showProductForm) {
        editingProduct = null
        showProductForm = true
    }

    val filtered = remember(products, search, filterCategory) {
        products.filter { item ->
            val catOk = filterCategory == null || ProductCategory.fromName(item.category) == filterCategory
            val q = search.trim()
            val qOk = q.isEmpty() || item.name.contains(q, true) || item.barcode.contains(q, true)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search name or barcode...") },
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
            Button(
                onClick = {
                    editingProduct = null
                    showProductForm = true
                },
                modifier = Modifier
                    .height(54.dp)
                    .testTag("add_inventory_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterCategory == null,
                onClick = { filterCategory = null },
                label = { Text("All (${products.size})") }
            )
            ProductCategory.entries.forEach { cat ->
                FilterChip(
                    selected = filterCategory == cat,
                    onClick = { filterCategory = if (filterCategory == cat) null else cat },
                    label = { Text(cat.displayName) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { product ->
                val cat = ProductCategory.fromName(product.category)
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = cat.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = if (product.isCustomBarcode) "Generated Barcode" else "Packet Barcode",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${FormatUtils.formatRupees(product.price)} • ${product.weightOrUnit.ifBlank { "Unit" }} • Stock: ${product.stock}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFont),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Barcode: ${product.barcode}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFont),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row {
                            IconButton(onClick = { previewBarcodeProduct = product }) {
                                Icon(Icons.Rounded.QrCode2, contentDescription = "View barcode")
                            }
                            IconButton(onClick = {
                                editingProduct = product
                                showProductForm = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit ${product.name}")
                            }
                            IconButton(onClick = { onDeleteProduct(product) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${product.name}", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProductForm) {
        ProductEditorDialog(
            existing = editingProduct,
            initialBarcode = prefillBarcode,
            onDismiss = {
                showProductForm = false
                editingProduct = null
                onClearPrefillBarcode()
            },
            onSave = { name, cat, price, stock, barcode, unit, isCustom ->
                onSaveProduct(editingProduct?.id, name, cat, price, stock, barcode, unit, isCustom)
                showProductForm = false
                editingProduct = null
                onClearPrefillBarcode()
            }
        )
    }

    previewBarcodeProduct?.let { prod ->
        ProductBarcodeDialog(
            title = prod.name,
            subtitle = "${ProductCategory.fromName(prod.category).displayName} • ${FormatUtils.formatRupees(prod.price)}",
            barcode = prod.barcode,
            onDismiss = { previewBarcodeProduct = null }
        )
    }
}

@Composable
private fun ProductEditorDialog(
    existing: ProductEntity?,
    initialBarcode: String?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        category: ProductCategory,
        price: Double,
        stock: Int,
        barcode: String,
        unit: String,
        isCustom: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var category by remember {
        mutableStateOf(
            existing?.let { ProductCategory.fromName(it.category) } ?: ProductCategory.CHIPS
        )
    }
    var priceInput by remember { mutableStateOf(existing?.price?.toString() ?: "") }
    var stockInput by remember { mutableStateOf(existing?.stock?.toString() ?: "10") }
    var unit by remember { mutableStateOf(existing?.weightOrUnit ?: "") }
    var barcode by remember { mutableStateOf(existing?.barcode ?: initialBarcode ?: "") }
    var isCustomBarcode by remember { mutableStateOf(existing?.isCustomBarcode ?: false) }
    var showPacketScanner by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (existing == null) "Add Inventory Item" else "Edit Item & Barcode",
                    style = MaterialTheme.typography.headlineSmall
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    placeholder = { Text("e.g. Lay's Magic Masala / Black Forest Cake") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProductCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.displayName) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("Price (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stockInput,
                        onValueChange = { stockInput = it },
                        label = { Text("Stock Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Weight / Pack Size") },
                    placeholder = { Text("e.g. 500 g, 1 kg, 750 ml, 50 g") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Barcode Management", style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = barcode,
                    onValueChange = {
                        barcode = it
                        isCustomBarcode = false
                    },
                    label = { Text("Packet or Custom Barcode") },
                    placeholder = { Text("Scan packet or auto-generate") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_barcode_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { showPacketScanner = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Scan Packet")
                    }
                    FilledTonalButton(
                        onClick = {
                            val prefix = if (category.isCake) "PCCAKE" else "PC"
                            barcode = BarcodeUtils.generateUniqueBarcode(prefix)
                            isCustomBarcode = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auto_generate_barcode_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Auto-Generate")
                    }
                }

                if (barcode.isNotBlank()) {
                    BarcodeVisualStrip(code = barcode, modifier = Modifier.fillMaxWidth(), heightDp = 52)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val p = priceInput.toDoubleOrNull() ?: 0.0
                            val s = stockInput.toIntOrNull() ?: 0
                            if (name.isNotBlank() && p > 0) {
                                onSave(name, category, p, s, barcode, unit, isCustomBarcode)
                            }
                        },
                        enabled = name.isNotBlank() && (priceInput.toDoubleOrNull() ?: 0.0) > 0.0
                    ) {
                        Text("Save Item")
                    }
                }
            }
        }
    }

    if (showPacketScanner) {
        BarcodeScannerDialog(
            title = "Scan Packet Barcode",
            subtitle = "Point camera at the chips, biscuit, or cold drink barcode",
            onCodeDetected = { scanned ->
                barcode = scanned
                isCustomBarcode = false
            },
            onDismiss = { showPacketScanner = false }
        )
    }
}
