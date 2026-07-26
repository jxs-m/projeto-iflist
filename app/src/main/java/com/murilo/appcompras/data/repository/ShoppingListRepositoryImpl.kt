package com.murilo.appcompras.data.repository

import com.murilo.appcompras.data.local.dao.ListItemDao
import com.murilo.appcompras.data.local.dao.ShoppingListDao
import com.murilo.appcompras.data.local.entity.ListItemEntity
import com.murilo.appcompras.data.local.entity.ShoppingListEntity
import com.murilo.appcompras.domain.model.ListItem
import com.murilo.appcompras.domain.model.ListMode
import com.murilo.appcompras.domain.model.ShoppingList
import com.murilo.appcompras.domain.repository.ShoppingListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShoppingListRepositoryImpl @Inject constructor(
    private val shoppingListDao: ShoppingListDao,
    private val listItemDao: ListItemDao
) : ShoppingListRepository {

    init {
        // Popula listas e itens iniciais de demonstração (Dual Mode)
        val centralizadaList = ShoppingList(
            id = "list_1",
            groupId = "group_1",
            title = "Compras do Mês (Centralizada)",
            mode = ListMode.COMPRA_CENTRALIZADA,
            createdByUserId = "user_1",
            eventDateTimestamp = System.currentTimeMillis() + (86400000 * 2)
        )
        val partilhadaList = ShoppingList(
            id = "list_2",
            groupId = "group_1",
            title = "Churrasco de Domingo (Partilhada)",
            mode = ListMode.MESA_PARTILHADA,
            createdByUserId = "user_1",
            eventDateTimestamp = System.currentTimeMillis() + (86400000 * 1)
        )

        val itemsList1 = listOf(
            ListItem("item_1", "list_1", "Arroz 5kg", 2.0, 25.90, true, "user_1", "Murilo"),
            ListItem("item_2", "list_1", "Feijão 1kg", 4.0, 7.50, true, "user_1", "Murilo"),
            ListItem("item_3", "list_1", "Detergente", 6.0, 2.30, false, null, null)
        )

        val itemsList2 = listOf(
            ListItem("item_4", "list_2", "Picanha 2kg", 1.0, null, false, "user_1", "Murilo", "Preferencialmente selada"),
            ListItem("item_5", "list_2", "Cerveja (Fardo 12un)", 3.0, null, false, "user_2", "Ana"),
            ListItem("item_6", "list_2", "Saco de Gelo 5kg", 2.0, null, false, null, null)
        )

        kotlinx.coroutines.runBlocking {
            shoppingListDao.insertList(ShoppingListEntity.fromDomain(centralizadaList))
            shoppingListDao.insertList(ShoppingListEntity.fromDomain(partilhadaList))
            listItemDao.insertItems(itemsList1.map { ListItemEntity.fromDomain(it) })
            listItemDao.insertItems(itemsList2.map { ListItemEntity.fromDomain(it) })
        }
    }

    override fun getAllLists(): Flow<List<ShoppingList>> {
        return shoppingListDao.getAllLists().map { list -> list.map { it.toDomain() } }
    }

    override fun getListsByGroup(groupId: String): Flow<List<ShoppingList>> {
        return shoppingListDao.getListsByGroup(groupId).map { list -> list.map { it.toDomain() } }
    }

    override fun getListById(listId: String): Flow<ShoppingList?> {
        return shoppingListDao.getListById(listId).map { it?.toDomain() }
    }

    override fun getListItems(listId: String): Flow<List<ListItem>> {
        return listItemDao.getItemsByList(listId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun createList(
        groupId: String,
        title: String,
        mode: ListMode,
        eventDateTimestamp: Long?
    ): Result<ShoppingList> {
        val newList = ShoppingList(
            id = "list_${System.currentTimeMillis()}",
            groupId = groupId,
            title = title,
            mode = mode,
            createdByUserId = "user_1",
            eventDateTimestamp = eventDateTimestamp
        )
        shoppingListDao.insertList(ShoppingListEntity.fromDomain(newList))
        return Result.success(newList)
    }

    override suspend fun addItem(
        listId: String,
        name: String,
        quantity: Double,
        notes: String?
    ): Result<ListItem> {
        val newItem = ListItem(
            id = "item_${System.currentTimeMillis()}",
            listId = listId,
            name = name,
            quantity = quantity,
            notes = notes
        )
        listItemDao.insertItem(ListItemEntity.fromDomain(newItem))
        return Result.success(newItem)
    }

    override suspend fun updateItem(item: ListItem): Result<Unit> {
        listItemDao.insertItem(ListItemEntity.fromDomain(item))
        return Result.success(Unit)
    }

    override suspend fun deleteItem(itemId: String): Result<Unit> {
        listItemDao.deleteItem(itemId)
        return Result.success(Unit)
    }

    override suspend fun attachReceiptPhoto(listId: String, photoUrl: String): Result<Unit> {
        // Atualiza a foto da nota fiscal na lista
        val currentList = shoppingListDao.getListById(listId)
        // ...
        return Result.success(Unit)
    }

    override suspend fun closeList(listId: String): Result<Unit> {
        return Result.success(Unit)
    }
}
