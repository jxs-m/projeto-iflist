package com.murilo.appcompras.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.murilo.appcompras.domain.model.Group

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val adminId: String,
    val inviteCode: String,
    val memberIdsJson: String
) {
    fun toDomain(): Group {
        val type = object : TypeToken<List<String>>() {}.type
        val members: List<String> = try {
            Gson().fromJson(memberIdsJson, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        return Group(id, name, description, adminId, inviteCode, members)
    }

    companion object {
        fun fromDomain(group: Group) = GroupEntity(
            id = group.id,
            name = group.name,
            description = group.description,
            adminId = group.adminId,
            inviteCode = group.inviteCode,
            memberIdsJson = Gson().toJson(group.memberIds)
        )
    }
}
