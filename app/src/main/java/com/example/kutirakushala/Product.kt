package com.example.kutirakushala

data class Product(
    val productId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val unit: String = "pc",            // pc | kg | dozen | bundle
    val moq: Int = 1,                   // Minimum Order Quantity
    val imageUrl: String = "",
    val description: String = ""
)
