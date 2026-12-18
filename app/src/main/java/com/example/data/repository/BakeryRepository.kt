package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.BakerySampleData
import com.example.data.local.BakeryDao
import com.example.data.model.ExpenseEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderLineItem
import com.example.data.model.PoonamBackupPayload
import com.example.data.model.ProductEntity
import com.example.util.FormatUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.bakeryPrefs by preferencesDataStore(name = "poonam_cake_prefs")

class BakeryRepository(
    private val context: Context,
    private val dao: BakeryDao
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val keyInitialSeeded = booleanPreferencesKey("initial_seeded")
    private val keyNotificationsEnabled = booleanPreferencesKey("notifications_enabled")

    val products: Flow<List<ProductEntity>> = dao.observeProducts()
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()
    val expenses: Flow<List<ExpenseEntity>> = dao.observeExpenses()

    val notificationsEnabled: Flow<Boolean> = context.bakeryPrefs.data
        .map { prefs -> prefs[keyNotificationsEnabled] ?: false }

    suspend fun ensureInitialSeedIfFirstRun() {
        val prefs = context.bakeryPrefs.data.first()
        val alreadySeeded = prefs[keyInitialSeeded] ?: false
        if (!alreadySeeded) {
            dao.replaceAllData(
                products = BakerySampleData.sampleProducts(),
                orders = BakerySampleData.sampleOrders(),
                expenses = BakerySampleData.sampleExpenses()
            )
            context.bakeryPrefs.edit { it[keyInitialSeeded] = true }
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.bakeryPrefs.edit { it[keyNotificationsEnabled] = enabled }
    }

    suspend fun loadSampleData() {
        dao.replaceAllData(
            products = BakerySampleData.sampleProducts(),
            orders = BakerySampleData.sampleOrders(),
            expenses = BakerySampleData.sampleExpenses()
        )
        context.bakeryPrefs.edit { it[keyInitialSeeded] = true }
    }

    suspend fun clearAllData() {
        dao.clearAllData()
        context.bakeryPrefs.edit { it[keyInitialSeeded] = true }
    }

    suspend fun saveProduct(product: ProductEntity) {
        dao.upsertProduct(product)
    }

    suspend fun deleteProduct(productId: String) {
        dao.deleteProductById(productId)
    }

    suspend fun findProductByBarcode(barcode: String): ProductEntity? {
        return dao.findProductByBarcode(barcode.trim())
    }

    suspend fun findOrderByBarcodeOrId(code: String): OrderEntity? {
        return dao.findOrderByBarcodeOrId(code.trim())
    }

    suspend fun createOrderAndDecrementStock(
        order: OrderEntity,
        items: List<OrderLineItem>
    ) {
        dao.upsertOrder(order)
        items.forEach { line ->
            if (!line.productId.startsWith("custom_")) {
                dao.decrementProductStock(line.productId, line.quantity)
            }
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String) {
        dao.updateOrderStatus(orderId, newStatus)
    }

    suspend fun updateOrderPayment(orderId: String, paymentStatus: String, advancePaid: Double) {
        dao.updateOrderPayment(orderId, paymentStatus, advancePaid)
    }

    suspend fun deleteOrder(orderId: String) {
        dao.deleteOrderById(orderId)
    }

    suspend fun saveExpense(expense: ExpenseEntity) {
        dao.upsertExpense(expense)
    }

    suspend fun deleteExpense(expenseId: String) {
        dao.deleteExpenseById(expenseId)
    }

    suspend fun exportBackupJson(): String {
        val payload = PoonamBackupPayload(
            exportedAt = FormatUtils.nowIsoTimestamp(),
            products = dao.getAllProductsOnce(),
            orders = dao.getAllOrdersOnce(),
            expenses = dao.getAllExpensesOnce()
        )
        return json.encodeToString(payload)
    }

    suspend fun restoreBackupJson(rawJson: String): Result<PoonamBackupPayload> {
        return try {
            val payload = json.decodeFromString<PoonamBackupPayload>(rawJson)
            dao.replaceAllData(
                products = payload.products,
                orders = payload.orders,
                expenses = payload.expenses
            )
            context.bakeryPrefs.edit { it[keyInitialSeeded] = true }
            Result.success(payload)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
