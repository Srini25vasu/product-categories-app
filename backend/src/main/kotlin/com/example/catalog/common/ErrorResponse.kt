package com.example.catalog.common

data class ErrorResponse(
    val status: Int,
    val error: String,
    val message: String,
    val errors: Map<String, String>? = null,
)
