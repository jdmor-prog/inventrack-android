package com.inventrack.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventrack.data.models.User
import com.inventrack.data.models.UserUpdate
import com.inventrack.data.repository.UsersRepository
import com.inventrack.utils.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    private val userRepository = UsersRepository()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    fun loadProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = userRepository.getMe()) {
                is NetworkResult.Success -> {
                    _user.value = result.data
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

    fun updateProfile(name: String?, email: String?, password: String?) {
        viewModelScope.launch {
            val update = UserUpdate(
                nombre = name?.takeIf { it.isNotBlank() },
                email = email?.takeIf { it.isNotBlank() },
                contraseña = password?.takeIf { it.isNotBlank() }
            )

            when (userRepository.updateProfile(update)) {
                is NetworkResult.Success -> {
                    _successMessage.value = "Perfil actualizado exitosamente"
                    loadProfile()
                }
                is NetworkResult.Error -> {
                    _error.value = "Error al actualizar perfil"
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
