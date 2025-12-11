package com.efarmar.myapplication.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.efarmar.myapplication.ChatActivity
import com.efarmar.myapplication.MainActivity
import com.efarmar.myapplication.R
import com.efarmar.myapplication.models.CartRepository
import com.efarmar.myapplication.models.Product
import com.google.firebase.auth.FirebaseAuth

class ProductAdapter(
    private val products: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        holder.bind(product)
    }

    override fun getItemCount(): Int = products.size

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView.findViewById(R.id.productCard)
        private val imageView: ImageView = itemView.findViewById(R.id.productImage)
        private val nameTextView: TextView = itemView.findViewById(R.id.productName)
        private val priceTextView: TextView = itemView.findViewById(R.id.productPrice)
        private val quantityTextView: TextView = itemView.findViewById(R.id.productQuantity)
        private val locationTextView: TextView = itemView.findViewById(R.id.productLocation)
        private val ratingTextView: TextView = itemView.findViewById(R.id.productRating)
        private val brandTextView: TextView = itemView.findViewById(R.id.productBrand)
        private val callButton: ImageView = itemView.findViewById(R.id.callButton)
        private val whatsappButton: ImageView = itemView.findViewById(R.id.whatsappButton)
        private val addToCartButton: ImageView = itemView.findViewById(R.id.addToCartButton)
        private val messageButton: ImageView = itemView.findViewById(R.id.messageButton)

        fun bind(product: Product) {
            // Handle image loading gracefully
            if (product.imageUrl.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(product.imageUrl)
                    .placeholder(R.drawable.placeholder_image)
                    .into(imageView)
            } else {
                imageView.setImageResource(R.drawable.placeholder_image)
            }

            nameTextView.text = product.name
            priceTextView.text = "₹${product.price}"
            quantityTextView.text = product.quantity
            locationTextView.text = product.location
            ratingTextView.text = product.rating.toString()
            brandTextView.text = product.brandName

            cardView.setOnClickListener {
                onItemClick(product)
            }

            callButton.setOnClickListener {
                val activity = itemView.context as? MainActivity
                activity?.makePhoneCall(product.mobileNumber)
            }

            whatsappButton.setOnClickListener {
                val activity = itemView.context as? MainActivity
                activity?.openWhatsApp(product.whatsappNumber)
            }

            addToCartButton.setOnClickListener {
                addToCart(product, itemView.context)
            }

            messageButton.setOnClickListener { 
                val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
                if (currentUserId == null) {
                    Toast.makeText(itemView.context, "You must be logged in to send a message.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (product.sellerId == currentUserId) {
                    Toast.makeText(itemView.context, "You cannot start a chat with yourself.", Toast.LENGTH_SHORT).show()
                } else {
                    val context = itemView.context
                    val intent = Intent(context, ChatActivity::class.java)
                    intent.putExtra("receiverId", product.sellerId)
                    intent.putExtra("receiverName", product.sellerName)
                    context.startActivity(intent)
                }
            }
        }
    }

    private fun addToCart(product: Product, context: Context) {
        CartRepository.addItem(product)
        Toast.makeText(
            context,
            "${product.name} added to cart",
            Toast.LENGTH_SHORT
        ).show()
    }
}
