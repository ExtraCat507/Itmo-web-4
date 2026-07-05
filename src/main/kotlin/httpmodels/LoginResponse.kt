package com.example.models

sealed class LoginResponse {
        data class Ok(val access: String, val refresh: String) : LoginResponse()
        data class Error(val message: String) : LoginResponse()

}