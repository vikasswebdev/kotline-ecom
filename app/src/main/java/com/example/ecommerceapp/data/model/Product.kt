package com.example.ecommerceapp.data.model

data class Product(
    val id: String = "",
    val name: String = "",
    val price: String = "0.0",
    val description: String = "",
    val imageUrl: String = "",
    var quantity: Int = 1 // Default quantity is 1
)