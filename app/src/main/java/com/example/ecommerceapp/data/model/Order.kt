package com.example.ecommerceapp.data.model

data class Order(
    val userId: String = "",
    val items: List<Product> = emptyList(),
    val totalAmount: Double = 0.0,
    val timestamp: Long = 0L
)
