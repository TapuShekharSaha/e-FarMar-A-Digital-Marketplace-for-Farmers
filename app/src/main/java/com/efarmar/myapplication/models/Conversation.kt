package com.efarmar.myapplication.models

data class Conversation(
    val otherUserId: String = "",
    val otherUserName: String = "",
    val lastMessage: String = "",
    val timestamp: Long = 0,
    var unreadCount: Int = 0
)
