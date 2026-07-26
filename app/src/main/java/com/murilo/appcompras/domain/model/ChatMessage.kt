package com.murilo.appcompras.domain.model

data class ChatMessage(
    val id: String,
    val listId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSystemAlert: Boolean = false
)
