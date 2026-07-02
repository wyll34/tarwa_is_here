import sys

filepath = r'C:\Users\OUAILAL\Desktop\9rya\moneytrack\app\src\main\java\com\ouailal\moneytrack\ui\transactions\TransactionListScreen.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Fix missing CallSplit import
if 'CallSplit' not in content:
    content = content.replace('import androidx.compose.material.icons.filled.Clear', 'import androidx.compose.material.icons.filled.Clear\nimport androidx.compose.material.icons.filled.CallSplit')

# 2. Append SplitTransactionDialog
dialog_code = '''
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SplitTransactionDialog(
    transaction: com.ouailal.moneytrack.domain.model.Transaction,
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
                Text("Original Amount: ${com.ouailal.moneytrack.ui.components.formatAmount(transaction.amount)}", style = MaterialTheme.typography.bodyMedium)
                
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
                        label = { Text("Amount they owe") },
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

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
