package com.inventrack.data.repository

import com.inventrack.data.api.RetrofitClient
import com.inventrack.data.models.LoginResponse
import com.inventrack.utils.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository {
    suspend fun login(email: String, password: String): NetworkResult<LoginResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = RetrofitClient.api.login(email, password)
                NetworkResult.Success(response)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error desconocido")
            }
        }
    }
}
