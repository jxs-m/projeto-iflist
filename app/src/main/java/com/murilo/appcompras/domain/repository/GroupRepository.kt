package com.murilo.appcompras.domain.repository

import com.murilo.appcompras.domain.model.Group
import com.murilo.appcompras.domain.model.User
import kotlinx.coroutines.flow.Flow

interface GroupRepository {
    fun getGroups(): Flow<List<Group>>
    fun getGroupById(groupId: String): Flow<Group?>
    fun getGroupMembers(groupId: String): Flow<List<User>>
    suspend fun createGroup(name: String, description: String): Result<Group>
    suspend fun joinGroup(inviteCode: String): Result<Group>
    suspend fun removeMember(groupId: String, userId: String): Result<Unit>
    suspend fun deleteGroup(groupId: String): Result<Unit>
}
