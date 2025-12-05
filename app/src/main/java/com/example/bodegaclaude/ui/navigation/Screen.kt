package com.example.bodegaclaude.ui.navigation
sealed class Screen(val route: String) {
    object ProductList : Screen("product_list")
    object AddProduct : Screen("add_product")
    object EditProduct : Screen("edit_product/{productId}") {
        fun createRoute(productId: Int) = "edit_product/$productId"
    }
    object SellProduct : Screen("sell_product/{productId}") {
        fun createRoute(productId: Int) = "sell_product/$productId"
    }
    object SalesList : Screen("sales_list")
}
