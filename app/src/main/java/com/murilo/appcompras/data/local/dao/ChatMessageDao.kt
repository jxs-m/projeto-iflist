package com.murilo.appcompras.data.local.dao

import androidx.room.*
import com.murilo.appcompras.data.local.entity.ChatMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE listId = :listId ORDER BY timestamp ASC")
    fun getMessagesByList(listId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: ChatMessageEntity)
}
