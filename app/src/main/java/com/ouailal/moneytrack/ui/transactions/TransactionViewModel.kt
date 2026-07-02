package com.ouailal.moneytrack.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ouailal.moneytrack.domain.model.Category
import com.ouailal.moneytrack.domain.model.Transaction
import com.ouailal.moneytrack.domain.model.TransactionType
import com.ouailal.moneytrack.domain.model.Wallet
import com.ouailal.moneytrack.domain.repository.CategoryRepository
import com.ouailal.moneytrack.domain.repository.TransactionRepository
import com.ouailal.moneytrack.domain.repository.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionUiState(
    val isLoading: Boolean = true,
    val transactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val wallets: List<Wallet> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryFilter: Long? = null,
    val selectedTypeFilter: TransactionType? = null,
    val showEditSheet: Boolean = false,
    val editingTransaction: Transaction? = null,
    val showSplitDialog: Boolean = false,
    val transactionToSplit: Transaction? = null
)

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val walletRepository: WalletRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                transactionRepository.getAllTransactions(),
                categoryRepository.getAllCategories(),
                walletRepository.getAllWallets()
            ) { transactions, categories, wallets ->
                Triple(transactions, categories, wallets)
            }.collect { (transactions, categories, wallets) ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    transactions = transactions,
                    filteredTransactions = filterTransactions(
                        transactions,
                        _uiState.value.searchQuery,
                        _uiState.value.selectedCategoryFilter,
                        _uiState.value.selectedTypeFilter
                    ),
                    categories = categories,
                    wallets = wallets
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            filteredTransactions = filterTransactions(
                _uiState.value.transactions,
                query,
                _uiState.value.selectedCategoryFilter,
                _uiState.value.selectedTypeFilter
            )
        )
    }

    fun onCategoryFilterChange(categoryId: Long?) {
        _uiState.value = _uiState.value.copy(
            selectedCategoryFilter = categoryId,
            filteredTransactions = filterTransactions(
                _uiState.value.transactions,
                _uiState.value.searchQuery,
                categoryId,
                _uiState.value.selectedTypeFilter
            )
        )
    }

    fun onTypeFilterChange(type: TransactionType?) {
        _uiState.value = _uiState.value.copy(
            selectedTypeFilter = type,
            filteredTransactions = filterTransactions(
                _uiState.value.transactions,
                _uiState.value.searchQuery,
                _uiState.value.selectedCategoryFilter,
                type
            )
        )
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transaction)
        }
    }

    fun showEditSheet(transaction: Transaction) {
        _uiState.value = _uiState.value.copy(showEditSheet = true, editingTransaction = transaction)
    }

    fun hideEditSheet() {
        _uiState.value = _uiState.value.copy(showEditSheet = false, editingTransaction = null)
    }

    fun showSplitDialog(transaction: Transaction) {
        _uiState.value = _uiState.value.copy(showSplitDialog = true, transactionToSplit = transaction)
    }

    fun hideSplitDialog() {
        _uiState.value = _uiState.value.copy(showSplitDialog = false, transactionToSplit = null)
    }

    fun splitTransaction(transaction: Transaction, personWalletId: Long, splitAmount: Double) {
        viewModelScope.launch {
            if (transaction.type == TransactionType.EXPENSE && transaction.fromWalletId != null) {
                // Update original expense
                val updatedExpense = transaction.copy(amount = transaction.amount - splitAmount)
                transactionRepository.updateTransaction(updatedExpense)
                
                // Create transfer (loan) to person
                val transfer = Transaction(
                    type = TransactionType.TRANSFER,
                    amount = splitAmount,
                    fromWalletId = transaction.fromWalletId,
                    toWalletId = personWalletId,
                    categoryId = transaction.categoryId, // Keep same category or find transfer category
                    note = "Split: ${transaction.note ?: "Expense"}"
                )
                transactionRepository.insertTransaction(transfer)
            }
            hideSplitDialog()
        }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.updateTransaction(transaction)
            hideEditSheet()
        }
    }

    private fun filterTransactions(
        transactions: List<Transaction>,
        query: String,
        categoryId: Long?,
        type: TransactionType?
    ): List<Transaction> {
        return transactions.filter { tx ->
            val matchesQuery = query.isBlank() ||
                    tx.note?.contains(query, ignoreCase = true) == true
            val matchesCategory = categoryId == null || tx.categoryId == categoryId
            val matchesType = type == null || tx.type == type
            matchesQuery && matchesCategory && matchesType
        }
    }

    fun exportTransactions(context: android.content.Context) {
        val state = _uiState.value
        com.ouailal.moneytrack.utils.CsvExporter.exportTransactionsAndShare(
            context = context,
            transactions = state.filteredTransactions,
            categories = state.categories,
            wallets = state.wallets
        )
    }
}
