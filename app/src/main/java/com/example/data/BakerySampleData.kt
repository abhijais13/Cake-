package com.example.data

import com.example.data.model.DiscountType
import com.example.data.model.ExpenseEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.util.FormatUtils
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object BakerySampleData {
    private val json = Json { encodeDefaults = true }

    fun sampleProducts(): List<ProductEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            // Cakes
            ProductEntity(
                id = "prod_cake_1",
                name = "Chocolate Truffle Cake",
                category = ProductCategory.CAKES.name,
                price = 850.0,
                stock = 6,
                barcode = "PCCAKE1001",
                weightOrUnit = "1 kg",
                isCustomBarcode = true,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_cake_2",
                name = "Pineapple Fresh Cream Cake",
                category = ProductCategory.CAKES.name,
                price = 450.0,
                stock = 8,
                barcode = "PCCAKE1002",
                weightOrUnit = "500 g",
                isCustomBarcode = true,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_cake_3",
                name = "Red Velvet Heart Cake",
                category = ProductCategory.CAKES.name,
                price = 1050.0,
                stock = 4,
                barcode = "PCCAKE1003",
                weightOrUnit = "1 kg",
                isCustomBarcode = true,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_cake_4",
                name = "Butterscotch Crunch Cake",
                category = ProductCategory.CAKES.name,
                price = 480.0,
                stock = 7,
                barcode = "PCCAKE1004",
                weightOrUnit = "500 g",
                isCustomBarcode = true,
                createdAt = now
            ),
            // Chips
            ProductEntity(
                id = "prod_chips_1",
                name = "Lay's Classic Salted",
                category = ProductCategory.CHIPS.name,
                price = 20.0,
                stock = 42,
                barcode = "8901491101813",
                weightOrUnit = "50 g",
                isCustomBarcode = false,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_chips_2",
                name = "Kurkure Masala Munch",
                category = ProductCategory.CHIPS.name,
                price = 20.0,
                stock = 36,
                barcode = "8901491502016",
                weightOrUnit = "82 g",
                isCustomBarcode = false,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_chips_3",
                name = "Uncle Chipps Spicy Treat",
                category = ProductCategory.CHIPS.name,
                price = 20.0,
                stock = 28,
                barcode = "8901491103022",
                weightOrUnit = "50 g",
                isCustomBarcode = false,
                createdAt = now
            ),
            // Cold Drinks
            ProductEntity(
                id = "prod_drink_1",
                name = "Coca-Cola Pet Bottle",
                category = ProductCategory.COLD_DRINKS.name,
                price = 45.0,
                stock = 24,
                barcode = "5449000000996",
                weightOrUnit = "750 ml",
                isCustomBarcode = false,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_drink_2",
                name = "Sprite Refresh Bottle",
                category = ProductCategory.COLD_DRINKS.name,
                price = 45.0,
                stock = 20,
                barcode = "5449000014535",
                weightOrUnit = "750 ml",
                isCustomBarcode = false,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_drink_3",
                name = "Frooti Mango Tetra",
                category = ProductCategory.COLD_DRINKS.name,
                price = 15.0,
                stock = 48,
                barcode = "8902579001011",
                weightOrUnit = "200 ml",
                isCustomBarcode = false,
                createdAt = now
            ),
            // Biscuits
            ProductEntity(
                id = "prod_bisc_1",
                name = "Parle-G Gold Biscuits",
                category = ProductCategory.BISCUITS.name,
                price = 10.0,
                stock = 60,
                barcode = "8901719110016",
                weightOrUnit = "100 g",
                isCustomBarcode = false,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_bisc_2",
                name = "Good Day Butter Cookies",
                category = ProductCategory.BISCUITS.name,
                price = 35.0,
                stock = 30,
                barcode = "8901063014015",
                weightOrUnit = "150 g",
                isCustomBarcode = false,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_bisc_3",
                name = "Oreo Vanilla Cream",
                category = ProductCategory.BISCUITS.name,
                price = 35.0,
                stock = 25,
                barcode = "7622201756581",
                weightOrUnit = "120 g",
                isCustomBarcode = false,
                createdAt = now
            ),
            // Toffee / Chocolates
            ProductEntity(
                id = "prod_choc_1",
                name = "Dairy Milk Silk",
                category = ProductCategory.CHOCOLATES.name,
                price = 85.0,
                stock = 22,
                barcode = "7622201148423",
                weightOrUnit = "60 g",
                isCustomBarcode = false,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_choc_2",
                name = "KitKat 4-Finger",
                category = ProductCategory.CHOCOLATES.name,
                price = 35.0,
                stock = 35,
                barcode = "8901058851298",
                weightOrUnit = "38 g",
                isCustomBarcode = false,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_choc_3",
                name = "Melody Chocolaty Toffee Pack",
                category = ProductCategory.CHOCOLATES.name,
                price = 50.0,
                stock = 18,
                barcode = "8901491900119",
                weightOrUnit = "50 pcs",
                isCustomBarcode = false,
                createdAt = now
            ),
            // Water Bottles
            ProductEntity(
                id = "prod_water_1",
                name = "Bisleri Mineral Water",
                category = ProductCategory.WATER_BOTTLES.name,
                price = 20.0,
                stock = 54,
                barcode = "8906002000107",
                weightOrUnit = "1 L",
                isCustomBarcode = false,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_water_2",
                name = "Kinley Drinking Water",
                category = ProductCategory.WATER_BOTTLES.name,
                price = 10.0,
                stock = 40,
                barcode = "8901764042218",
                weightOrUnit = "500 ml",
                isCustomBarcode = false,
                createdAt = now
            ),
            // Namkeen
            ProductEntity(
                id = "prod_namk_1",
                name = "Haldiram's Aloo Bhujia",
                category = ProductCategory.NAMKEEN.name,
                price = 55.0,
                stock = 26,
                barcode = "8904063200105",
                weightOrUnit = "200 g",
                isCustomBarcode = false,
                createdAt = now
            ),
            ProductEntity(
                id = "prod_namk_2",
                name = "Bikaji Bikaneri Bhujia",
                category = ProductCategory.NAMKEEN.name,
                price = 60.0,
                stock = 20,
                barcode = "8901425001124",
                weightOrUnit = "200 g",
                isCustomBarcode = false,
                createdAt = now
            )
        )
    }

    fun sampleOrders(): List<OrderEntity> {
        val today = FormatUtils.todayIso()
        val tomorrow = FormatUtils.tomorrowIso()
        val now = System.currentTimeMillis()

        val order1Items = listOf(
            OrderLineItem("prod_cake_1", "Chocolate Truffle Cake (1 kg)", ProductCategory.CAKES.name, 850.0, 1, "Happy Birthday Aarav"),
            OrderLineItem("prod_chips_1", "Lay's Classic Salted", ProductCategory.CHIPS.name, 20.0, 2),
            OrderLineItem("prod_drink_1", "Coca-Cola Pet Bottle", ProductCategory.COLD_DRINKS.name, 45.0, 1)
        )
        val order2Items = listOf(
            OrderLineItem("prod_cake_2", "Pineapple Fresh Cream Cake (500 g)", ProductCategory.CAKES.name, 450.0, 1, "Anniversary Wishes")
        )
        val order3Items = listOf(
            OrderLineItem("prod_bisc_3", "Oreo Vanilla Cream", ProductCategory.BISCUITS.name, 35.0, 2),
            OrderLineItem("prod_drink_2", "Sprite Refresh Bottle", ProductCategory.COLD_DRINKS.name, 45.0, 1),
            OrderLineItem("prod_namk_1", "Haldiram's Aloo Bhujia", ProductCategory.NAMKEEN.name, 55.0, 1)
        )
        val order4Items = listOf(
            OrderLineItem("prod_cake_3", "Red Velvet Heart Cake (1 kg)", ProductCategory.CAKES.name, 1050.0, 1, "Eggless")
        )

        return listOf(
            OrderEntity(
                id = "PC-101",
                barcode = "PCORD101",
                customerName = "Priya Sharma",
                customerPhone = "9876543210",
                itemsJson = json.encodeToString(order1Items),
                subtotal = 935.0,
                discountType = DiscountType.AMOUNT.name,
                discountValue = 35.0,
                discountAmount = 35.0,
                totalAmount = 900.0,
                advancePaid = 500.0,
                paymentStatus = PaymentStatus.ADVANCE.name,
                orderStatus = OrderStatus.PENDING.name,
                orderDate = today,
                deliveryDate = today,
                deliveryTime = "05:30 PM",
                hasCake = true,
                notes = "Write 'Happy Birthday Aarav' in gold icing",
                createdAt = now - 3600_000
            ),
            OrderEntity(
                id = "PC-102",
                barcode = "PCORD102",
                customerName = "Rahul Verma",
                customerPhone = "9811223344",
                itemsJson = json.encodeToString(order2Items),
                subtotal = 450.0,
                discountType = DiscountType.AMOUNT.name,
                discountValue = 0.0,
                discountAmount = 0.0,
                totalAmount = 450.0,
                advancePaid = 450.0,
                paymentStatus = PaymentStatus.PAID.name,
                orderStatus = OrderStatus.READY.name,
                orderDate = today,
                deliveryDate = today,
                deliveryTime = "07:15 PM",
                hasCake = true,
                notes = "Include 2 sparkler candles",
                createdAt = now - 7200_000
            ),
            OrderEntity(
                id = "PC-103",
                barcode = "PCORD103",
                customerName = "Walk-in Customer",
                customerPhone = "",
                itemsJson = json.encodeToString(order3Items),
                subtotal = 170.0,
                discountType = DiscountType.AMOUNT.name,
                discountValue = 0.0,
                discountAmount = 0.0,
                totalAmount = 170.0,
                advancePaid = 170.0,
                paymentStatus = PaymentStatus.PAID.name,
                orderStatus = OrderStatus.DELIVERED.name,
                orderDate = today,
                deliveryDate = "",
                deliveryTime = "",
                hasCake = false,
                notes = "",
                createdAt = now - 10800_000
            ),
            OrderEntity(
                id = "PC-104",
                barcode = "PCORD104",
                customerName = "Ananya Gupta",
                customerPhone = "9922334455",
                itemsJson = json.encodeToString(order4Items),
                subtotal = 1050.0,
                discountType = DiscountType.PERCENT.name,
                discountValue = 5.0,
                discountAmount = 52.5,
                totalAmount = 997.5,
                advancePaid = 400.0,
                paymentStatus = PaymentStatus.ADVANCE.name,
                orderStatus = OrderStatus.PENDING.name,
                orderDate = today,
                deliveryDate = tomorrow,
                deliveryTime = "04:00 PM",
                hasCake = true,
                notes = "100% Eggless heart shape",
                createdAt = now - 14400_000
            )
        )
    }

    fun sampleExpenses(): List<ExpenseEntity> {
        val today = FormatUtils.todayIso()
        val now = System.currentTimeMillis()
        return listOf(
            ExpenseEntity(
                id = "exp_1",
                itemName = "Amul Fresh Cream & Whipping Topping (5L)",
                category = "Raw Materials",
                supplier = "Mahadev Dairy Agency",
                cost = 980.0,
                date = today,
                notes = "Morning bakery batch",
                createdAt = now - 1200_000
            ),
            ExpenseEntity(
                id = "exp_2",
                itemName = "Lay's & Kurkure Assorted Carton (40 pcs)",
                category = "Chips & Snacks",
                supplier = "Shree Balaji Distributors",
                cost = 640.0,
                date = today,
                notes = "Counter rack refill",
                createdAt = now - 5400_000
            ),
            ExpenseEntity(
                id = "exp_3",
                itemName = "Cake Boxes & Gold Bases (25 sets)",
                category = "Packaging",
                supplier = "Gupta Packagers",
                cost = 450.0,
                date = today,
                notes = "1kg & 500g boxes",
                createdAt = now - 9000_000
            )
        )
    }
}
