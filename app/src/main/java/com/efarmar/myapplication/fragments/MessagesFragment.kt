package com.efarmar.myapplication.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.efarmar.myapplication.ChatActivity
import com.efarmar.myapplication.R
import com.efarmar.myapplication.adapters.ConversationAdapter
import com.efarmar.myapplication.databinding.FragmentMessagesBinding
import com.efarmar.myapplication.models.Conversation
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MessagesFragment : Fragment() {

    private lateinit var binding: FragmentMessagesBinding
    private lateinit var conversationAdapter: ConversationAdapter
    private val conversationList = mutableListOf<Conversation>()
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMessagesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        setupRecyclerView()
        listenForConversations()
    }

    private fun setupRecyclerView() {
        conversationAdapter = ConversationAdapter(conversationList) { conversation ->
            val intent = Intent(requireContext(), ChatActivity::class.java)
            intent.putExtra("receiverId", conversation.otherUserId)
            intent.putExtra("receiverName", conversation.otherUserName)
            startActivity(intent)
        }

        binding.messagesRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = conversationAdapter
        }
    }

    private fun listenForConversations() {
        val currentUserId = auth.currentUser?.uid ?: return

        firestore.collection("chats")
            .whereArrayContains("members", currentUserId)
            .orderBy("lastUpdated", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    lifecycleScope.launch {
                        val conversations = snapshots.documents.mapNotNull { doc ->
                            val members = doc.get("members") as? List<String>
                            val otherUserId = members?.firstOrNull { it != currentUserId }
                            if (otherUserId == null) return@mapNotNull null

                            try {
                                val userDoc = firestore.collection("users").document(otherUserId).get().await()
                                val otherUserName = userDoc.getString("name") ?: "User"

                                val lastMessage = doc.getString("lastMessage") ?: "No messages yet."
                                val timestamp = doc.getTimestamp("lastUpdated")?.toDate()?.time ?: 0

                                val unreadSnapshot = doc.reference.collection("messages")
                                    .whereEqualTo("senderId", otherUserId)
                                    .whereEqualTo("isSeen", false).get().await()
                                val unreadCount = unreadSnapshot.size()

                                Conversation(otherUserId, otherUserName, lastMessage, timestamp, unreadCount)
                            } catch (e: Exception) {
                                null
                            }
                        }
                        conversationList.clear()
                        conversationList.addAll(conversations)
                        conversationAdapter.notifyDataSetChanged()
                        updateEmptyState()
                    }
                }
            }
    }

    private fun updateEmptyState() {
        if (conversationList.isEmpty()) {
            binding.emptyMessagesLayout.visibility = View.VISIBLE
            binding.messagesRecyclerView.visibility = View.GONE
        } else {
            binding.emptyMessagesLayout.visibility = View.GONE
            binding.messagesRecyclerView.visibility = View.VISIBLE
        }
    }
}
