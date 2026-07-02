package com.ouailal.moneytrack.data.repository

import androidx.room.withTransaction
import com.ouailal.moneytrack.data.local.MoneyTrackDatabase
import com.ouailal.moneytrack.data.local.dao.TransactionDao
import com.ouailal.moneytrack.data.local.dao.WalletDao
import com.ouailal.moneytrack.data.local.entity.TransactionEntity
import com.ouailal.moneytrack.data.local.mapper.toDomain
import com.ouailal.moneytrack.data.local.mapper.toEntity
import com.ouailal.moneytrack.domain.model.CategoryExpense
import com.ouailal.moneytrack.domain.model.Transaction
import com.ouailal.moneytrack.domain.model.TransactionType
import com.ouailal.moneytrack.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val database: MoneyTrackDatabase,
    private val transactionDao: TransactionDao,
    private val walletDao: WalletDao
) : TransactionRepository {

    override fun getAllTransactions(): Flow<List<Transaction>> =
        transactionDao.getAllTransactions().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getTransactionById(id: Long): Flow<Transaction?> =
        transactionDao.getTransactionById(id).map { it?.toDomain() }

    override suspend fun getTransactionByIdSync(id: Long): Transaction? =
        transactionDao.getTransactionByIdSync(id)?.toDomain()

    override fun getTransactionsByDateRange(startTime: Long, endTime: Long): Flow<List<Transaction>> =
        transactionDao.getTransactionsByDateRange(startTime, endTime).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getExpensesByCategory(startTime: Long, endTime: Long): Flow<List<CategoryExpense>> =
        transactionDao.getExpensesByCategory(startTime, endTime).map { dtos ->
            val total = dtos.sumOf { it.totalAmount }
            dtos.map { dto ->
                CategoryExpense(
                    categoryId = dto.categoryId,
                    categoryName = dto.categoryName,
                    iconName = dto.iconName,
                    totalAmount = dto.totalAmount,
                    percentage = if (total > 0) (dto.totalAmount / total * 100).toFloat() else 0f
                )
            }
        }

    override fun getTotalIncome(startTime: Long, endTime: Long): Flow<Double> =
        transactionDao.getTotalIncome(startTime, endTime)

    override fun getTotalExpense(startTime: Long, endTime: Long): Flow<Double> =
        transactionDao.getTotalExpense(startTime, endTime)

    override fun searchTransactions(query: String): Flow<List<Transaction>> =
        transactionDao.searchTransactions(query).map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun insertTransaction(transaction: Transaction): Long {
        return database.withTransaction {
            val id = transactionDao.insert(transaction.toEntity())
            when (transaction.type) {
                TransactionType.INCOME -> {
                    transaction.toWalletId?.let { walletId ->
                        walletDao.updateBalance(walletId, transaction.amount)
                    }
                }
                TransactionType.EXPENSE -> {
                    transaction.fromWalletId?.let { walletId ->
                        walletDao.updateBalance(walletId, -transaction.amount)
                    }
                }
                TransactionType.TRANSFER -> {
                    // Handled by createTransfer()
                }
            }
            id
        }
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        database.withTransaction {
            val oldTransaction = transactionDao.getTransactionByIdSync(transaction.id)
            oldTransaction?.let { old ->
                // Reverse old transaction effect
                when (old.type) {
                    TransactionType.INCOME -> {
                        old.toWalletId?.let { walletDao.updateBalance(it, -old.amount) }
                    }
                    TransactionType.EXPENSE -> {
                        old.fromWalletId?.let { walletDao.updateBalance(it, old.amount) }
                    }
                    TransactionType.TRANSFER -> {
                        old.fromWalletId?.let { walletDao.updateBalance(it, old.amount) }
                        old.toWalletId?.let { walletDao.updateBalance(it, -old.amount) }
                    }
                }
            }
            // Apply new transaction effect
            transactionDao.update(transaction.toEntity())
            when (transaction.type) {
                TransactionType.INCOME -> {
                    transaction.toWalletId?.let { walletDao.updateBalance(it, transaction.amount) }
                }
                TransactionType.EXPENSE -> {
                    transaction.fromWalletId?.let { walletDao.updateBalance(it, -transaction.amount) }
                }
                TransactionType.TRANSFER -> {
                    transaction.fromWalletId?.let { walletDao.updateBalance(it, -transaction.amount) }
                    transaction.toWalletId?.let { walletDao.updateBalance(it, transaction.amount) }
                }
            }
        }
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        database.withTransaction {
            // Reverse transaction effect
            when (transaction.type) {
                TransactionType.INCOME -> {
                    transaction.toWalletId?.let { walletDao.updateBalance(it, -transaction.amount) }
                }
                TransactionType.EXPENSE -> {
                    transaction.fromWalletId?.let { walletDao.updateBalance(it, transaction.amount) }
                }
                TransactionType.TRANSFER -> {
                    transaction.fromWalletId?.let { walletDao.updateBalance(it, transaction.amount) }
                    transaction.toWalletId?.let { walletDao.updateBalance(it, -transaction.amount) }
                }
            }
            transactionDao.delete(transaction.toEntity())
        }
    }

    override suspend fun createTransfer(
        fromWalletId: Long,
        toWalletId: Long,
        amount: Double,
        categoryId: Long,
        note: String?
    ) {
        database.withTransaction {
            walletDao.updateBalance(fromWalletId, -amount)
            walletDao.updateBalance(toWalletId, amount)
            transactionDao.insert(
                TransactionEntity(
                    type = TransactionType.TRANSFER,
                    amount = amount,
                    fromWalletId = fromWalletId,
                    toWalletId = toWalletId,
                    categoryId = categoryId,
                    note = note,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
