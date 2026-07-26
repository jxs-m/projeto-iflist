package com.murilo.appcompras.data.repository

import com.murilo.appcompras.data.local.dao.UserDao
import com.murilo.appcompras.data.local.entity.UserEntity
import com.murilo.appcompras.domain.model.User
import com.murilo.appcompras.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : AuthRepository {

    private val loggedUser = MutableStateFlow<User?>(
        User(
            id = "user_1",
            name = "Murilo",
            email = "murilo@iflist.app",
            pixKey = "123.456.789-00",
            avatarUrl = null
        )
    )

    override fun getCurrentUser(): Flow<User?> = loggedUser

    override suspend fun login(email: String, pass: String): Result<User> {
        val user = User("user_1", "Murilo", email, "123.456.789-00")
        userDao.insertUser(UserEntity.fromDomain(user))
        loggedUser.value = user
        return Result.success(user)
    }

    override suspend fun register(name: String, email: String, pass: String): Result<User> {
        val user = User("user_${System.currentTimeMillis()}", name, email, "$email-pix")
        userDao.insertUser(UserEntity.fromDomain(user))
        loggedUser.value = user
        return Result.success(user)
    }

    override suspend fun logout() {
        loggedUser.value = null
    }

    override suspend fun requestPasswordReset(email: String): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun deleteAccount(): Result<Unit> {
        loggedUser.value?.let { userDao.deleteUser(it.id) }
        loggedUser.value = null
        return Result.success(Unit)
    }
}
