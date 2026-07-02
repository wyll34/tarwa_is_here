package com.ouailal.moneytrack.domain.model

/**
 * Represents a financial transaction (income, expense, or transfer).
 */
data class Transaction(
    val id: Long = 0,
    val type: TransactionType,
    val amount: Double,
    val currency: String = "DH",
    val fromWalletId: Long? = null,
    val toWalletId: Long? = null,
    val categoryId: Long,
    val note: String? = null,
    val dueDate: Long? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class TransactionType {
    INCOME,
    EXPENSE,
    TRANSFER
}
