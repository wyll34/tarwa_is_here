package com.ouailal.moneytrack.ui.transactions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ouailal.moneytrack.domain.model.Transaction
import com.ouailal.moneytrack.domain.model.TransactionType
import com.ouailal.moneytrack.ui.components.EmptyStateView
import com.ouailal.moneytrack.ui.components.ShimmerLoadingList
import com.ouailal.moneytrack.ui.components.SwipeToDeleteContainer
import com.ouailal.moneytrack.ui.components.formatAmount
import com.ouailal.moneytrack.ui.components.formatDate
import com.ouailal.moneytrack.ui.components.formatDateHeader
import com.ouailal.moneytrack.ui.components.getIconForName
import com.ouailal.moneytrack.ui.theme.ExpenseRed
import com.ouailal.moneytrack.ui.theme.IncomeGreen
import com.ouailal.moneytrack.ui.theme.TransferBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionListScreen(
    viewModel: TransactionViewModel = hiltViewModel(),
    onShowSnackbar: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // ─── Header ─────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Transactions",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            val context = androidx.compose.ui.platform.LocalContext.current
            IconButton(onClick = { viewModel.exportTransactions(context) }) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = "Export to CSV"
                )
            }
        }

        // ─── Search Bar ─────────────────────────────────
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            placeholder = { Text("Search transactions...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ─── Type Filter Chips ──────────────────────────────
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = uiState.selectedTypeFilter == null,
                    onClick = { viewModel.onTypeFilterChange(null) },
                    label = { Text("All") }
                )
            }
            item {
                FilterChip(
                    selected = uiState.selectedTypeFilter == TransactionType.INCOME,
                    onClick = { viewModel.onTypeFilterChange(TransactionType.INCOME) },
                    label = { Text("Income") }
                )
            }
            item {
                FilterChip(
                    selected = uiState.selectedTypeFilter == TransactionType.EXPENSE,
                    onClick = { viewModel.onTypeFilterChange(TransactionType.EXPENSE) },
                    label = { Text("Expense") }
                )
            }
            item {
                FilterChip(
                    selected = uiState.selectedTypeFilter == TransactionType.TRANSFER,
                    onClick = { viewModel.onTypeFilterChange(TransactionType.TRANSFER) },
                    label = { Text("Transfer") }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ─── Category Filter Chips ──────────────────────
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = uiState.selectedCategoryFilter == null,
                    onClick = { viewModel.onCategoryFilterChange(null) },
                    label = { Text("All") }
                )
            }
            items(uiState.categories) { category ->
                FilterChip(
                    selected = uiState.selectedCategoryFilter == category.id,
                    onClick = {
                        viewModel.onCategoryFilterChange(
                            if (uiState.selectedCategoryFilter == category.id) null else category.id
                        )
                    },
                    label = { Text(category.name) },
                    leadingIcon = {
                        Icon(
                            getIconForName(category.iconName),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ─── Transaction List ───────────────────────────
        when {
            uiState.isLoading -> ShimmerLoadingList()
            uiState.filteredTransactions.isEmpty() -> {
                EmptyStateView(
                    icon = Icons.Filled.Receipt,
                    title = "No transactions yet",
                    subtitle = "Start tracking your expenses and income from the Dashboard"
                )
            }
            else -> {
                // Group by date
                val grouped = uiState.filteredTransactions.groupBy { tx ->
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(tx.timestamp))
                }

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 100.dp),
                    modifier = Modifier.animateContentSize()
                ) {
                    grouped.forEach { (dateKey, transactions) ->
                        // Date header
                        item(key = "header_$dateKey") {
                            Text(
                                text = formatDateHeader(transactions.first().timestamp),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        items(
                            items = transactions,
                            key = { it.id }
                        ) { transaction ->
                            val category = uiState.categories.find { it.id == transaction.categoryId }
                            val fromWallet = uiState.wallets.find { it.id == transaction.fromWalletId }
                            val toWallet = uiState.wallets.find { it.id == transaction.toWalletId }

                            SwipeToDeleteContainer(
                                onDelete = {
                                    viewModel.deleteTransaction(transaction)
                                    onShowSnackbar("Transaction deleted")
                                }
                            ) {
                                TransactionItem(
                                    transaction = transaction,
                                    categoryName = category?.name ?: "Unknown",
                                    categoryIcon = category?.iconName ?: "more_horiz",
                                    walletName = when (transaction.type) {
                                        TransactionType.INCOME -> toWallet?.name
                                        TransactionType.EXPENSE -> fromWallet?.name
                                        TransactionType.TRANSFER -> "${fromWallet?.name ?: "?"} → ${toWallet?.name ?: "?"}"
                                    },
                                    onClick = { viewModel.showEditSheet(transaction) },
                                    onSplitClick = { viewModel.showSplitDialog(transaction) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ─── Edit Transaction Sheet ─────────────────────────
    if (uiState.showEditSheet && uiState.editingTransaction != null) {
        EditTransactionSheet(
            transaction = uiState.editingTransaction!!,
            categories = uiState.categories,
            wallets = uiState.wallets,
            onDismiss = { viewModel.hideEditSheet() },
            onSave = { updated ->
                viewModel.updateTransaction(updated)
                onShowSnackbar("Transaction updated")
            }
        )
    }

    // ─── Split Transaction Dialog ───────────────────────
    if (uiState.showSplitDialog && uiState.transactionToSplit != null) {
        SplitTransactionDialog(
            transaction = uiState.transactionToSplit!!,
            wallets = uiState.wallets,
            onDismiss = { viewModel.hideSplitDialog() },
            onSplit = { personWalletId, amount ->
                viewModel.splitTransaction(uiState.transactionToSplit!!, personWalletId, amount)
                onShowSnackbar("Transaction split successfully")
            }
        )
    }
}

@Composable
private fun TransactionItem(
    transaction: Transaction,
    categoryName: String,
    categoryIcon: String,
    walletName: String?,
    onClick: () -> Unit,
    onSplitClick: () -> Unit = {}
) {
    val (iconTint, amountColor, prefix) = when (transaction.type) {
        TransactionType.INCOME -> Triple(IncomeGreen, IncomeGreen, "+")
        TransactionType.EXPENSE -> Triple(ExpenseRed, ExpenseRed, "-")
        TransactionType.TRANSFER -> Triple(TransferBlue, TransferBlue, "")
    }

    val icon = if (transaction.type == TransactionType.TRANSFER) {
        Icons.Filled.SwapHoriz
    } else {
        getIconForName(categoryIcon)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = categoryName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (transaction.note != null) {
                Text(
                    text = transaction.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (walletName != null) {
                Text(
                    text = walletName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "$prefix${formatAmount(transaction.amount)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = amountColor
            )
            Text(
                text = formatDate(transaction.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
        }
        
        if (transaction.type == TransactionType.EXPENSE) {
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onSplitClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CallSplit,
                    contentDescription = "Split",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ─── Edit Transaction Sheet ─────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditTransactionSheet(
    transaction: Transaction,
    categories: List<com.ouailal.moneytrack.domain.model.Category>,
    wallets: List<com.ouailal.moneytrack.domain.model.Wallet>,
    onDismiss: () -> Unit,
    onSave: (Transaction) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf(transaction.amount.toString()) }
    var note by remember { mutableStateOf(transaction.note ?: "") }
    var selectedCategoryId by remember { mutableStateOf(transaction.categoryId) }
    var categoryExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Edit Transaction", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Amount (DH)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Category picker
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                OutlinedTextField(
                    value = categories.find { it.id == selectedCategoryId }?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.name) },
                            onClick = {
                                selectedCategoryId = cat.id
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = {
                        val amount = amountText.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            onSave(
                                transaction.copy(
                                    amount = amount,
                                    categoryId = selectedCategoryId,
                                    note = note.ifBlank { null }
                                )
                            )
                        }
                    }
                ) { Text("Save") }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}


@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@androidx.compose.runtime.Composable
fun SplitTransactionDialog(
    transaction: com.ouailal.moneytrack.domain.model.Transaction,
    wallets: List<com.ouailal.moneytrack.domain.model.Wallet>,
    onDismiss: () -> Unit,
    onSplit: (Long, Double) -> Unit
) {
    val peopleWallets = wallets.filter { it.type == com.ouailal.moneytrack.domain.model.WalletType.PERSON }
    var selectedPersonId by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(peopleWallets.firstOrNull()?.id) }
    var personExpanded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var amountText by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf((transaction.amount / 2).toString()) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { androidx.compose.material3.Text("Split Bill") },
        text = {
            androidx.compose.foundation.layout.Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)) {
                androidx.compose.material3.Text("Original Amount: ${com.ouailal.moneytrack.ui.components.formatAmount(transaction.amount)}", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                
                if (peopleWallets.isEmpty()) {
                    androidx.compose.material3.Text("No people added. Go to Debts to add people.", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                } else {
                    androidx.compose.material3.ExposedDropdownMenuBox(
                        expanded = personExpanded,
                        onExpandedChange = { personExpanded = !personExpanded }
                    ) {
                        androidx.compose.material3.OutlinedTextField(
                            value = peopleWallets.find { it.id == selectedPersonId }?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { androidx.compose.material3.Text("Who owes you?") },
                            trailingIcon = { androidx.compose.material3.ExposedDropdownMenuDefaults.TrailingIcon(expanded = personExpanded) },
                            modifier = androidx.compose.ui.Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = personExpanded,
                            onDismissRequest = { personExpanded = false }
                        ) {
                            peopleWallets.forEach { person ->
                                DropdownMenuItem(
                                    text = { androidx.compose.material3.Text(person.name) },
                                    onClick = {
                                        selectedPersonId = person.id
                                        personExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    androidx.compose.material3.OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { androidx.compose.material3.Text("Amount they owe") },
                        singleLine = true,
                        modifier = androidx.compose.ui.Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.FilledTonalButton(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    if (amount != null && amount > 0 && selectedPersonId != null && amount < transaction.amount) {
                        onSplit(selectedPersonId!!, amount)
                    }
                },
                enabled = peopleWallets.isNotEmpty()
            ) {
                androidx.compose.material3.Text("Split")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { androidx.compose.material3.Text("Cancel") }
        }
    )
}
