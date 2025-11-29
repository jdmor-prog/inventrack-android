package com.inventrack.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventrack.data.repository.AuthRepository
import com.inventrack.utils.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _loginState = MutableStateFlow<NetworkResult<String>?>(null)
    val loginState: StateFlow<NetworkResult<String>?> = _loginState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = NetworkResult.Loading()
            val result = repository.login(email, password)
            _loginState.value = when (result) {
                is NetworkResult.Success -> NetworkResult.Success(result.data!!.access_token)
                is NetworkResult.Error -> NetworkResult.Error(result.message ?: "Error desconocido")
                is NetworkResult.Loading -> NetworkResult.Loading()
            }
        }
    }

    fun resetState() {
        _loginState.value = null
    }
}
