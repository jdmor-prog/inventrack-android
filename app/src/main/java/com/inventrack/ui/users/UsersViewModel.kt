package com.inventrack.ui.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventrack.data.models.User
import com.inventrack.data.models.UserCreate
import com.inventrack.data.models.UserUpdate
import com.inventrack.data.repository.UsersRepository
import com.inventrack.utils.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UsersViewModel : ViewModel() {
    private val usersRepository = UsersRepository()

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    fun loadUsers() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = usersRepository.getUsers()) {
                is NetworkResult.Success -> {
                    _users.value = result.data ?: emptyList()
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

    fun createUser(name: String, email: String, password: String, roleId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val userCreate = UserCreate(
                nombre = name,
                email = email,
                contraseña = password,
                id_rol = roleId
            )
            when (val result = usersRepository.createUser(userCreate)) {
                is NetworkResult.Success -> {
                    _successMessage.value = "Usuario creado exitosamente"
                    _error.value = null
                    loadUsers()
                }
                is NetworkResult.Error -> {
                    _error.value = result.message ?: "Error al crear usuario"
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun updateUser(userId: Int, name: String?, email: String?, password: String?, roleId: Int?) {
        viewModelScope.launch {
            _isLoading.value = true
            val userUpdate = UserUpdate(
                nombre = name,
                email = email,
                contraseña = password,
                id_rol = roleId
            )
            when (val result = usersRepository.updateUser(userId, userUpdate)) {
                is NetworkResult.Success -> {
                    _successMessage.value = "Usuario actualizado exitosamente"
                    _error.value = null
                    loadUsers()
                }
                is NetworkResult.Error -> {
                    _error.value = result.message ?: "Error al actualizar usuario"
                }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun clearMessages() {
        _error.value = null
        _successMessage.value = null
    }
}
