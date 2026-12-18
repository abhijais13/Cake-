package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.model.ExpenseEntity
import com.example.data.model.OrderEntity
import com.example.data.model.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BakeryDao {
    @Query("SELECT * FROM products ORDER BY category ASC, name ASC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products")
    suspend fun getAllProductsOnce(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun findProductByBarcode(barcode: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: String)

    @Query("UPDATE products SET stock = MAX(0, stock - :delta) WHERE id = :productId")
    suspend fun decrementProductStock(productId: String, delta: Int)

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders")
    suspend fun getAllOrdersOnce(): List<OrderEntity>

    @Query("SELECT * FROM orders WHERE barcode = :barcode OR id = :barcode LIMIT 1")
    suspend fun findOrderByBarcodeOrId(barcode: String): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<OrderEntity>)

    @Query("UPDATE orders SET orderStatus = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String)

    @Query("UPDATE orders SET paymentStatus = :paymentStatus, advancePaid = :advancePaid WHERE id = :orderId")
    suspend fun updateOrderPayment(orderId: String, paymentStatus: String, advancePaid: Double)

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun deleteOrderById(id: String)

    @Query("SELECT * FROM expenses ORDER BY date DESC, createdAt DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses")
    suspend fun getAllExpensesOnce(): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpense(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: String)

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    @Query("DELETE FROM orders")
    suspend fun clearOrders()

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    @Transaction
    suspend fun clearAllData() {
        clearProducts()
        clearOrders()
        clearExpenses()
    }

    @Transaction
    suspend fun replaceAllData(
        products: List<ProductEntity>,
        orders: List<OrderEntity>,
        expenses: List<ExpenseEntity>
    ) {
        clearAllData()
        insertProducts(products)
        insertOrders(orders)
        insertExpenses(expenses)
    }
}
