package com.ouailal.moneytrack.domain.repository

import com.ouailal.moneytrack.domain.model.CategoryExpense
import com.ouailal.moneytrack.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    fun getTransactionById(id: Long): Flow<Transaction?>
    suspend fun getTransactionByIdSync(id: Long): Transaction?
    fun getTransactionsByDateRange(startTime: Long, endTime: Long): Flow<List<Transaction>>
    fun getExpensesByCategory(startTime: Long, endTime: Long): Flow<List<CategoryExpense>>
    fun getTotalIncome(startTime: Long, endTime: Long): Flow<Double>
    fun getTotalExpense(startTime: Long, endTime: Long): Flow<Double>
    fun searchTransactions(query: String): Flow<List<Transaction>>
    suspend fun insertTransaction(transaction: Transaction): Long
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(transaction: Transaction)
    suspend fun createTransfer(fromWalletId: Long, toWalletId: Long, amount: Double, categoryId: Long, note: String?)
}
