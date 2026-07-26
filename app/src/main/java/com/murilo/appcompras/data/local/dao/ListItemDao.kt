package com.murilo.appcompras.data.local.dao

import androidx.room.*
import com.murilo.appcompras.data.local.entity.ListItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ListItemDao {
    @Query("SELECT * FROM list_items WHERE listId = :listId ORDER BY lastModifiedTimestamp DESC")
    fun getItemsByList(listId: String): Flow<List<ListItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ListItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<ListItemEntity>)

    @Query("DELETE FROM list_items WHERE id = :id")
    suspend fun deleteItem(id: String)
}
