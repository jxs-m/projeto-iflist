package com.murilo.appcompras.di

import com.murilo.appcompras.data.repository.AuthRepositoryImpl
import com.murilo.appcompras.data.repository.ChatRepositoryImpl
import com.murilo.appcompras.data.repository.GroupRepositoryImpl
import com.murilo.appcompras.data.repository.ShoppingListRepositoryImpl
import com.murilo.appcompras.domain.repository.AuthRepository
import com.murilo.appcompras.domain.repository.ChatRepository
import com.murilo.appcompras.domain.repository.GroupRepository
import com.murilo.appcompras.domain.repository.ShoppingListRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindGroupRepository(impl: GroupRepositoryImpl): GroupRepository

    @Binds
    @Singleton
    abstract fun bindShoppingListRepository(impl: ShoppingListRepositoryImpl): ShoppingListRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(impl: ChatRepositoryImpl): ChatRepository
}
