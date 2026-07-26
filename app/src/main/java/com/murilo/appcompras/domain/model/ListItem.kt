package com.murilo.appcompras.domain.model

data class ListItem(
    val id: String,
    val listId: String,
    val name: String,
    val quantity: Double = 1.0,
    val unitPrice: Double? = null,
    val isPurchased: Boolean = false,
    val assignedUserId: String? = null,
    val assignedUserName: String? = null,
    val notes: String? = null,
    val lastModifiedTimestamp: Long = System.currentTimeMillis()
) {
    val totalPrice: Double
        get() = (unitPrice ?: 0.0) * quantity
}
