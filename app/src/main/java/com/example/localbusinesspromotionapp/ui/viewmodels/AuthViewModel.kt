package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.FirebaseAuthRepository
import com.example.localbusinesspromotionapp.data.UserProfileData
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
    data class SignInSuccess(val profile: UserProfileData) : AuthState()
    data class SignUpSuccess(val profile: UserProfileData, val code: String = "") : AuthState()
    data class EmailOtpSent(val email: String, val code: String = "") : AuthState()
    data class EmailOtpVerified(val email: String) : AuthState()
    data class PasswordResetSent(val email: String) : AuthState()
    data class OtpError(val message: String) : AuthState()
    data class TooManyRequests(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FirebaseAuthRepository()
    private val TAG = "AuthViewModel"

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _changePasswordState = MutableStateFlow<AuthState>(AuthState.Idle)
    val changePasswordState: StateFlow<AuthState> = _changePasswordState.asStateFlow()

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.signIn(LoginRequest(email, password))
            result.onSuccess { profile ->
                _authState.value = AuthState.SignInSuccess(profile)
            }.onFailure { error ->
                _authState.value = AuthState.Error(error.message ?: "Sign In Failed")
            }
        }
    }

    fun signInWithGoogle(
        idToken: String? = null,
        email: String,
        name: String = "",
        photoUrl: String = "",
        role: String = "customer"
    ) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.signInWithGoogle(idToken, email, name, photoUrl, role)
            result.onSuccess { profile ->
                _authState.value = AuthState.SignInSuccess(profile)
            }.onFailure { error ->
                _authState.value = AuthState.Error(error.message ?: "Google Sign In Failed")
            }
        }
    }

    fun signUp(fullName: String, email: String, password: String, isCustomer: Boolean) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.register(RegisterRequest(fullName, email, password, isCustomer))
            result.onSuccess { profile ->
                _authState.value = AuthState.SignUpSuccess(profile)
            }.onFailure { error ->
                _authState.value = AuthState.Error(error.message ?: "Sign Up Failed")
            }
        }
    }

    fun resendEmailOtp(email: String) {
        viewModelScope.launch {
            val result = repository.generateAndSendEmailOtp(email)
            result.onSuccess { code ->
                _authState.value = AuthState.EmailOtpSent(email, code)
            }.onFailure { error ->
                _authState.value = AuthState.Error(error.message ?: "Failed to resend Email OTP")
            }
        }
    }

    fun verifyEmailOtp(email: String, enteredCode: String) {
        if (enteredCode.length != 6) {
            _authState.value = AuthState.OtpError("Please enter all 6 digits of the OTP code.")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.verifyEmailOtp(email, enteredCode)
            result.onSuccess {
                _authState.value = AuthState.EmailOtpVerified(email)
            }.onFailure { error ->
                val msg = error.message ?: ""
                when {
                    msg.contains("TOO_MANY_ATTEMPTS", ignoreCase = true) -> {
                        _authState.value = AuthState.TooManyRequests("Too many failed attempts. Please request a new OTP code.")
                    }
                    msg.contains("EXPIRED", ignoreCase = true) -> {
                        _authState.value = AuthState.OtpError("OTP code expired. Please tap Resend to get a new code.")
                    }
                    msg.contains("INCORRECT_CODE", ignoreCase = true) -> {
                        _authState.value = AuthState.OtpError("Incorrect code, try again")
                    }
                    else -> {
                        _authState.value = AuthState.OtpError(msg.ifBlank { "Incorrect code, try again" })
                    }
                }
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

    fun sendForgotPasswordReset(email: String) {
        viewModelScope.launch {
            _changePasswordState.value = AuthState.Loading
            val result = repository.sendPasswordResetEmail(email)
            result.onSuccess {
                _changePasswordState.value = AuthState.PasswordResetSent(email)
            }.onFailure { error ->
                _changePasswordState.value = AuthState.Error(error.message ?: "Failed to send password reset email")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
        _changePasswordState.value = AuthState.Idle
    }
}
