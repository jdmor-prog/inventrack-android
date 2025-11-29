package com.inventrack.data.repository

import com.inventrack.data.api.RetrofitClient
import com.inventrack.data.models.Product
import com.inventrack.data.models.ProductCreate
import com.inventrack.utils.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProductRepository {
    suspend fun getProducts(): NetworkResult<List<Product>> {
        return withContext(Dispatchers.IO) {
            try {
                val products = RetrofitClient.api.getProducts()
                NetworkResult.Success(products)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al cargar productos")
            }
        }
    }

    suspend fun createProduct(product: ProductCreate): NetworkResult<Product> {
        return withContext(Dispatchers.IO) {
            try {
                val newProduct = RetrofitClient.api.createProduct(product)
                NetworkResult.Success(newProduct)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al crear producto")
            }
        }
    }

    suspend fun updateProduct(id: Int, product: ProductCreate): NetworkResult<Product> {
        return withContext(Dispatchers.IO) {
            try {
                val updatedProduct = RetrofitClient.api.updateProduct(id, product)
                NetworkResult.Success(updatedProduct)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al actualizar producto")
            }
        }
    }

    suspend fun deleteProduct(id: Int): NetworkResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                RetrofitClient.api.deleteProduct(id)
                NetworkResult.Success(Unit)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al eliminar producto")
            }
        }
    }
}
