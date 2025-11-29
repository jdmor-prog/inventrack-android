package com.inventrack.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventrack.data.models.Product
import com.inventrack.data.models.ProductCreate
import com.inventrack.data.models.Stock
import com.inventrack.data.repository.InventoryRepository
import com.inventrack.data.repository.ProductRepository
import com.inventrack.utils.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductsViewModel : ViewModel() {
    private val productRepository = ProductRepository()
    private val inventoryRepository = InventoryRepository()

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _stock = MutableStateFlow<List<Stock>>(emptyList())
    val stock: StateFlow<List<Stock>> = _stock

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadProducts() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = productRepository.getProducts()) {
                is NetworkResult.Success -> {
                    _products.value = result.data ?: emptyList()
                    _error.value = null
                }
                is NetworkResult.Error -> {
                    _error.value = result.message
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun loadStock() {
        viewModelScope.launch {
            when (val result = inventoryRepository.getStock()) {
                is NetworkResult.Success -> {
                    _stock.value = result.data ?: emptyList()
                }
                else -> {}
            }
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            when (productRepository.deleteProduct(id)) {
                is NetworkResult.Success -> {
                    loadProducts()
                }
                is NetworkResult.Error -> {
                    _error.value = "Error al eliminar producto"
                }
                else -> {}
            }
        }
    }

    fun createProduct(name: String, barcode: String, price: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            val productCreate = ProductCreate(
                nombre = name,
                barcode = barcode,
                precio = price
            )
            when (val result = productRepository.createProduct(productCreate)) {
                is NetworkResult.Success -> {
                    _error.value = null
                    loadProducts()
                    if (_stock.value.isNotEmpty()) {
                        loadStock()
                    }
                }
                is NetworkResult.Error -> {
                    _error.value = result.message ?: "Error al crear producto"
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun updateProduct(id: Int, name: String, barcode: String, price: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            val productCreate = ProductCreate(
                nombre = name,
                barcode = barcode,
                precio = price
            )
            when (val result = productRepository.updateProduct(id, productCreate)) {
                is NetworkResult.Success -> {
                    _error.value = null
                    loadProducts()
                    if (_stock.value.isNotEmpty()) {
                        loadStock()
                    }
                }
                is NetworkResult.Error -> {
                    _error.value = result.message ?: "Error al actualizar producto"
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}
