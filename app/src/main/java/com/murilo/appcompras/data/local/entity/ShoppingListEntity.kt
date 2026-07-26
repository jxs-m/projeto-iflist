package com.murilo.appcompras.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.murilo.appcompras.domain.model.ListMode
import com.murilo.appcompras.domain.model.ShoppingList

@Entity(tableName = "shopping_lists")
data class ShoppingListEntity(
    @PrimaryKey val id: String,
    val groupId: String,
    val title: String,
    val mode: String,
    val createdByUserId: String,
    val eventDateTimestamp: Long?,
    val isClosed: Boolean,
    val receiptPhotoUrl: String?
) {
    fun toDomain() = ShoppingList(
        id = id,
        groupId = groupId,
        title = title,
        mode = ListMode.valueOf(mode),
        createdByUserId = createdByUserId,
        eventDateTimestamp = eventDateTimestamp,
        isClosed = isClosed,
        receiptPhotoUrl = receiptPhotoUrl
    )

    companion object {
        fun fromDomain(list: ShoppingList) = ShoppingListEntity(
            id = list.id,
            groupId = list.groupId,
            title = list.title,
            mode = list.mode.name,
            createdByUserId = list.createdByUserId,
            eventDateTimestamp = list.eventDateTimestamp,
            isClosed = list.isClosed,
            receiptPhotoUrl = list.receiptPhotoUrl
        )
    }
}
