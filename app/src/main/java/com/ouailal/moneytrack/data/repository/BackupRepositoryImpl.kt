package com.ouailal.moneytrack.data.repository

import androidx.room.withTransaction
import com.google.gson.Gson
import com.ouailal.moneytrack.data.local.MoneyTrackDatabase
import com.ouailal.moneytrack.domain.model.BackupData
import com.ouailal.moneytrack.domain.repository.BackupRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BackupRepositoryImpl @Inject constructor(
    private val database: MoneyTrackDatabase
) : BackupRepository {

    private val gson = Gson()

    override suspend fun exportData(): String = withContext(Dispatchers.IO) {
        val wallets = database.walletDao().getAllWallets().first()
        val transactions = database.transactionDao().getAllTransactions().first()
        val categories = database.categoryDao().getAllCategories().first()
        val subscriptions = database.recurringTransactionDao().getAllRecurringTransactions().first()

        val backupData = BackupData(
            wallets = wallets,
            transactions = transactions,
            categories = categories,
            subscriptions = subscriptions
        )

        gson.toJson(backupData)
    }

    override suspend fun importData(jsonString: String) = withContext(Dispatchers.IO) {
        val backupData = gson.fromJson(jsonString, BackupData::class.java)

        database.withTransaction {
            // Clear existing data
            database.clearAllTables()

            // Insert restored data
            backupData.wallets.forEach { database.walletDao().insert(it) }
            backupData.categories.forEach { database.categoryDao().insert(it) }
            backupData.transactions.forEach { database.transactionDao().insert(it) }
            backupData.subscriptions.forEach { database.recurringTransactionDao().insertRecurringTransaction(it) }
        }
    }
}
