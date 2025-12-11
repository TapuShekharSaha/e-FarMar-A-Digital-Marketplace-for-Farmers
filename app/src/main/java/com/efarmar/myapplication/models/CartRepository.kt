package com.efarmar.myapplication.models

// A Singleton object to hold cart data throughout the app's lifecycle
object CartRepository {

    private val _cartItems = mutableListOf<CartItem>()
    val cartItems: List<CartItem> get() = _cartItems

    fun addItem(product: Product, quantity: Int = 1) {
        val existingItem = _cartItems.find { it.product.id == product.id }
        if (existingItem != null) {
            existingItem.quantity += quantity
        } else {
            _cartItems.add(CartItem(product, quantity))
        }
    }

    fun removeItem(cartItem: CartItem) {
        _cartItems.remove(cartItem)
    }

    fun updateQuantity(cartItem: CartItem, newQuantity: Int) {
        val item = _cartItems.find { it.product.id == cartItem.product.id }
        item?.let {
            if (newQuantity > 0) {
                it.quantity = newQuantity
            } else {
                removeItem(it)
            }
        }
    }

    fun clearCart() {
        _cartItems.clear()
    }

    fun getTotalPrice(): Double {
        return _cartItems.sumOf { it.product.price * it.quantity }
    }
}
