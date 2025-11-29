package com.inventrack.ui.warehouses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventrack.data.models.*
import com.inventrack.data.repository.InventoryRepository
import com.inventrack.data.repository.ProductRepository
import com.inventrack.utils.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WarehousesViewModel : ViewModel() {
    private val inventoryRepository = InventoryRepository()
    private val productRepository = ProductRepository()

    private val _warehouses = MutableStateFlow<List<Warehouse>>(emptyList())
    val warehouses: StateFlow<List<Warehouse>> = _warehouses

    private val _stock = MutableStateFlow<List<Stock>>(emptyList())
    val stock: StateFlow<List<Stock>> = _stock

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    fun loadWarehouses() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = inventoryRepository.getWarehouses()) {
                is NetworkResult.Success -> {
                    _warehouses.value = result.data ?: emptyList()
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

    fun loadProducts() {
        viewModelScope.launch {
            when (val result = productRepository.getProducts()) {
                is NetworkResult.Success -> {
                    _products.value = result.data ?: emptyList()
                }
                else -> {}
            }
        }
    }

    fun createWarehouse(name: String) {
        viewModelScope.launch {
            when (inventoryRepository.createWarehouse(WarehouseCreate(name))) {
                is NetworkResult.Success -> {
                    _successMessage.value = "Almacén creado exitosamente"
                    loadWarehouses()
                }
                is NetworkResult.Error -> {
                    _error.value = "Error al crear almacén"
                }
                else -> {}
            }
        }
    }

    fun addProductToWarehouse(productId: Int, warehouseId: Int) {
        viewModelScope.launch {
            when (inventoryRepository.createStock(StockCreate(productId, warehouseId, 0))) {
                is NetworkResult.Success -> {
                    _successMessage.value = "Producto agregado al almacén"
                    loadStock()
                }
                is NetworkResult.Error -> {
                    _error.value = "Error al agregar producto"
                }
                else -> {}
            }
        }
    }

    fun removeStockFromWarehouse(stockId: Int) {
        viewModelScope.launch {
            when (inventoryRepository.deleteStock(stockId)) {
                is NetworkResult.Success -> {
                    _successMessage.value = "Producto eliminado del almacén"
                    loadStock()
                }
                is NetworkResult.Error -> {
                    _error.value = "Error al eliminar producto"
                }
                else -> {}
            }
        }
    }

    fun clearMessages() {
        _error.value = null
        _successMessage.value = null
    }
}
