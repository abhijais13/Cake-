package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DiscountType
import com.example.data.model.ExpenseEntity
import com.example.data.model.PaymentStatus
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.ui.PosCartState

enum class BuySellTab(val title: String) {
    POS("Quick Bill"),
    INVENTORY("Inventory"),
    EXPENSES("Expenses")
}

@Composable
fun BuyAndSellScreen(
    selectedTab: BuySellTab,
    onSelectTab: (BuySellTab) -> Unit,
    products: List<ProductEntity>,
    expenses: List<ExpenseEntity>,
    cartState: PosCartState,
    isWideScreen: Boolean,
    prefillBarcodeForNewProduct: String?,
    onClearPrefillBarcode: () -> Unit,
    onAddProductToCart: (ProductEntity) -> Unit,
    onAddCustomCakeToCart: (String, String, Double, String) -> Unit,
    onUpdateCartItemQty: (String, Int) -> Unit,
    onUpdateCartCustomer: (String, String) -> Unit,
    onUpdateCartDiscount: (DiscountType, String) -> Unit,
    onUpdateCartPayment: (PaymentStatus, String) -> Unit,
    onUpdateCartDates: (String, String, String, Boolean) -> Unit,
    onUpdateCartNotes: (String) -> Unit,
    onClearCart: () -> Unit,
    onCheckoutCart: () -> Unit,
    onOpenScanner: () -> Unit,
    onSaveProduct: (String?, String, ProductCategory, Double, Int, String, String, Boolean) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onAddExpense: (String, String, String, Double, String, String) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            BuySellTab.entries.forEachIndexed { index, tab ->
                SegmentedButton(
                    selected = selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    shape = SegmentedButtonDefaults.itemShape(index, BuySellTab.entries.size)
                ) {
                    Text(tab.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        when (selectedTab) {
            BuySellTab.POS -> PosBillingTab(
                products = products,
                cartState = cartState,
                isWideScreen = isWideScreen,
                onAddProduct = onAddProductToCart,
                onAddCustomCake = onAddCustomCakeToCart,
                onUpdateItemQty = onUpdateCartItemQty,
                onUpdateCustomer = onUpdateCartCustomer,
                onUpdateDiscount = onUpdateCartDiscount,
                onUpdatePayment = onUpdateCartPayment,
                onUpdateDates = onUpdateCartDates,
                onUpdateNotes = onUpdateCartNotes,
                onClearCart = onClearCart,
                onCheckout = onCheckoutCart,
                onOpenScanner = onOpenScanner
            )

            BuySellTab.INVENTORY -> InventoryTab(
                products = products,
                prefillBarcode = prefillBarcodeForNewProduct,
                onClearPrefillBarcode = onClearPrefillBarcode,
                onSaveProduct = onSaveProduct,
                onDeleteProduct = onDeleteProduct
            )

            BuySellTab.EXPENSES -> ExpensesTab(
                expenses = expenses,
                onAddExpense = onAddExpense,
                onDeleteExpense = onDeleteExpense
            )
        }
    }
}
