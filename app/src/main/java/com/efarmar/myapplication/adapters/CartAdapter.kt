package com.efarmar.myapplication.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.efarmar.myapplication.R
import com.efarmar.myapplication.models.CartItem
import com.efarmar.myapplication.models.CartRepository

// 1. Define an interface for callbacks to the fragment
interface CartItemListener {
    fun onCartItemUpdated()
    fun onItemClicked(cartItem: CartItem)
}

class CartAdapter(
    // 2. The adapter no longer needs the list in its constructor, only the listener
    private val listener: CartItemListener
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    // 3. Get the data directly from our single source of truth (the repository)
    private val cartItems: List<CartItem> = CartRepository.cartItems

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val productImage: ImageView = itemView.findViewById(R.id.cartProductImage)
        val productName: TextView = itemView.findViewById(R.id.cartProductName)
        val productPrice: TextView = itemView.findViewById(R.id.cartProductPrice)
        val productQuantity: TextView = itemView.findViewById(R.id.cartProductQuantity)
        val totalPrice: TextView = itemView.findViewById(R.id.cartItemTotal)
        val removeButton: ImageView = itemView.findViewById(R.id.removeFromCartButton)
        val increaseButton: ImageView = itemView.findViewById(R.id.increaseQuantityButton)
        val decreaseButton: ImageView = itemView.findViewById(R.id.decreaseQuantityButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val cartItem = cartItems[position]
        val product = cartItem.product

        // Load image using Glide
        if (product.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(product.imageUrl)
                .placeholder(R.drawable.placeholder_image)
                .into(holder.productImage)
        } else {
            holder.productImage.setImageResource(R.drawable.placeholder_image)
        }

        holder.productName.text = product.name
        holder.productPrice.text = "₹${product.price} per ${product.quantity}"
        holder.productQuantity.text = cartItem.quantity.toString()

        val itemTotal = product.price * cartItem.quantity
        holder.totalPrice.text = String.format("Total: ₹%.2f", itemTotal)

        // --- All interactions now notify the repository and then the listener ---

        holder.itemView.setOnClickListener {
            listener.onItemClicked(cartItem)
        }

        holder.removeButton.setOnClickListener {
            CartRepository.removeItem(cartItem)
            notifyDataSetChanged() // Use notifyDataSetChanged since positions and size change
            listener.onCartItemUpdated()
        }

        holder.increaseButton.setOnClickListener {
            CartRepository.updateQuantity(cartItem, cartItem.quantity + 1)
            notifyItemChanged(position) // Update just this item
            listener.onCartItemUpdated()
        }

        holder.decreaseButton.setOnClickListener {
            val newQuantity = cartItem.quantity - 1
            CartRepository.updateQuantity(cartItem, newQuantity)
            if (newQuantity > 0) {
                notifyItemChanged(position) // Update just this item
            } else {
                notifyDataSetChanged() // Refresh the whole list if item was removed
            }
            listener.onCartItemUpdated()
        }
    }

    override fun getItemCount(): Int = cartItems.size
}
