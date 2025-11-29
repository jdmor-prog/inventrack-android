package com.inventrack.data.repository

import com.inventrack.data.api.RetrofitClient
import com.inventrack.data.models.*
import com.inventrack.utils.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InventoryRepository {
    suspend fun getWarehouses(): NetworkResult<List<Warehouse>> {
        return withContext(Dispatchers.IO) {
            try {
                val warehouses = RetrofitClient.api.getWarehouses()
                NetworkResult.Success(warehouses)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al cargar almacenes")
            }
        }
    }

    suspend fun createWarehouse(warehouse: WarehouseCreate): NetworkResult<Warehouse> {
        return withContext(Dispatchers.IO) {
            try {
                val newWarehouse = RetrofitClient.api.createWarehouse(warehouse)
                NetworkResult.Success(newWarehouse)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al crear almacén")
            }
        }
    }

    suspend fun getStock(): NetworkResult<List<Stock>> {
        return withContext(Dispatchers.IO) {
            try {
                val stock = RetrofitClient.api.getStock()
                NetworkResult.Success(stock)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al cargar stock")
            }
        }
    }

    suspend fun createEntry(entry: EntryCreate): NetworkResult<Entry> {
        return withContext(Dispatchers.IO) {
            try {
                val newEntry = RetrofitClient.api.createEntry(entry)
                NetworkResult.Success(newEntry)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al registrar entrada")
            }
        }
    }

    suspend fun createExit(exit: ExitCreate): NetworkResult<Exit> {
        return withContext(Dispatchers.IO) {
            try {
                val newExit = RetrofitClient.api.createExit(exit)
                NetworkResult.Success(newExit)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al registrar salida")
            }
        }
    }

    suspend fun getEntries(): NetworkResult<List<Entry>> {
        return withContext(Dispatchers.IO) {
            try {
                val entries = RetrofitClient.api.getEntries()
                NetworkResult.Success(entries)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al cargar entradas")
            }
        }
    }

    suspend fun getExits(): NetworkResult<List<Exit>> {
        return withContext(Dispatchers.IO) {
            try {
                val exits = RetrofitClient.api.getExits()
                NetworkResult.Success(exits)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al cargar salidas")
            }
        }
    }

    suspend fun createStock(stock: StockCreate): NetworkResult<Stock> {
        return withContext(Dispatchers.IO) {
            try {
                val newStock = RetrofitClient.api.createStock(stock)
                NetworkResult.Success(newStock)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al crear stock")
            }
        }
    }

    suspend fun deleteStock(id: Int): NetworkResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                RetrofitClient.api.deleteStock(id)
                NetworkResult.Success(Unit)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al eliminar stock")
            }
        }
    }
}
