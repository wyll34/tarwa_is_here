package com.ouailal.moneytrack.data.repository

import com.ouailal.moneytrack.data.local.dao.RecurringTransactionDao
import com.ouailal.moneytrack.data.local.entity.RecurringTransactionEntity
import com.ouailal.moneytrack.domain.repository.RecurringTransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RecurringTransactionRepositoryImpl @Inject constructor(
    private val dao: RecurringTransactionDao
) : RecurringTransactionRepository {
    override fun getAllRecurringTransactions(): Flow<List<RecurringTransactionEntity>> {
        return dao.getAllRecurringTransactions()
    }

    override suspend fun getActiveRecurringTransactions(): List<RecurringTransactionEntity> {
        return dao.getActiveRecurringTransactions()
    }

    override suspend fun insertRecurringTransaction(transaction: RecurringTransactionEntity): Long {
        return dao.insertRecurringTransaction(transaction)
    }

    override suspend fun updateRecurringTransaction(transaction: RecurringTransactionEntity) {
        dao.updateRecurringTransaction(transaction)
    }

    override suspend fun deleteRecurringTransaction(transaction: RecurringTransactionEntity) {
        dao.deleteRecurringTransaction(transaction)
    }
}
