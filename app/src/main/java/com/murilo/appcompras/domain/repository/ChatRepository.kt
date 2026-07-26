package com.murilo.appcompras.domain.repository

import com.murilo.appcompras.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun getMessagesForList(listId: String): Flow<List<ChatMessage>>
    suspend fun sendMessage(listId: String, text: String, isSystemAlert: Boolean = false): Result<ChatMessage>
}
