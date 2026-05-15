package com.example.kutirakushala

data class CartItem(
    val product: Product,
    var quantity: Int
)

object CartManager {
    val items = mutableListOf<CartItem>()

    fun addProduct(product: Product) {
        val existing = items.find { it.product.productId == product.productId }
        if (existing != null) {
            existing.quantity += product.moq
        } else {
            items.add(CartItem(product, product.moq))
        }
    }

    fun removeProduct(product: Product) {
        items.removeIf { it.product.productId == product.productId }
    }

    fun clearCart() {
        items.clear()
    }
}
