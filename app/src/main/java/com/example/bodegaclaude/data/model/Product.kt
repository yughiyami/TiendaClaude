package com.example.bodegaclaude.data.model


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val stock: Int,
    val categoria: String,
    val codigoBarras: String = "",
    val fechaCreacion: Long = System.currentTimeMillis()
)
