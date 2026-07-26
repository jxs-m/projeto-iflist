package com.murilo.appcompras.di

import com.murilo.appcompras.domain.usecase.AssignItemUseCase
import com.murilo.appcompras.domain.usecase.CalculateDebtSplitUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideCalculateDebtSplitUseCase(): CalculateDebtSplitUseCase {
        return CalculateDebtSplitUseCase()
    }

    @Provides
    @Singleton
    fun provideAssignItemUseCase(): AssignItemUseCase {
        return AssignItemUseCase()
    }
}
