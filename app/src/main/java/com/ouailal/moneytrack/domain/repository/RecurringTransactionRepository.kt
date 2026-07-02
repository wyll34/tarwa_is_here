package com.ouailal.moneytrack.domain.repository

import com.ouailal.moneytrack.data.local.entity.RecurringTransactionEntity
import kotlinx.coroutines.flow.Flow

interface RecurringTransactionRepository {
    fun getAllRecurringTransactions(): Flow<List<RecurringTransactionEntity>>
    suspend fun getActiveRecurringTransactions(): List<RecurringTransactionEntity>
    suspend fun insertRecurringTransaction(transaction: RecurringTransactionEntity): Long
    suspend fun updateRecurringTransaction(transaction: RecurringTransactionEntity)
    suspend fun deleteRecurringTransaction(transaction: RecurringTransactionEntity)
}
