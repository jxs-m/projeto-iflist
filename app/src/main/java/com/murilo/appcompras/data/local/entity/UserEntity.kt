package com.murilo.appcompras.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.murilo.appcompras.domain.model.User

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val pixKey: String? = null,
    val avatarUrl: String? = null
) {
    fun toDomain() = User(id, name, email, pixKey, avatarUrl)

    companion object {
        fun fromDomain(user: User) = UserEntity(user.id, user.name, user.email, user.pixKey, user.avatarUrl)
    }
}
