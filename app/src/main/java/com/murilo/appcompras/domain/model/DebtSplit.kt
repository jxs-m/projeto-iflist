package com.murilo.appcompras.domain.model

data class MemberShare(
    val userId: String,
    val userName: String,
    val amount: Double,
    val pixCopiaECola: String,
    val pixQrCodePayload: String
)

data class DebtSplit(
    val listId: String,
    val totalAmount: Double,
    val totalPurchasedItems: Int,
    val recipientUserId: String,
    val recipientName: String,
    val memberShares: List<MemberShare>
)
