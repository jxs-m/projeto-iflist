package com.murilo.appcompras.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.murilo.appcompras.domain.model.ChatMessage

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val listId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long,
    val isSystemAlert: Boolean
) {
    fun toDomain() = ChatMessage(
        id = id,
        listId = listId,
        senderId = senderId,
        senderName = senderName,
        text = text,
        timestamp = timestamp,
        isSystemAlert = isSystemAlert
    )

    companion object {
        fun fromDomain(msg: ChatMessage) = ChatMessageEntity(
            id = msg.id,
            listId = msg.listId,
            senderId = msg.senderId,
            senderName = msg.senderName,
            text = msg.text,
            timestamp = msg.timestamp,
            isSystemAlert = msg.isSystemAlert
        )
    }
}
