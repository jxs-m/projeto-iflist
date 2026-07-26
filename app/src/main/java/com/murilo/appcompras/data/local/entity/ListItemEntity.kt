package com.murilo.appcompras.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.murilo.appcompras.domain.model.ListItem

@Entity(tableName = "list_items")
data class ListItemEntity(
    @PrimaryKey val id: String,
    val listId: String,
    val name: String,
    val quantity: Double,
    val unitPrice: Double?,
    val isPurchased: Boolean,
    val assignedUserId: String?,
    val assignedUserName: String?,
    val notes: String?,
    val lastModifiedTimestamp: Long
) {
    fun toDomain() = ListItem(
        id = id,
        listId = listId,
        name = name,
        quantity = quantity,
        unitPrice = unitPrice,
        isPurchased = isPurchased,
        assignedUserId = assignedUserId,
        assignedUserName = assignedUserName,
        notes = notes,
        lastModifiedTimestamp = lastModifiedTimestamp
    )

    companion object {
        fun fromDomain(item: ListItem) = ListItemEntity(
            id = item.id,
            listId = item.listId,
            name = item.name,
            quantity = item.quantity,
            unitPrice = item.unitPrice,
            isPurchased = item.isPurchased,
            assignedUserId = item.assignedUserId,
            assignedUserName = item.assignedUserName,
            notes = item.notes,
            lastModifiedTimestamp = item.lastModifiedTimestamp
        )
    }
}
