package com.efarmar.myapplication.utils

import com.efarmar.myapplication.models.Product

object CartManager {
    private val cartItems = mutableListOf<Product>()

    fun addProduct(product: Product) {
        // Check if the product is already in the cart
        val existingProduct = cartItems.find { it.id == product.id }
        if (existingProduct != null) {
            // Increase quantity if product already exists
            existingProduct.quantityInCart++
        } else {
            // Add new product to the cart
            product.quantityInCart = 1
            cartItems.add(product)
        }
    }

    fun removeProduct(product: Product) {
        cartItems.remove(product)
    }

    fun getCartItems(): List<Product> {
        return cartItems.toList()
    }

    fun clearCart() {
        cartItems.clear()
    }
}