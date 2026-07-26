package com.murilo.appcompras.data.repository

import com.murilo.appcompras.data.local.dao.ChatMessageDao
import com.murilo.appcompras.data.local.entity.ChatMessageEntity
import com.murilo.appcompras.domain.model.ChatMessage
import com.murilo.appcompras.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val chatMessageDao: ChatMessageDao
) : ChatRepository {

    init {
        val initialMessages = listOf(
            ChatMessage("msg_1", "list_1", "user_2", "Ana", "Pessoal, não esqueçam de pegar o feijão tipo 1!"),
            ChatMessage("msg_2", "list_1", "user_1", "Murilo", "Pode deixar, já adicionei no carrinho e atualizei o preço.")
        )
        kotlinx.coroutines.runBlocking {
            initialMessages.forEach { chatMessageDao.insertMessage(ChatMessageEntity.fromDomain(it)) }
        }
    }

    override fun getMessagesForList(listId: String): Flow<List<ChatMessage>> {
        return chatMessageDao.getMessagesByList(listId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun sendMessage(
        listId: String,
        text: String,
        isSystemAlert: Boolean
    ): Result<ChatMessage> {
        val msg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            listId = listId,
            senderId = "user_1",
            senderName = "Murilo",
            text = text,
            timestamp = System.currentTimeMillis(),
            isSystemAlert = isSystemAlert
        )
        chatMessageDao.insertMessage(ChatMessageEntity.fromDomain(msg))
        return Result.success(msg)
    }
}
