package com.efarmar.myapplication

import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.efarmar.myapplication.R
import com.efarmar.myapplication.adapters.MessageAdapter
import com.efarmar.myapplication.models.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class ChatActivity : AppCompatActivity() {

    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var messageEditText: EditText
    private lateinit var sendButton: ImageButton
    private lateinit var messageAdapter: MessageAdapter
    private val messages = mutableListOf<Message>()

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private var messageListener: ListenerRegistration? = null

    private var receiverId: String? = null
    private var chatId: String? = null
    private val TAG = "ChatActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        receiverId = intent.getStringExtra("receiverId")
        val receiverName = intent.getStringExtra("receiverName")

        supportActionBar?.title = receiverName ?: "Chat"

        chatRecyclerView = findViewById(R.id.chatRecyclerView)
        messageEditText = findViewById(R.id.messageEditText)
        sendButton = findViewById(R.id.sendButton)

        messageAdapter = MessageAdapter(messages)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        chatRecyclerView.layoutManager = layoutManager
        chatRecyclerView.adapter = messageAdapter

        sendButton.setOnClickListener {
            val messageText = messageEditText.text.toString().trim()
            if (messageText.isNotEmpty()) {
                sendMessage(messageText)
            }
        }

        createOrGetChatId()
    }

    private fun createOrGetChatId() {
        val currentUserId = auth.currentUser?.uid
        if (currentUserId == null || receiverId == null) return

        val chatMembers = listOf(currentUserId, receiverId!!).sorted()
        chatId = chatMembers.joinToString("_")

        listenForMessages()
        markMessagesAsSeen()
    }

    private fun sendMessage(text: String) {
        val senderId = auth.currentUser?.uid
        if (senderId == null || chatId == null || receiverId == null) return

        val chatRef = firestore.collection("chats").document(chatId!!)

        val message = hashMapOf(
            "text" to text,
            "senderId" to senderId,
            "timestamp" to FieldValue.serverTimestamp(),
            "isSeen" to false
        )

        chatRef.collection("messages").add(message)
            .addOnSuccessListener {
                Log.d(TAG, "Message sent successfully.")
                messageEditText.text.clear()
                // Update the parent chat document with the last message and timestamp
                chatRef.update("lastMessage", text, "lastUpdated", FieldValue.serverTimestamp())
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Message sending failed", e)
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun listenForMessages() {
        if (chatId == null) return

        messageListener = firestore.collection("chats").document(chatId!!).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e(TAG, "Listen failed", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    for (dc in snapshots.documentChanges) {
                        val message = dc.document.toObject(Message::class.java)

                        when (dc.type) {
                            DocumentChange.Type.ADDED -> {
                                if (!messages.any { it.timestamp == message.timestamp }) {
                                    messages.add(message)
                                }
                            }
                            DocumentChange.Type.MODIFIED -> {
                                val index = messages.indexOfFirst { it.timestamp == message.timestamp }
                                if (index != -1) {
                                    messages[index] = message
                                }
                            }
                            else -> {}
                        }
                    }
                    messages.sortBy { it.timestamp }
                    messageAdapter.notifyDataSetChanged()
                    chatRecyclerView.scrollToPosition(messages.size - 1)
                }
            }
    }

    private fun markMessagesAsSeen() {
        if (chatId == null || receiverId == null) return

        firestore.collection("chats").document(chatId!!).collection("messages")
            .whereEqualTo("senderId", receiverId)
            .whereEqualTo("isSeen", false)
            .get()
            .addOnSuccessListener { documents ->
                val batch = firestore.batch()
                for (document in documents) {
                    batch.update(document.reference, "isSeen", true)
                }
                batch.commit()
            }
    }


    override fun onDestroy() {
        super.onDestroy()
        messageListener?.remove()
    }
}
