package com.murilo.appcompras.domain.model

data class ShoppingList(
    val id: String,
    val groupId: String,
    val title: String,
    val mode: ListMode,
    val createdByUserId: String,
    val eventDateTimestamp: Long? = null,
    val isClosed: Boolean = false,
    val receiptPhotoUrl: String? = null
)
