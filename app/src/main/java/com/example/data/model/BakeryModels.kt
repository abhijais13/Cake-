package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

enum class ProductCategory(val displayName: String, val isCake: Boolean) {
    CAKES("Cakes", true),
    CHIPS("Chips", false),
    COLD_DRINKS("Cold Drinks", false),
    BISCUITS("Biscuits", false),
    CHOCOLATES("Toffee/Chocolates", false),
    WATER_BOTTLES("Water Bottles", false),
    NAMKEEN("Namkeen", false);

    companion object {
        fun fromName(value: String): ProductCategory {
            return entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.displayName.equals(value, ignoreCase = true)
            } ?: CHIPS
        }
    }
}

enum class PaymentStatus(val displayName: String) {
    PAID("Paid"),
    ADVANCE("Advance"),
    PENDING("Pending");

    companion object {
        fun fromName(value: String): PaymentStatus =
            entries.firstOrNull { it.name.equals(value, true) || it.displayName.equals(value, true) }
                ?: PAID
    }
}

enum class OrderStatus(val displayName: String) {
    PENDING("Pending"),
    READY("Ready"),
    DELIVERED("Delivered");

    companion object {
        fun fromName(value: String): OrderStatus =
            entries.firstOrNull { it.name.equals(value, true) || it.displayName.equals(value, true) }
                ?: PENDING
    }
}

enum class DiscountType(val symbol: String) {
    AMOUNT("₹"),
    PERCENT("%")
}

@Serializable
@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val stock: Int,
    val barcode: String,
    val weightOrUnit: String = "",
    val isCustomBarcode: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class OrderLineItem(
    val productId: String,
    val name: String,
    val category: String,
    val unitPrice: Double,
    val quantity: Int,
    val customNote: String = ""
) {
    val lineTotal: Double get() = unitPrice * quantity
}

@Serializable
@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val barcode: String,
    val customerName: String,
    val customerPhone: String,
    val itemsJson: String,
    val subtotal: Double,
    val discountType: String,
    val discountValue: Double,
    val discountAmount: Double,
    val totalAmount: Double,
    val advancePaid: Double = 0.0,
    val paymentStatus: String,
    val orderStatus: String,
    val orderDate: String,
    val deliveryDate: String = "",
    val deliveryTime: String = "",
    val hasCake: Boolean = false,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val itemName: String,
    val category: String,
    val supplier: String,
    val cost: Double,
    val date: String,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class PoonamBackupPayload(
    val appName: String = "Poonam Cake",
    val schemaVersion: Int = 1,
    val exportedAt: String,
    val products: List<ProductEntity>,
    val orders: List<OrderEntity>,
    val expenses: List<ExpenseEntity>
)
