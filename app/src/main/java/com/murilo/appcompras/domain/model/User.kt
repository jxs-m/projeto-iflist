package com.murilo.appcompras.domain.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val pixKey: String? = null,
    val avatarUrl: String? = null
)
