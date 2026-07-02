package com.ouailal.moneytrack.di

import com.ouailal.moneytrack.data.repository.CategoryRepositoryImpl

import com.ouailal.moneytrack.data.repository.TransactionRepositoryImpl
import com.ouailal.moneytrack.data.repository.WalletRepositoryImpl
import com.ouailal.moneytrack.domain.repository.CategoryRepository

import com.ouailal.moneytrack.domain.repository.TransactionRepository
import com.ouailal.moneytrack.domain.repository.WalletRepository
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
    abstract fun bindWalletRepository(
        impl: WalletRepositoryImpl
    ): WalletRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        impl: CategoryRepositoryImpl
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: com.ouailal.moneytrack.data.preferences.UserPreferencesRepositoryImpl
    ): com.ouailal.moneytrack.domain.repository.UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindRecurringTransactionRepository(
        impl: com.ouailal.moneytrack.data.repository.RecurringTransactionRepositoryImpl
    ): com.ouailal.moneytrack.domain.repository.RecurringTransactionRepository

    @Binds
    @Singleton
    abstract fun bindBackupRepository(
        impl: com.ouailal.moneytrack.data.repository.BackupRepositoryImpl
    ): com.ouailal.moneytrack.domain.repository.BackupRepository

}
