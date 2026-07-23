package com.example.localbusinesspromotionapp.data.models

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val userId: String
)

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)

data class RegisterRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val isCustomer: Boolean
)
