import sys

filepath = r'C:\Users\OUAILAL\Desktop\9rya\moneytrack\app\src\main\java\com\ouailal\moneytrack\ui\transactions\TransactionListScreen.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# Add to the end of the main compose function
search1 = '''    // ─── Edit Transaction Sheet ─────────────────────────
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
}'''

replace1 = '''    // ─── Edit Transaction Sheet ─────────────────────────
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
}'''

content = content.replace(search1, replace1)

# Add SplitTransactionDialog composable at the very end
dialog_code = '''

// ─── Split Transaction Dialog ───────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SplitTransactionDialog(
    transaction: Transaction,
    wallets: List<com.ouailal.moneytrack.domain.model.Wallet>,
    onDismiss: () -> Unit,
    onSplit: (Long, Double) -> Unit
) {
    val peopleWallets = wallets.filter { it.type == com.ouailal.moneytrack.domain.model.WalletType.PERSON }
    var selectedPersonId by remember { mutableStateOf(peopleWallets.firstOrNull()?.id) }
    var personExpanded by remember { mutableStateOf(false) }
    var amountText by remember { mutableStateOf((transaction.amount / 2).toString()) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Split Bill") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Original Amount: ${formatAmount(transaction.amount)}", style = MaterialTheme.typography.bodyMedium)
                
                if (peopleWallets.isEmpty()) {
                    Text("No people added. Go to Debts to add people.", color = MaterialTheme.colorScheme.error)
                } else {
                    ExposedDropdownMenuBox(
                        expanded = personExpanded,
                        onExpandedChange = { personExpanded = !personExpanded }
                    ) {
                        OutlinedTextField(
                            value = peopleWallets.find { it.id == selectedPersonId }?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Who owes you?") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = personExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = personExpanded,
                            onDismissRequest = { personExpanded = false }
                        ) {
                            peopleWallets.forEach { person ->
                                DropdownMenuItem(
                                    text = { Text(person.name) },
                                    onClick = {
                                        selectedPersonId = person.id
                                        personExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount they owe (DH)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            FilledTonalButton(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    if (amount != null && amount > 0 && selectedPersonId != null && amount < transaction.amount) {
                        onSplit(selectedPersonId!!, amount)
                    }
                },
                enabled = peopleWallets.isNotEmpty()
            ) {
                Text("Split")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
'''

if 'SplitTransactionDialog' not in content:
    content += dialog_code

# Update SwipeToDeleteContainer to use swipe to split? No, let's just add an icon to the TransactionItem right side.
search3 = '''        Column(horizontalAlignment = Alignment.End) {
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
    }'''

replace3 = '''        Column(horizontalAlignment = Alignment.End) {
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
    }'''

content = content.replace(search3, replace3)

# Update TransactionItem signature
search4 = '''private fun TransactionItem(
    transaction: Transaction,
    categoryName: String,
    categoryIcon: String,
    walletName: String?,
    onClick: () -> Unit
) {'''
replace4 = '''private fun TransactionItem(
    transaction: Transaction,
    categoryName: String,
    categoryIcon: String,
    walletName: String?,
    onClick: () -> Unit,
    onSplitClick: () -> Unit = {}
) {'''
content = content.replace(search4, replace4)

# Add onSplitClick to the call
search5 = '''                                    onClick = { viewModel.showEditSheet(transaction) }
                                )'''
replace5 = '''                                    onClick = { viewModel.showEditSheet(transaction) },
                                    onSplitClick = { viewModel.showSplitDialog(transaction) }
                                )'''
content = content.replace(search5, replace5)

# Fix imports
if 'Icons.Filled.CallSplit' not in content:
    content = content.replace('import androidx.compose.material.icons.filled.Clear', 'import androidx.compose.material.icons.filled.Clear\nimport androidx.compose.material.icons.filled.CallSplit')

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
