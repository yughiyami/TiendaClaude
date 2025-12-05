package com.example.bodegaclaude.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bodegaclaude.data.model.Product
import com.example.bodegaclaude.data.model.Sale
import com.example.bodegaclaude.data.repository.BodegaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
data class BodegaUiState(
    val products: List<Product> = emptyList(),
    val sales: List<Sale> = emptyList(),
    val totalSales: Double = 0.0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class BodegaViewModel(
    private val repository: BodegaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BodegaUiState())
    val uiState: StateFlow<BodegaUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadProducts()
        loadSales()
        loadTotalSales()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            repository.getAllProducts().collect { products ->
                _uiState.update { it.copy(products = products) }
            }
        }
    }

    private fun loadSales() {
        viewModelScope.launch {
            repository.getAllSales().collect { sales ->
                _uiState.update { it.copy(sales = sales) }
            }
        }
    }

    private fun loadTotalSales() {
        viewModelScope.launch {
            repository.getTotalSalesFlow().collect { total ->
                _uiState.update { it.copy(totalSales = total ?: 0.0) }
            }
        }
    }

    fun searchProducts(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            if (query.isBlank()) {
                loadProducts()
            } else {
                repository.searchProducts(query).collect { products ->
                    _uiState.update { it.copy(products = products) }
                }
            }
        }
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                repository.insertProduct(product)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Producto agregado exitosamente"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al agregar producto: ${e.message}"
                    )
                }
            }
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                repository.updateProduct(product)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Producto actualizado exitosamente"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al actualizar producto: ${e.message}"
                    )
                }
            }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                repository.deleteProduct(product)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Producto eliminado exitosamente"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al eliminar producto: ${e.message}"
                    )
                }
            }
        }
    }

    fun sellProduct(product: Product, cantidad: Int) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                val result = repository.sellProduct(product, cantidad)

                result.fold(
                    onSuccess = {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Venta realizada exitosamente"
                            )
                        }
                    },
                    onFailure = { error ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = error.message
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al realizar venta: ${e.message}"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}
