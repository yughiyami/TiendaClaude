package com.example.bodegaclaude.data.repository

import com.example.bodegaclaude.data.dao.ProductDao
import com.example.bodegaclaude.data.dao.SaleDao
import com.example.bodegaclaude.data.model.Product
import com.example.bodegaclaude.data.model.Sale
import kotlinx.coroutines.flow.Flow

class BodegaRepository(
    private val productDao: ProductDao,
    private val saleDao: SaleDao
) {
    // Product operations
    fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()

    fun searchProducts(query: String): Flow<List<Product>> = productDao.searchProducts(query)

    suspend fun getProductById(id: Int): Product? = productDao.getProductById(id)

    suspend fun insertProduct(product: Product): Long = productDao.insertProduct(product)

    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)

    suspend fun deleteProduct(product: Product) = productDao.deleteProduct(product)

    suspend fun deleteProductById(id: Int) = productDao.deleteProductById(id)

    // Sale operations
    fun getAllSales(): Flow<List<Sale>> = saleDao.getAllSales()

    suspend fun getSaleById(id: Int): Sale? = saleDao.getSaleById(id)

    fun getSalesByDateRange(startDate: Long, endDate: Long): Flow<List<Sale>> =
        saleDao.getSalesByDateRange(startDate, endDate)

    suspend fun insertSale(sale: Sale): Long = saleDao.insertSale(sale)

    suspend fun deleteSale(sale: Sale) = saleDao.deleteSale(sale)

    suspend fun getTotalSales(startDate: Long, endDate: Long): Double? =
        saleDao.getTotalSales(startDate, endDate)

    fun getTotalSalesFlow(): Flow<Double?> = saleDao.getTotalSalesFlow()

    // Business logic for selling a product
    suspend fun sellProduct(product: Product, cantidad: Int): Result<Sale> {
        return try {
            if (product.stock < cantidad) {
                Result.failure(Exception("Stock insuficiente. Disponible: ${product.stock}"))
            } else {
                val sale = Sale(
                    productId = product.id,
                    productName = product.nombre,
                    cantidad = cantidad,
                    precioUnitario = product.precio,
                    total = product.precio * cantidad
                )

                productDao.reduceStock(product.id, cantidad)
                saleDao.insertSale(sale)

                Result.success(sale)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
