package com.ouailal.moneytrack.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ouailal.moneytrack.domain.model.TransactionType

@Entity(tableName = "recurring_transactions")
data class RecurringTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: TransactionType,
    val amount: Double,
    val currency: String = "DH",
    val fromWalletId: Long? = null,
    val toWalletId: Long? = null,
    val categoryId: Long,
    val note: String? = null,
    val frequency: String, // DAILY, WEEKLY, MONTHLY, YEARLY
    val nextExecutionTime: Long,
    val isActive: Boolean = true
)
