package com.ouailal.moneytrack.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ouailal.moneytrack.domain.model.Category
import com.ouailal.moneytrack.domain.model.Transaction
import com.ouailal.moneytrack.domain.model.TransactionType
import com.ouailal.moneytrack.domain.model.Wallet
import com.ouailal.moneytrack.domain.model.WalletType
import com.ouailal.moneytrack.domain.repository.CategoryRepository
import com.ouailal.moneytrack.domain.repository.TransactionRepository
import com.ouailal.moneytrack.domain.repository.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

import com.ouailal.moneytrack.data.local.dao.RecurringTransactionDao

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val walletRepository: WalletRepository,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val recurringTransactionDao: RecurringTransactionDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _wallets = MutableStateFlow<List<Wallet>>(emptyList())

    init {
        loadDashboardData()
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.ensureDefaultCategories()
            categoryRepository.getAllCategories().collect { cats ->
                _categories.value = cats
            }
        }
    }

    private fun loadDashboardData() {
        val (startOfMonth, endOfMonth) = getCurrentMonthRange()

        viewModelScope.launch {
            combine(
                walletRepository.getAllWallets(),
                walletRepository.getLiquidBalance(),
                walletRepository.getPureBalance(),
                transactionRepository.getExpensesByCategory(startOfMonth, endOfMonth),
                transactionRepository.getTotalIncome(startOfMonth, endOfMonth),
                transactionRepository.getTotalExpense(startOfMonth, endOfMonth),
                recurringTransactionDao.getAllRecurringTransactions()
            ) { values ->
                val wallets = values[0] as List<Wallet>
                val liquidBalance = values[1] as Double
                val pureBalance = values[2] as Double
                val expenses = values[3] as List<com.ouailal.moneytrack.domain.model.CategoryExpense>
                val income = values[4] as Double
                val expenseTotal = values[5] as Double
                val subscriptions = (values[6] as List<com.ouailal.moneytrack.data.local.entity.RecurringTransactionEntity>).filter { it.isActive }
                
                val totalBorrowed = wallets.filter { it.type == WalletType.PERSON && it.balance < 0 }.sumOf { kotlin.math.abs(it.balance) }
                val balancedWallet = pureBalance - totalBorrowed

                _wallets.value = wallets
                DashboardUiState(
                    isLoading = false,
                    availableBalance = liquidBalance,
                    pureBalance = pureBalance,
                    balancedWallet = balancedWallet,
                    wallets = wallets.filter { it.type != WalletType.PERSON },
                    monthlyExpenses = expenses,
                    monthlyIncome = income,
                    monthlyExpenseTotal = expenseTotal,
                    upcomingSubscriptions = subscriptions
                )
            }.collect { state ->
                _uiState.value = state.copy(
                    showAddWalletDialog = _uiState.value.showAddWalletDialog,
                    showAddTransactionSheet = _uiState.value.showAddTransactionSheet,
                    transactionTypeToAdd = _uiState.value.transactionTypeToAdd
                )
            }
        }
    }

    fun showAddWalletDialog() {
        _uiState.update { it.copy(showAddWalletDialog = true) }
    }

    fun hideAddWalletDialog() {
        _uiState.update { it.copy(showAddWalletDialog = false) }
    }

    fun showAddTransactionSheet(type: String) {
        _uiState.update { it.copy(showAddTransactionSheet = true, transactionTypeToAdd = type) }
    }

    fun hideAddTransactionSheet() {
        _uiState.update { it.copy(showAddTransactionSheet = false, transactionTypeToAdd = null) }
    }

    fun addWallet(name: String, type: WalletType, initialBalance: Double) {
        viewModelScope.launch {
            walletRepository.insertWallet(
                Wallet(name = name, type = type, balance = initialBalance)
            )
            hideAddWalletDialog()
        }
    }

    fun showEditWalletDialog(wallet: Wallet) {
        _uiState.update { it.copy(showEditWalletDialog = true, walletToEdit = wallet) }
    }

    fun hideEditWalletDialog() {
        _uiState.update { it.copy(showEditWalletDialog = false, walletToEdit = null) }
    }

    fun updateWallet(id: Long, name: String, type: WalletType, balance: Double) {
        viewModelScope.launch {
            walletRepository.updateWallet(
                Wallet(id = id, name = name, type = type, balance = balance)
            )
            hideEditWalletDialog()
        }
    }

    fun deleteWallet(wallet: Wallet) {
        viewModelScope.launch {
            walletRepository.deleteWallet(wallet)
            hideEditWalletDialog()
        }
    }

    fun addTransaction(
        type: TransactionType,
        amount: Double,
        fromWalletId: Long?,
        toWalletId: Long?,
        categoryId: Long,
        note: String?
    ) {
        viewModelScope.launch {
            if (type == TransactionType.TRANSFER && fromWalletId != null && toWalletId != null) {
                transactionRepository.createTransfer(
                    fromWalletId = fromWalletId,
                    toWalletId = toWalletId,
                    amount = amount,
                    categoryId = categoryId,
                    note = note
                )
            } else {
                transactionRepository.insertTransaction(
                    Transaction(
                        type = type,
                        amount = amount,
                        fromWalletId = fromWalletId,
                        toWalletId = toWalletId,
                        categoryId = categoryId,
                        note = note
                    )
                )
            }
            hideAddTransactionSheet()
        }
    }

    private fun getCurrentMonthRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfMonth = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        val endOfMonth = calendar.timeInMillis

        return startOfMonth to endOfMonth
    }
}
