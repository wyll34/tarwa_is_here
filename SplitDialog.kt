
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
                        androidx.compose.material3.ExposedDropdownMenu(
                            expanded = personExpanded,
                            onDismissRequest = { personExpanded = false }
                        ) {
                            peopleWallets.forEach { person ->
                                androidx.compose.material3.DropdownMenuItem(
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
