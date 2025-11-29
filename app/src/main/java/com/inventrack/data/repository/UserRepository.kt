package com.inventrack.data.repository

import com.inventrack.data.api.RetrofitClient
import com.inventrack.data.models.User
import com.inventrack.data.models.UserCreate
import com.inventrack.data.models.UserUpdate
import com.inventrack.utils.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UsersRepository {
    // Current user profile
    suspend fun getMe(): NetworkResult<User> {
        return withContext(Dispatchers.IO) {
            try {
                val user = RetrofitClient.api.getMe()
                NetworkResult.Success(user)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al cargar perfil")
            }
        }
    }

    suspend fun updateProfile(user: UserUpdate): NetworkResult<User> {
        return withContext(Dispatchers.IO) {
            try {
                val updatedUser = RetrofitClient.api.updateProfile(user)
                NetworkResult.Success(updatedUser)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al actualizar perfil")
            }
        }
    }

    // Admin functions
    suspend fun getUsers(): NetworkResult<List<User>> {
        return withContext(Dispatchers.IO) {
            try {
                val users = RetrofitClient.api.getUsers()
                NetworkResult.Success(users)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al cargar usuarios")
            }
        }
    }

    suspend fun createUser(user: UserCreate): NetworkResult<User> {
        return withContext(Dispatchers.IO) {
            try {
                val newUser = RetrofitClient.api.createUser(user)
                NetworkResult.Success(newUser)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al crear usuario")
            }
        }
    }

    suspend fun updateUser(userId: Int, user: UserUpdate): NetworkResult<User> {
        return withContext(Dispatchers.IO) {
            try {
                val updatedUser = RetrofitClient.api.updateUser(userId, user)
                NetworkResult.Success(updatedUser)
            } catch (e: Exception) {
                NetworkResult.Error(e.message ?: "Error al actualizar usuario")
            }
        }
    }
}
