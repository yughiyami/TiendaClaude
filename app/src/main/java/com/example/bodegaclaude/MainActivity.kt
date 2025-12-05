package com.example.bodegaclaude

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bodegaclaude.data.database.BodegaDatabase
import com.example.bodegaclaude.data.repository.BodegaRepository
import com.example.bodegaclaude.ui.navigation.Screen
import com.example.bodegaclaude.ui.screens.*
import com.example.bodegaclaude.ui.theme.BodegaClaudeTheme
import com.example.bodegaclaude.ui.viewmodel.BodegaViewModel
import com.example.bodegaclaude.ui.viewmodel.BodegaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = BodegaDatabase.getDatabase(applicationContext)
        val repository = BodegaRepository(
            productDao = database.productDao(),
            saleDao = database.saleDao()
        )

        setContent {
            BodegaClaudeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BodegaApp(repository = repository)
                }
            }
        }
    }
}

@Composable
fun BodegaApp(repository: BodegaRepository) {
    val navController = rememberNavController()
    val viewModel: BodegaViewModel = viewModel(
        factory = BodegaViewModelFactory(repository)
    )

    NavHost(
        navController = navController,
        startDestination = Screen.ProductList.route
    ) {
        composable(Screen.ProductList.route) {
            ProductListScreen(
                viewModel = viewModel,
                onNavigateToAdd = {
                    navController.navigate(Screen.AddProduct.route)
                },
                onNavigateToEdit = { productId ->
                    navController.navigate(Screen.EditProduct.createRoute(productId))
                },
                onNavigateToSell = { productId ->
                    navController.navigate(Screen.SellProduct.createRoute(productId))
                },
                onNavigateToSales = {
                    navController.navigate(Screen.SalesList.route)
                }
            )
        }

        composable(Screen.AddProduct.route) {
            AddProductScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.EditProduct.route,
            arguments = listOf(
                navArgument("productId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            EditProductScreen(
                productId = productId,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.SellProduct.route,
            arguments = listOf(
                navArgument("productId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            SellProductScreen(
                productId = productId,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.SalesList.route) {
            SalesListScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}