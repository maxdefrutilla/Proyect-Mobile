package com.example.proyecto_corpaliv.data.remote.dto

data class ResetPasswordRequest(
    val email: String,
    val code: String,
    val newPassword: String
)
