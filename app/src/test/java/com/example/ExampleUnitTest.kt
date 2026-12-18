package com.example

import com.example.data.BakerySampleData
import com.example.data.model.DiscountType
import com.example.data.model.OrderLineItem
import com.example.data.model.PoonamBackupPayload
import com.example.data.model.ProductCategory
import com.example.ui.PosCartState
import com.example.util.BarcodeUtils
import com.example.util.FormatUtils
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun posCart_calculatesAmountAndPercentDiscounts() {
        val items = listOf(
            OrderLineItem("1", "Chocolate Truffle Cake", ProductCategory.CAKES.name, 850.0, 1),
            OrderLineItem("2", "Lay's Classic Salted", ProductCategory.CHIPS.name, 20.0, 2)
        )
        val amountDiscountState = PosCartState(
            items = items,
            discountType = DiscountType.AMOUNT,
            discountInput = "90"
        )
        assertEquals(890.0, amountDiscountState.subtotal, 0.01)
        assertEquals(90.0, amountDiscountState.discountAmount, 0.01)
        assertEquals(800.0, amountDiscountState.finalTotal, 0.01)
        assertTrue(amountDiscountState.hasCakeInCart)

        val percentDiscountState = PosCartState(
            items = items,
            discountType = DiscountType.PERCENT,
            discountInput = "10"
        )
        assertEquals(89.0, percentDiscountState.discountAmount, 0.01)
        assertEquals(801.0, percentDiscountState.finalTotal, 0.01)
    }

    @Test
    fun sampleData_coversAllSevenCategoriesAndTodayDelivery() {
        val products = BakerySampleData.sampleProducts()
        val categoriesPresent = products.map { ProductCategory.fromName(it.category) }.toSet()
        assertEquals(ProductCategory.entries.toSet(), categoriesPresent)

        val orders = BakerySampleData.sampleOrders()
        val today = FormatUtils.todayIso()
        assertTrue(orders.any { it.hasCake && it.deliveryDate == today })
    }

    @Test
    fun backupPayload_roundTripsThroughJson() {
        val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
        val payload = PoonamBackupPayload(
            exportedAt = FormatUtils.nowIsoTimestamp(),
            products = BakerySampleData.sampleProducts(),
            orders = BakerySampleData.sampleOrders(),
            expenses = BakerySampleData.sampleExpenses()
        )
        val encoded = json.encodeToString(payload)
        val decoded = json.decodeFromString<PoonamBackupPayload>(encoded)
        assertEquals(payload.products.size, decoded.products.size)
        assertEquals(payload.orders.size, decoded.orders.size)
        assertEquals(payload.expenses.size, decoded.expenses.size)
    }

    @Test
    fun barcodeGenerator_createsNonBlankUniqueCodes() {
        val code1 = BarcodeUtils.generateUniqueBarcode("PCCAKE")
        assertTrue(code1.startsWith("PCCAKE"))
        assertTrue(code1.length >= 10)
    }
}
