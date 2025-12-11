package com.efarmar.myapplication.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.efarmar.myapplication.R
import com.efarmar.myapplication.models.Product

class BestsellerAdapter(
    private var products: MutableList<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<BestsellerAdapter.BestsellerViewHolder>() {

    class BestsellerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.bestsellerCard)
        val imageView: ImageView = itemView.findViewById(R.id.bestsellerImage)
        val nameTextView: TextView = itemView.findViewById(R.id.bestsellerName)
        val priceTextView: TextView = itemView.findViewById(R.id.bestsellerPrice)
        val ratingTextView: TextView = itemView.findViewById(R.id.bestsellerRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BestsellerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_bestseller, parent, false)
        return BestsellerViewHolder(view)
    }

    override fun onBindViewHolder(holder: BestsellerViewHolder, position: Int) {
        val product = products[position]

        // Load image using Glide
        if (product.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(product.imageUrl)
                .placeholder(R.drawable.placeholder_image)
                .into(holder.imageView)
        } else {
            holder.imageView.setImageResource(R.drawable.placeholder_image)
        }

        holder.nameTextView.text = product.name
        holder.priceTextView.text = "₹${product.price}"
        holder.ratingTextView.text = "⭐ ${product.rating}"

        holder.cardView.setOnClickListener {
            onItemClick(product)
        }
    }

    override fun getItemCount(): Int = products.size

    fun updateData(newProducts: List<Product>) {
        products.clear()
        products.addAll(newProducts)
        notifyDataSetChanged()
    }
}
