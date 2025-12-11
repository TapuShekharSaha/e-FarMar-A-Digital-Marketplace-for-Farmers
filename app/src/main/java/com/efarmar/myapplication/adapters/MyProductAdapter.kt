package com.efarmar.myapplication.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.efarmar.myapplication.R
import com.efarmar.myapplication.models.Product

class MyProductAdapter(
    private val products: MutableList<Product>,
    private val onDeleteClick: (Product) -> Unit
) : RecyclerView.Adapter<MyProductAdapter.MyProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_my_product, parent, false)
        return MyProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyProductViewHolder, position: Int) {
        val product = products[position]
        holder.bind(product)
    }

    override fun getItemCount(): Int = products.size

    inner class MyProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.productName)
        private val priceTextView: TextView = itemView.findViewById(R.id.productPrice)
        private val productImageView: ImageView = itemView.findViewById(R.id.productImage)
        private val deleteButton: Button = itemView.findViewById(R.id.deleteButton)

        fun bind(product: Product) {
            nameTextView.text = product.name
            priceTextView.text = "₹${product.price}"

            Glide.with(itemView.context)
                .load(product.imageUrl)
                .into(productImageView)

            deleteButton.setOnClickListener {
                onDeleteClick(product)
            }
        }
    }
}
