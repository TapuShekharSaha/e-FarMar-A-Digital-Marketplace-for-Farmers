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
import com.efarmar.myapplication.models.BuyerPost
import java.text.SimpleDateFormat
import java.util.*

class PostAdapter(
    private val posts: List<BuyerPost>,
    private val onItemClick: (BuyerPost) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.postCard)
        val buyerImage: ImageView = itemView.findViewById(R.id.postBuyerImage)
        val buyerName: TextView = itemView.findViewById(R.id.postBuyerName)
        val productType: TextView = itemView.findViewById(R.id.postProductType)
        val priceRange: TextView = itemView.findViewById(R.id.postPriceRange)
        val requiredQuantity: TextView = itemView.findViewById(R.id.postRequiredQuantity)
        val location: TextView = itemView.findViewById(R.id.postLocation)
        val timestamp: TextView = itemView.findViewById(R.id.postTimestamp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]

        Glide.with(holder.itemView.context)
            .load(post.buyerImage)
            .placeholder(R.drawable.placeholder_profile)
            .into(holder.buyerImage)

        holder.buyerName.text = post.buyerName
        holder.productType.text = post.productType
        holder.priceRange.text = post.priceRange
        holder.requiredQuantity.text = post.requiredQuantity
        holder.location.text = post.location
        holder.timestamp.text = formatTimestamp(post.timestamp)

        holder.cardView.setOnClickListener {
            onItemClick(post)
        }
    }

    override fun getItemCount(): Int = posts.size

    private fun formatTimestamp(timestamp: Date): String {
        val now = Date()
        val diff = now.time - timestamp.time
        val hours = diff / (60 * 60 * 1000)
        val days = diff / (24 * 60 * 60 * 1000)

        return when {
            hours < 24 -> "Today"
            days < 2 -> "Yesterday"
            days < 7 -> "$days days ago"
            else -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(timestamp)
        }
    }
}