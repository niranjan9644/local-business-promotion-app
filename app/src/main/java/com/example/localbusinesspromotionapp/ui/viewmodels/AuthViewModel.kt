package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.FirebaseAuthRepository
import com.example.localbusinesspromotionapp.data.models.ChangePasswordRequest
import com.example.localbusinesspromotionapp.data.models.LoginRequest
import com.example.localbusinesspromotionapp.data.models.RegisterRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class SignInSuccess(val role: String) : AuthState()
    object SignUpSuccess : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FirebaseAuthRepository()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _changePasswordState = MutableStateFlow<AuthState>(AuthState.Idle)
    val changePasswordState: StateFlow<AuthState> = _changePasswordState.asStateFlow()

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.signIn(LoginRequest(email, password))
            result.onSuccess { role ->
                _authState.value = AuthState.SignInSuccess(role)
            }.onFailure { error ->
                _authState.value = AuthState.Error(error.message ?: "Sign In Failed")
            }
        }
    }

    fun signUp(fullName: String, email: String, password: String, isCustomer: Boolean) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.register(RegisterRequest(fullName, email, password, isCustomer))
            result.onSuccess {
                _authState.value = AuthState.SignUpSuccess
            }.onFailure { error ->
                _authState.value = AuthState.Error(error.message ?: "Sign Up Failed")
            }
        }
    }

    fun changePassword(request: ChangePasswordRequest) {
        viewModelScope.launch {
            _changePasswordState.value = AuthState.Loading
            val result = repository.changePassword(request)
            result.onSuccess {
                _changePasswordState.value = AuthState.Success
            }.onFailure { error ->
                _changePasswordState.value = AuthState.Error(error.message ?: "Change Password Failed")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
        _changePasswordState.value = AuthState.Idle
    }
}
