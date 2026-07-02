package com.ouailal.moneytrack.ui.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ouailal.moneytrack.domain.model.Transaction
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DebtUiState(
    val isLoading: Boolean = true,
    val people: List<Wallet> = emptyList(),
    val liquidWallets: List<Wallet> = emptyList(),
    val totalIOwe: Double = 0.0,
    val totalTheyOwe: Double = 0.0,
    val showAddPersonSheet: Boolean = false,
    val showRecordDebtSheet: Boolean = false,
    val showEditPersonDialog: Boolean = false,
    val personToEdit: Wallet? = null,
    val showPersonTransactionsSheet: Boolean = false,
    val selectedPersonForTransactions: Wallet? = null,
    val selectedPersonTransactions: List<Transaction> = emptyList(),
    val showRepaySheet: Boolean = false,
    val personToRepay: Wallet? = null
)

@HiltViewModel
class DebtViewModel @Inject constructor(
    private val walletRepository: WalletRepository,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DebtUiState())
    val uiState: StateFlow<DebtUiState> = _uiState.asStateFlow()
    
    private var transferCategoryId: Long = 13L // Default fallback

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            walletRepository.getAllWallets().collect { allWallets ->
                val people = allWallets.filter { it.type == WalletType.PERSON }
                val liquidWallets = allWallets.filter { it.type != WalletType.PERSON }

                var totalIOwe = 0.0
                var totalTheyOwe = 0.0

                for (person in people) {
                    if (person.balance < 0) {
                        totalIOwe += kotlin.math.abs(person.balance)
                    } else if (person.balance > 0) {
                        totalTheyOwe += person.balance
                    }
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    people = people,
                    liquidWallets = liquidWallets,
                    totalIOwe = totalIOwe,
                    totalTheyOwe = totalTheyOwe
                )
            }
        }
        viewModelScope.launch {
            categoryRepository.getAllCategories().collect { categories ->
                val transferCategory = categories.find { it.name.equals("Transfer", ignoreCase = true) }
                if (transferCategory != null) {
                    transferCategoryId = transferCategory.id
                }
            }
        }
    }

    fun showAddPersonSheet() {
        _uiState.value = _uiState.value.copy(showAddPersonSheet = true)
    }

    fun hideAddPersonSheet() {
        _uiState.value = _uiState.value.copy(showAddPersonSheet = false)
    }

    fun addPerson(name: String) {
        viewModelScope.launch {
            walletRepository.insertWallet(
                Wallet(name = name, type = WalletType.PERSON, balance = 0.0)
            )
            hideAddPersonSheet()
        }
    }

    fun showRecordDebtSheet() {
        _uiState.value = _uiState.value.copy(showRecordDebtSheet = true)
    }

    fun hideRecordDebtSheet() {
        _uiState.value = _uiState.value.copy(showRecordDebtSheet = false)
    }

    fun deletePerson(person: Wallet) {
        viewModelScope.launch {
            // First find and delete all transactions associated with this person
            // to ensure liquid wallets are properly reverted.
            transactionRepository.getAllTransactions().collect { allTransactions ->
                val associatedTransactions = allTransactions.filter { 
                    it.fromWalletId == person.id || it.toWalletId == person.id 
                }
                associatedTransactions.forEach { transaction ->
                    transactionRepository.deleteTransaction(transaction)
                }
                
                // Then delete the person
                walletRepository.deleteWallet(person)
                hideEditPersonDialog()
            }
        }
    }

    fun showEditPersonDialog(person: Wallet) {
        _uiState.value = _uiState.value.copy(showEditPersonDialog = true, personToEdit = person)
    }

    fun hideEditPersonDialog() {
        _uiState.value = _uiState.value.copy(showEditPersonDialog = false, personToEdit = null)
    }

    fun updatePerson(id: Long, name: String, balance: Double) {
        viewModelScope.launch {
            walletRepository.updateWallet(
                Wallet(id = id, name = name, type = WalletType.PERSON, balance = balance)
            )
            hideEditPersonDialog()
        }
    }

    fun showPersonTransactions(person: Wallet) {
        _uiState.value = _uiState.value.copy(
            showPersonTransactionsSheet = true, 
            selectedPersonForTransactions = person
        )
        // Fetch transactions for this person
        viewModelScope.launch {
            transactionRepository.getAllTransactions().collect { allTransactions ->
                val personTransactions = allTransactions.filter { 
                    it.fromWalletId == person.id || it.toWalletId == person.id 
                }.sortedByDescending { it.timestamp }
                
                _uiState.value = _uiState.value.copy(selectedPersonTransactions = personTransactions)
            }
        }
    }

    fun hidePersonTransactions() {
        _uiState.value = _uiState.value.copy(
            showPersonTransactionsSheet = false, 
            selectedPersonForTransactions = null,
            selectedPersonTransactions = emptyList()
        )
    }

    fun deleteDebtTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transaction)
            // It will automatically trigger flow updates
        }
    }

    fun showRepaySheet(person: Wallet) {
        _uiState.value = _uiState.value.copy(showRepaySheet = true, personToRepay = person)
    }

    fun hideRepaySheet() {
        _uiState.value = _uiState.value.copy(showRepaySheet = false, personToRepay = null)
    }

    fun executeRepayment(
        amount: Double,
        personId: Long,
        walletId: Long,
        isTheyOweMe: Boolean // True means they are paying me back (Person -> Liquid)
    ) {
        viewModelScope.launch {
            // "Repayment" is basically a debt transaction in the reverse direction.
            // If they owe me money, their balance is positive. A repayment reduces it.
            // If I owe them money, their balance is negative. A repayment increases it.
            val categoryName = "Debt Repayment"
            var categoryId: Long? = null
            
            // Try to find the category
            val categories = categoryRepository.getAllCategories().first()
            val existingCategory = categories.find { it.name == categoryName }
            
            if (existingCategory != null) {
                categoryId = existingCategory.id
            } else {
                categoryId = categoryRepository.insertCategory(
                    com.ouailal.moneytrack.domain.model.Category(
                        name = categoryName,
                        iconName = "check_circle"
                    )
                )
            }

            if (categoryId != null) {
                // If they owe me (balance > 0) -> I lent them earlier. Now they are giving money BACK to me.
                // Flow: Person -> Liquid Wallet
                // If I owe them (balance < 0) -> I borrowed from them earlier. Now I am giving money BACK to them.
                // Flow: Liquid Wallet -> Person
                val fromWallet = if (isTheyOweMe) personId else walletId
                val toWallet = if (isTheyOweMe) walletId else personId

                transactionRepository.createTransfer(
                    fromWalletId = fromWallet,
                    toWalletId = toWallet,
                    amount = amount,
                    categoryId = categoryId,
                    note = "Partial/Full Repayment"
                )
            }
            hideRepaySheet()
        }
    }

    fun executeDebtTransaction(
        amount: Double,
        personId: Long,
        liquidWalletId: Long,
        isTheyOweMe: Boolean,
        note: String?
    ) {
        val fromWalletId: Long
        val toWalletId: Long

        if (isTheyOweMe) {
            // I gave them money, so my liquid decreases, their balance (what they owe me) increases.
            // Transfer from Liquid to Person.
            fromWalletId = liquidWalletId
            toWalletId = personId
        } else {
            // They gave me money, so my liquid increases, their balance (what they owe me) decreases / becomes negative (I owe them).
            // Transfer from Person to Liquid.
            fromWalletId = personId
            toWalletId = liquidWalletId
        }

        viewModelScope.launch {
            transactionRepository.createTransfer(
                fromWalletId = fromWalletId,
                toWalletId = toWalletId,
                amount = amount,
                categoryId = transferCategoryId,
                note = note
            )
            hideRecordDebtSheet()
        }
    }
}
