package com.murilo.appcompras.data.local.dao

import androidx.room.*
import com.murilo.appcompras.data.local.entity.ShoppingListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingListDao {
    @Query("SELECT * FROM shopping_lists WHERE groupId = :groupId ORDER BY eventDateTimestamp DESC")
    fun getListsByGroup(groupId: String): Flow<List<ShoppingListEntity>>

    @Query("SELECT * FROM shopping_lists WHERE id = :id")
    fun getListById(id: String): Flow<ShoppingListEntity?>

    @Query("SELECT * FROM shopping_lists ORDER BY eventDateTimestamp DESC")
    fun getAllLists(): Flow<List<ShoppingListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: ShoppingListEntity)

    @Query("DELETE FROM shopping_lists WHERE id = :id")
    suspend fun deleteList(id: String)
}
