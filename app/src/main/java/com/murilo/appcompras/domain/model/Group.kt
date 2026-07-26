package com.murilo.appcompras.domain.model

data class Group(
    val id: String,
    val name: String,
    val description: String = "",
    val adminId: String,
    val inviteCode: String,
    val memberIds: List<String> = emptyList()
)
