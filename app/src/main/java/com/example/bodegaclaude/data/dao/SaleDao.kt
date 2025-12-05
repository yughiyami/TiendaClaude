package com.example.bodegaclaude.data.dao

import androidx.room.*
import com.example.bodegaclaude.data.model.Sale
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    @Query("SELECT * FROM sales ORDER BY fecha DESC")
    fun getAllSales(): Flow<List<Sale>>

    @Query("SELECT * FROM sales WHERE id = :id")
    suspend fun getSaleById(id: Int): Sale?

    @Query("SELECT * FROM sales WHERE fecha >= :startDate AND fecha <= :endDate ORDER BY fecha DESC")
    fun getSalesByDateRange(startDate: Long, endDate: Long): Flow<List<Sale>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: Sale): Long

    @Delete
    suspend fun deleteSale(sale: Sale)

    @Query("SELECT SUM(total) FROM sales WHERE fecha >= :startDate AND fecha <= :endDate")
    suspend fun getTotalSales(startDate: Long, endDate: Long): Double?

    @Query("SELECT SUM(total) FROM sales")
    fun getTotalSalesFlow(): Flow<Double?>
}
