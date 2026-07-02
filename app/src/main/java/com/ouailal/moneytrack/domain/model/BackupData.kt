package com.ouailal.moneytrack.domain.model

import com.ouailal.moneytrack.data.local.entity.CategoryEntity
import com.ouailal.moneytrack.data.local.entity.RecurringTransactionEntity
import com.ouailal.moneytrack.data.local.entity.TransactionEntity
import com.ouailal.moneytrack.data.local.entity.WalletEntity

data class BackupData(
    val wallets: List<WalletEntity>,
    val transactions: List<TransactionEntity>,
    val categories: List<CategoryEntity>,
    val subscriptions: List<RecurringTransactionEntity>
)
