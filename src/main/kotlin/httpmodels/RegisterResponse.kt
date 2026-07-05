package com.example.models

sealed class RegisterResponse {
    data class Ok(val access: String, val refresh: String) : RegisterResponse()
    data class Error(val message: String) : RegisterResponse()

}