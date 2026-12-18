package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BakeryDatabase
import com.example.data.model.DiscountType
import com.example.data.model.ExpenseEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.data.repository.BakeryRepository
import com.example.util.BarcodeUtils
import com.example.util.FormatUtils
import com.example.util.NotificationHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.max
import kotlin.math.min

data class DashboardSummary(
    val todaySales: Double = 0.0,
    val todayExpenses: Double = 0.0,
    val todayNetProfit: Double = 0.0,
    val pendingCakesTodayCount: Int = 0,
    val todayCakeDeliveries: List<OrderEntity> = emptyList(),
    val activeReminderAlerts: List<ReminderAlert> = emptyList()
)

data class ReminderAlert(
    val orderId: String,
    val customerName: String,
    val cakeName: String,
    val deliveryTime: String,
    val message: String,
    val status: OrderStatus
)

data class PosCartState(
    val items: List<OrderLineItem> = emptyList(),
    val customerName: String = "",
    val customerPhone: String = "",
    val discountType: DiscountType = DiscountType.AMOUNT,
    val discountInput: String = "",
    val paymentStatus: PaymentStatus = PaymentStatus.PAID,
    val advanceInput: String = "",
    val orderDate: String = FormatUtils.todayIso(),
    val deliveryDate: String = FormatUtils.todayIso(),
    val deliveryTime: String = "06:00 PM",
    val isCakeDeliveryScheduled: Boolean = false,
    val notes: String = ""
) {
    val subtotal: Double
        get() = items.sumOf { it.lineTotal }

    val discountValue: Double
        get() = discountInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val discountAmount: Double
        get() = when (discountType) {
            DiscountType.AMOUNT -> min(subtotal, discountValue)
            DiscountType.PERCENT -> min(subtotal, subtotal * (min(100.0, discountValue) / 100.0))
        }

    val finalTotal: Double
        get() = max(0.0, subtotal - discountAmount)

    val hasCakeInCart: Boolean
        get() = items.any {
            it.category.equals(ProductCategory.CAKES.name, true) ||
                it.category.equals(ProductCategory.CAKES.displayName, true)
        }
}

sealed interface BakeryUiEvent {
    data class ShowMessage(val message: String) : BakeryUiEvent
    data class OpenReceipt(val order: OrderEntity) : BakeryUiEvent
    data class OpenOrderDetails(val order: OrderEntity) : BakeryUiEvent
    data class UnmatchedBarcode(val code: String) : BakeryUiEvent
}

class BakeryViewModel(application: Application) : AndroidViewModel(application) {
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
    private val repository: BakeryRepository

    init {
        val db = BakeryDatabase.getInstance(application)
        repository = BakeryRepository(application, db.bakeryDao())
        viewModelScope.launch {
            repository.ensureInitialSeedIfFirstRun()
        }
    }

    val products: StateFlow<List<ProductEntity>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<ExpenseEntity>> = repository.expenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notificationsEnabled: StateFlow<Boolean> = repository.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val dashboardSummary: StateFlow<DashboardSummary> = combine(orders, expenses) { orderList, expenseList ->
        val today = FormatUtils.todayIso()
        val todaySales = orderList
            .filter { it.orderDate == today }
            .sumOf { it.totalAmount }
        val todayExpenses = expenseList
            .filter { it.date == today }
            .sumOf { it.cost }

        val todayCakes = orderList
            .filter { it.hasCake && it.deliveryDate == today }
            .sortedBy { OrderStatus.fromName(it.orderStatus) == OrderStatus.DELIVERED }

        val pendingOrReadyToday = todayCakes.filter {
            OrderStatus.fromName(it.orderStatus) != OrderStatus.DELIVERED
        }

        val alerts = pendingOrReadyToday.map { order ->
            val cakeName = NotificationHelper.extractCakeSummary(order)
            val timeStr = order.deliveryTime.ifBlank { "today" }
            ReminderAlert(
                orderId = order.id,
                customerName = order.customerName,
                cakeName = cakeName,
                deliveryTime = timeStr,
                message = "Reminder: ${order.customerName}'s $cakeName is due for delivery today at $timeStr!",
                status = OrderStatus.fromName(order.orderStatus)
            )
        }

        DashboardSummary(
            todaySales = todaySales,
            todayExpenses = todayExpenses,
            todayNetProfit = todaySales - todayExpenses,
            pendingCakesTodayCount = pendingOrReadyToday.size,
            todayCakeDeliveries = todayCakes,
            activeReminderAlerts = alerts
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())

    private val _cartState = MutableStateFlow(PosCartState())
    val cartState: StateFlow<PosCartState> = _cartState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<BakeryUiEvent>()
    val uiEvents = _uiEvents.asSharedFlow()

    fun addProductToCart(product: ProductEntity) {
        _cartState.update { state ->
            val existing = state.items.firstOrNull { it.productId == product.id }
            val updatedItems = if (existing != null) {
                state.items.map {
                    if (it.productId == product.id) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                val displayLabel = if (product.weightOrUnit.isNotBlank()) {
                    "${product.name} (${product.weightOrUnit})"
                } else {
                    product.name
                }
                state.items + OrderLineItem(
                    productId = product.id,
                    name = displayLabel,
                    category = product.category,
                    unitPrice = product.price,
                    quantity = 1
                )
            }
            val isCake = ProductCategory.fromName(product.category).isCake
            state.copy(
                items = updatedItems,
                isCakeDeliveryScheduled = state.isCakeDeliveryScheduled || isCake
            )
        }
    }

    fun addCustomCakeToCart(
        cakeName: String,
        weight: String,
        price: Double,
        messageOnCake: String
    ) {
        val cleanName = if (weight.isNotBlank()) "$cakeName ($weight)" else cakeName
        val customId = "custom_${System.currentTimeMillis()}"
        _cartState.update { state ->
            state.copy(
                items = state.items + OrderLineItem(
                    productId = customId,
                    name = cleanName,
                    category = ProductCategory.CAKES.name,
                    unitPrice = price,
                    quantity = 1,
                    customNote = messageOnCake
                ),
                isCakeDeliveryScheduled = true
            )
        }
        viewModelScope.launch {
            _uiEvents.emit(BakeryUiEvent.ShowMessage("Added custom cake: $cleanName"))
        }
    }

    fun updateCartItemQuantity(productId: String, delta: Int) {
        _cartState.update { state ->
            val updated = state.items.mapNotNull { item ->
                if (item.productId == productId) {
                    val nextQty = item.quantity + delta
                    if (nextQty <= 0) null else item.copy(quantity = nextQty)
                } else {
                    item
                }
            }
            state.copy(
                items = updated,
                isCakeDeliveryScheduled = updated.any {
                    ProductCategory.fromName(it.category).isCake
                }
            )
        }
    }

    fun updateCartCustomer(name: String, phone: String) {
        _cartState.update { it.copy(customerName = name, customerPhone = phone) }
    }

    fun updateCartDiscount(type: DiscountType, input: String) {
        _cartState.update { it.copy(discountType = type, discountInput = input) }
    }

    fun updateCartPayment(status: PaymentStatus, advanceInput: String) {
        _cartState.update { it.copy(paymentStatus = status, advanceInput = advanceInput) }
    }

    fun updateCartDates(
        orderDate: String,
        deliveryDate: String,
        deliveryTime: String,
        scheduleDelivery: Boolean
    ) {
        _cartState.update {
            it.copy(
                orderDate = orderDate,
                deliveryDate = deliveryDate,
                deliveryTime = deliveryTime,
                isCakeDeliveryScheduled = scheduleDelivery
            )
        }
    }

    fun updateCartNotes(notes: String) {
        _cartState.update { it.copy(notes = notes) }
    }

    fun clearCart() {
        _cartState.value = PosCartState()
    }

    fun checkoutCart() {
        val state = _cartState.value
        if (state.items.isEmpty()) {
            viewModelScope.launch {
                _uiEvents.emit(BakeryUiEvent.ShowMessage("Add at least one item to generate a bill"))
            }
            return
        }

        viewModelScope.launch {
            val nextSeq = (orders.value.size + 101)
            val orderId = "PC-$nextSeq-${(System.currentTimeMillis() % 1000).toString().padStart(3, '0')}"
            val orderBarcode = BarcodeUtils.generateUniqueBarcode("PCORD")
            val customer = state.customerName.trim().ifBlank { "Walk-in Customer" }
            val hasCake = state.hasCakeInCart || state.isCakeDeliveryScheduled
            val finalTotal = state.finalTotal
            val advancePaid = when (state.paymentStatus) {
                PaymentStatus.PAID -> finalTotal
                PaymentStatus.ADVANCE -> min(finalTotal, state.advanceInput.toDoubleOrNull() ?: 0.0)
                PaymentStatus.PENDING -> 0.0
            }
            val initialOrderStatus = if (hasCake) {
                OrderStatus.PENDING.name
            } else {
                OrderStatus.DELIVERED.name
            }

            val order = OrderEntity(
                id = orderId,
                barcode = orderBarcode,
                customerName = customer,
                customerPhone = state.customerPhone.trim(),
                itemsJson = json.encodeToString(state.items),
                subtotal = state.subtotal,
                discountType = state.discountType.name,
                discountValue = state.discountValue,
                discountAmount = state.discountAmount,
                totalAmount = finalTotal,
                advancePaid = advancePaid,
                paymentStatus = state.paymentStatus.name,
                orderStatus = initialOrderStatus,
                orderDate = state.orderDate.ifBlank { FormatUtils.todayIso() },
                deliveryDate = if (hasCake) state.deliveryDate.ifBlank { FormatUtils.todayIso() } else "",
                deliveryTime = if (hasCake) state.deliveryTime else "",
                hasCake = hasCake,
                notes = state.notes.trim()
            )

            repository.createOrderAndDecrementStock(order, state.items)
            _cartState.value = PosCartState()
            _uiEvents.emit(BakeryUiEvent.OpenReceipt(order))
        }
    }

    fun saveProduct(
        existingId: String?,
        name: String,
        category: ProductCategory,
        price: Double,
        stock: Int,
        barcode: String,
        weightOrUnit: String,
        isCustomBarcode: Boolean
    ) {
        viewModelScope.launch {
            val finalBarcode = barcode.trim().ifBlank {
                BarcodeUtils.generateUniqueBarcode(if (category.isCake) "PCCAKE" else "PC")
            }
            val product = ProductEntity(
                id = existingId ?: "prod_${System.currentTimeMillis()}",
                name = name.trim(),
                category = category.name,
                price = price,
                stock = stock.coerceAtLeast(0),
                barcode = finalBarcode,
                weightOrUnit = weightOrUnit.trim(),
                isCustomBarcode = isCustomBarcode
            )
            repository.saveProduct(product)
            _uiEvents.emit(BakeryUiEvent.ShowMessage("Saved ${product.name} (${product.barcode})"))
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product.id)
            _uiEvents.emit(BakeryUiEvent.ShowMessage("Deleted ${product.name}"))
        }
    }

    fun addExpense(
        itemName: String,
        category: String,
        supplier: String,
        cost: Double,
        date: String,
        notes: String
    ) {
        viewModelScope.launch {
            val expense = ExpenseEntity(
                id = "exp_${System.currentTimeMillis()}",
                itemName = itemName.trim(),
                category = category.trim().ifBlank { "Raw Materials" },
                supplier = supplier.trim().ifBlank { "Local Supplier" },
                cost = cost,
                date = date.ifBlank { FormatUtils.todayIso() },
                notes = notes.trim()
            )
            repository.saveExpense(expense)
            _uiEvents.emit(BakeryUiEvent.ShowMessage("Logged expense: ${expense.itemName}"))
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense.id)
            _uiEvents.emit(BakeryUiEvent.ShowMessage("Removed expense ${expense.itemName}"))
        }
    }

    fun updateOrderStatus(order: OrderEntity, status: OrderStatus) {
        viewModelScope.launch {
            repository.updateOrderStatus(order.id, status.name)
            if (status == OrderStatus.DELIVERED &&
                PaymentStatus.fromName(order.paymentStatus) != PaymentStatus.PAID
            ) {
                repository.updateOrderPayment(order.id, PaymentStatus.PAID.name, order.totalAmount)
            }
            _uiEvents.emit(
                BakeryUiEvent.ShowMessage("Order ${order.id} marked ${status.displayName}")
            )
        }
    }

    fun markOrderPaid(order: OrderEntity) {
        viewModelScope.launch {
            repository.updateOrderPayment(order.id, PaymentStatus.PAID.name, order.totalAmount)
            _uiEvents.emit(BakeryUiEvent.ShowMessage("Order ${order.id} marked Fully Paid"))
        }
    }

    fun handleScannedOrEnteredBarcode(rawCode: String) {
        val code = rawCode.trim()
        if (code.isBlank()) return
        viewModelScope.launch {
            val matchedProduct = repository.findProductByBarcode(code)
            if (matchedProduct != null) {
                addProductToCart(matchedProduct)
                _uiEvents.emit(
                    BakeryUiEvent.ShowMessage("Scanned & added ${matchedProduct.name} to bill")
                )
                return@launch
            }
            val matchedOrder = repository.findOrderByBarcodeOrId(code)
            if (matchedOrder != null) {
                _uiEvents.emit(BakeryUiEvent.OpenOrderDetails(matchedOrder))
                return@launch
            }
            _uiEvents.emit(BakeryUiEvent.UnmatchedBarcode(code))
        }
    }

    fun enableNotificationsAndTriggerNow() {
        viewModelScope.launch {
            repository.setNotificationsEnabled(true)
            val pendingToday = dashboardSummary.value.todayCakeDeliveries.filter {
                OrderStatus.fromName(it.orderStatus) != OrderStatus.DELIVERED
            }
            val count = NotificationHelper.sendTodayDeliveryReminders(getApplication(), pendingToday)
            val msg = if (count > 0) {
                "Notifications enabled — sent $count delivery reminder(s) for today!"
            } else {
                "Notifications enabled — no pending cake deliveries for today."
            }
            _uiEvents.emit(BakeryUiEvent.ShowMessage(msg))
        }
    }

    fun triggerReminderNotificationsNow() {
        viewModelScope.launch {
            val pendingToday = dashboardSummary.value.todayCakeDeliveries.filter {
                OrderStatus.fromName(it.orderStatus) != OrderStatus.DELIVERED
            }
            val count = NotificationHelper.sendTodayDeliveryReminders(getApplication(), pendingToday)
            val msg = if (count > 0) {
                "Sent $count real-time delivery reminder notification(s)!"
            } else if (!NotificationHelper.hasNotificationPermission(getApplication())) {
                "Please allow notification permission to receive alerts."
            } else {
                "No pending cake deliveries due today."
            }
            _uiEvents.emit(BakeryUiEvent.ShowMessage(msg))
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch {
            val result = repository.restoreBackupJson(rawJson)
            result.onSuccess { payload ->
                _uiEvents.emit(
                    BakeryUiEvent.ShowMessage(
                        "Restored ${payload.products.size} items, ${payload.orders.size} orders, ${payload.expenses.size} expenses"
                    )
                )
            }.onFailure { err ->
                _uiEvents.emit(
                    BakeryUiEvent.ShowMessage("Invalid backup file: ${err.localizedMessage ?: "Parse error"}")
                )
            }
        }
    }

    fun loadSampleData() {
        viewModelScope.launch {
            repository.loadSampleData()
            _uiEvents.emit(BakeryUiEvent.ShowMessage("Sample bakery inventory & orders loaded"))
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _cartState.value = PosCartState()
            _uiEvents.emit(BakeryUiEvent.ShowMessage("All Poonam Cake data cleared"))
        }
    }
}
