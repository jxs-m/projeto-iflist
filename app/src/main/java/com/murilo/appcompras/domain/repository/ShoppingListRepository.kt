package com.murilo.appcompras.domain.repository

import com.murilo.appcompras.domain.model.ListItem
import com.murilo.appcompras.domain.model.ListMode
import com.murilo.appcompras.domain.model.ShoppingList
import kotlinx.coroutines.flow.Flow

interface ShoppingListRepository {
    fun getAllLists(): Flow<List<ShoppingList>>
    fun getListsByGroup(groupId: String): Flow<List<ShoppingList>>
    fun getListById(listId: String): Flow<ShoppingList?>
    fun getListItems(listId: String): Flow<List<ListItem>>
    suspend fun createList(groupId: String, title: String, mode: ListMode, eventDateTimestamp: Long?): Result<ShoppingList>
    suspend fun addItem(listId: String, name: String, quantity: Double, notes: String?): Result<ListItem>
    suspend fun updateItem(item: ListItem): Result<Unit>
    suspend fun deleteItem(itemId: String): Result<Unit>
    suspend fun attachReceiptPhoto(listId: String, photoUrl: String): Result<Unit>
    suspend fun closeList(listId: String): Result<Unit>
}
