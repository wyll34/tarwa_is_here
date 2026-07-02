package com.ouailal.moneytrack.domain.manager

import com.ouailal.moneytrack.domain.model.Transaction
import com.ouailal.moneytrack.domain.repository.RecurringTransactionRepository
import com.ouailal.moneytrack.domain.repository.TransactionRepository
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecurringTransactionManager @Inject constructor(
    private val recurringTransactionRepository: RecurringTransactionRepository,
    private val transactionRepository: TransactionRepository
) {

    suspend fun processDueTransactions() {
        val now = System.currentTimeMillis()
        val activeRecurring = recurringTransactionRepository.getActiveRecurringTransactions()

        for (recurring in activeRecurring) {
            var currentExecutionTime = recurring.nextExecutionTime
            var transactionCreated = false

            while (currentExecutionTime <= now) {
                // Time has passed, execute transaction!
                val transaction = Transaction(
                    type = recurring.type,
                    amount = recurring.amount,
                    currency = recurring.currency,
                    fromWalletId = recurring.fromWalletId,
                    toWalletId = recurring.toWalletId,
                    categoryId = recurring.categoryId,
                    note = recurring.note,
                    timestamp = currentExecutionTime
                )
                
                transactionRepository.insertTransaction(transaction)
                transactionCreated = true

                // Calculate next execution time
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = currentExecutionTime

                when (recurring.frequency) {
                    "DAILY" -> calendar.add(Calendar.DAY_OF_YEAR, 1)
                    "WEEKLY" -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
                    "MONTHLY" -> calendar.add(Calendar.MONTH, 1)
                    "YEARLY" -> calendar.add(Calendar.YEAR, 1)
                }
                
                currentExecutionTime = calendar.timeInMillis
            }

            if (transactionCreated) {
                // Update the entity with the new nextExecutionTime
                val updated = recurring.copy(nextExecutionTime = currentExecutionTime)
                recurringTransactionRepository.updateRecurringTransaction(updated)
            }
        }
    }
}
