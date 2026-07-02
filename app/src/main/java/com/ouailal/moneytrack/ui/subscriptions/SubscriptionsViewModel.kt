package com.ouailal.moneytrack.ui.subscriptions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ouailal.moneytrack.data.local.entity.RecurringTransactionEntity
import com.ouailal.moneytrack.domain.model.Category
import com.ouailal.moneytrack.domain.model.TransactionType
import com.ouailal.moneytrack.domain.model.Wallet
import com.ouailal.moneytrack.domain.repository.CategoryRepository
import com.ouailal.moneytrack.domain.repository.RecurringTransactionRepository
import com.ouailal.moneytrack.domain.repository.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class SubscriptionsUiState(
    val subscriptions: List<RecurringTransactionEntity> = emptyList(),
    val wallets: List<Wallet> = emptyList(),
    val categories: List<Category> = emptyList(),
    val showAddDialog: Boolean = false
)

@HiltViewModel
class SubscriptionsViewModel @Inject constructor(
    private val repository: RecurringTransactionRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionsUiState())
    val uiState: StateFlow<SubscriptionsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                repository.getAllRecurringTransactions(),
                walletRepository.getAllWallets(),
                categoryRepository.getAllCategories()
            ) { subs, wallets, categories ->
                Triple(subs, wallets, categories)
            }.collect { (subs, wallets, categories) ->
                _uiState.value = _uiState.value.copy(
                    subscriptions = subs,
                    wallets = wallets,
                    categories = categories
                )
            }
        }
    }

    fun showAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = true)
    }

    fun hideAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = false)
    }

    fun addSubscription(
        amount: Double,
        walletId: Long,
        categoryId: Long,
        frequency: String,
        note: String
    ) {
        viewModelScope.launch {
            val nextExecution = Calendar.getInstance().apply {
                when (frequency) {
                    "DAILY" -> add(Calendar.DAY_OF_YEAR, 1)
                    "WEEKLY" -> add(Calendar.WEEK_OF_YEAR, 1)
                    "MONTHLY" -> add(Calendar.MONTH, 1)
                    "YEARLY" -> add(Calendar.YEAR, 1)
                }
            }.timeInMillis

            val sub = RecurringTransactionEntity(
                type = TransactionType.EXPENSE,
                amount = amount,
                fromWalletId = walletId,
                categoryId = categoryId,
                frequency = frequency,
                nextExecutionTime = nextExecution,
                note = note
            )
            repository.insertRecurringTransaction(sub)
            hideAddDialog()
        }
    }

    fun deleteSubscription(sub: RecurringTransactionEntity) {
        viewModelScope.launch {
            repository.deleteRecurringTransaction(sub)
        }
    }
}
