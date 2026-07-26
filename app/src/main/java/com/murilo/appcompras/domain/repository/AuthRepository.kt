package com.murilo.appcompras.domain.repository

import com.murilo.appcompras.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getCurrentUser(): Flow<User?>
    suspend fun login(email: String, pass: String): Result<User>
    suspend fun register(name: String, email: String, pass: String): Result<User>
    suspend fun logout()
    suspend fun requestPasswordReset(email: String): Result<Unit>
    suspend fun deleteAccount(): Result<Unit>
}
