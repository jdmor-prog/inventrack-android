package com.inventrack.ui.movements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventrack.data.models.*
import com.inventrack.data.repository.InventoryRepository
import com.inventrack.data.repository.ProductRepository
import com.inventrack.utils.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MovementsViewModel : ViewModel() {
    private val inventoryRepository = InventoryRepository()
    private val productRepository = ProductRepository()

    private val _entries = MutableStateFlow<List<Entry>>(emptyList())
    val entries: StateFlow<List<Entry>> = _entries

    private val _exits = MutableStateFlow<List<Exit>>(emptyList())
    val exits: StateFlow<List<Exit>> = _exits

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _warehouses = MutableStateFlow<List<Warehouse>>(emptyList())
    val warehouses: StateFlow<List<Warehouse>> = _warehouses

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            
            // Load all data in parallel
            launch { loadEntries() }
            launch { loadExits() }
            launch { loadProducts() }
            launch { loadWarehouses() }
            
            _isLoading.value = false
        }
    }

    private suspend fun loadEntries() {
        when (val result = inventoryRepository.getEntries()) {
            is NetworkResult.Success -> {
                _entries.value = result.data ?: emptyList()
            }
            is NetworkResult.Error -> {
                _error.value = result.message
            }
            else -> {}
        }
    }

    private suspend fun loadExits() {
        when (val result = inventoryRepository.getExits()) {
            is NetworkResult.Success -> {
                _exits.value = result.data ?: emptyList()
            }
            else -> {}
        }
    }

    private suspend fun loadProducts() {
        when (val result = productRepository.getProducts()) {
            is NetworkResult.Success -> {
                _products.value = result.data ?: emptyList()
            }
            else -> {}
        }
    }

    private suspend fun loadWarehouses() {
        when (val result = inventoryRepository.getWarehouses()) {
            is NetworkResult.Success -> {
                _warehouses.value = result.data ?: emptyList()
            }
            else -> {}
        }
    }

    fun createEntry(productId: Int, warehouseId: Int, quantity: Int, notes: String) {
        viewModelScope.launch {
            val entry = EntryCreate(
                id_almacen = warehouseId,
                id_producto = productId,
                cantidad = quantity,
                observaciones = notes.ifBlank { null }
            )
            
            when (inventoryRepository.createEntry(entry)) {
                is NetworkResult.Success -> {
                    _successMessage.value = "Entrada registrada exitosamente"
                    loadEntries()
                }
                is NetworkResult.Error -> {
                    _error.value = "Error al registrar entrada"
                }
                else -> {}
            }
        }
    }

    fun createExit(productId: Int, quantity: Int, reason: String) {
        viewModelScope.launch {
            val exit = ExitCreate(
                id_producto = productId,
                cantidad = quantity,
                motivo = reason.ifBlank { null }
            )
            
            when (inventoryRepository.createExit(exit)) {
                is NetworkResult.Success -> {
                    _successMessage.value = "Salida registrada exitosamente"
                    loadExits()
                }
                is NetworkResult.Error -> {
                    _error.value = "Error al registrar salida"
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
