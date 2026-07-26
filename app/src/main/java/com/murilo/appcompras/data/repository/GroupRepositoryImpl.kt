package com.murilo.appcompras.data.repository

import com.murilo.appcompras.data.local.dao.GroupDao
import com.murilo.appcompras.data.local.dao.UserDao
import com.murilo.appcompras.data.local.entity.GroupEntity
import com.murilo.appcompras.data.local.entity.UserEntity
import com.murilo.appcompras.domain.model.Group
import com.murilo.appcompras.domain.model.User
import com.murilo.appcompras.domain.repository.GroupRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupRepositoryImpl @Inject constructor(
    private val groupDao: GroupDao,
    private val userDao: UserDao
) : GroupRepository {

    init {
        // Popula dados iniciais de demonstração
        val demoGroup = Group(
            id = "group_1",
            name = "Churrasco da Galera",
            description = "Organização do churrasco de fim de semana",
            adminId = "user_1",
            inviteCode = "CHURRAS123",
            memberIds = listOf("user_1", "user_2", "user_3")
        )
        val users = listOf(
            User("user_1", "Murilo", "murilo@iflist.app", "123.456.789-00"),
            User("user_2", "Ana", "ana@iflist.app", "ana.pix@iflist.app"),
            User("user_3", "Carlos", "carlos@iflist.app", "carlos.pix@iflist.app")
        )
        kotlinx.coroutines.runBlocking {
            groupDao.insertGroup(GroupEntity.fromDomain(demoGroup))
            userDao.insertUsers(users.map { UserEntity.fromDomain(it) })
        }
    }

    override fun getGroups(): Flow<List<Group>> {
        return groupDao.getAllGroups().map { list -> list.map { it.toDomain() } }
    }

    override fun getGroupById(groupId: String): Flow<Group?> {
        return groupDao.getGroupById(groupId).map { it?.toDomain() }
    }

    override fun getGroupMembers(groupId: String): Flow<List<User>> {
        return userDao.getUsersByIds(listOf("user_1", "user_2", "user_3"))
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun createGroup(name: String, description: String): Result<Group> {
        val newGroup = Group(
            id = "group_${System.currentTimeMillis()}",
            name = name,
            description = description,
            adminId = "user_1",
            inviteCode = "GRP${(1000..9999).random()}",
            memberIds = listOf("user_1")
        )
        groupDao.insertGroup(GroupEntity.fromDomain(newGroup))
        return Result.success(newGroup)
    }

    override suspend fun joinGroup(inviteCode: String): Result<Group> {
        val mockJoined = Group(
            id = "group_joined",
            name = "Grupo Convidado",
            description = "Entrou via convite",
            adminId = "user_2",
            inviteCode = inviteCode,
            memberIds = listOf("user_1", "user_2")
        )
        groupDao.insertGroup(GroupEntity.fromDomain(mockJoined))
        return Result.success(mockJoined)
    }

    override suspend fun removeMember(groupId: String, userId: String): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun deleteGroup(groupId: String): Result<Unit> {
        groupDao.deleteGroup(groupId)
        return Result.success(Unit)
    }
}
