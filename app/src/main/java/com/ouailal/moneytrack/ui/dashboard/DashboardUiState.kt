package com.ouailal.moneytrack.ui.dashboard

import com.ouailal.moneytrack.data.local.entity.RecurringTransactionEntity
import com.ouailal.moneytrack.domain.model.CategoryExpense
import com.ouailal.moneytrack.domain.model.Wallet

data class DashboardUiState(
    val isLoading: Boolean = true,
    val availableBalance: Double = 0.0,
    val pureBalance: Double = 0.0,
    val balancedWallet: Double = 0.0,
    val wallets: List<Wallet> = emptyList(),
    val monthlyExpenses: List<CategoryExpense> = emptyList(),
    val monthlyIncome: Double = 0.0,
    val monthlyExpenseTotal: Double = 0.0,
    val showAddWalletDialog: Boolean = false,
    val showAddTransactionSheet: Boolean = false,
    val transactionTypeToAdd: String? = null,  // "income", "expense", "transfer"
    val showEditWalletDialog: Boolean = false,
    val walletToEdit: Wallet? = null,
    val upcomingSubscriptions: List<RecurringTransactionEntity> = emptyList()
)
