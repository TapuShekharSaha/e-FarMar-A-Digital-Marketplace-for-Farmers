package com.efarmar.myapplication.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.efarmar.myapplication.R
import com.efarmar.myapplication.models.Conversation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ConversationAdapter(
    private val conversations: List<Conversation>,
    private val onItemClick: (Conversation) -> Unit
) : RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder>() {

    class ConversationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.conversationName)
        private val lastMessageTextView: TextView = itemView.findViewById(R.id.lastMessage)
        private val timestampTextView: TextView = itemView.findViewById(R.id.timestamp)
        private val unreadCountTextView: TextView = itemView.findViewById(R.id.unreadCount)

        fun bind(conversation: Conversation, onItemClick: (Conversation) -> Unit) {
            nameTextView.text = conversation.otherUserName
            lastMessageTextView.text = conversation.lastMessage
            timestampTextView.text = formatTimestamp(conversation.timestamp)

            if (conversation.unreadCount > 0) {
                unreadCountTextView.visibility = View.VISIBLE
                unreadCountTextView.text = conversation.unreadCount.toString()
            } else {
                unreadCountTextView.visibility = View.GONE
            }

            itemView.setOnClickListener { onItemClick(conversation) }
        }

        private fun formatTimestamp(timestamp: Long): String {
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_conversation, parent, false)
        return ConversationViewHolder(view)
    }

    override fun onBindViewHolder(holder: ConversationViewHolder, position: Int) {
        holder.bind(conversations[position], onItemClick)
    }

    override fun getItemCount(): Int = conversations.size
}
