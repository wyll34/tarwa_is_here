package com.ouailal.moneytrack.ui.debts

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.ouailal.moneytrack.domain.model.Wallet
import com.ouailal.moneytrack.ui.components.EmptyStateView
import com.ouailal.moneytrack.ui.components.ShimmerLoadingList
import com.ouailal.moneytrack.ui.components.formatAmount
import com.ouailal.moneytrack.ui.theme.ExpenseRed
import com.ouailal.moneytrack.ui.theme.IncomeGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtListScreen(
    viewModel: DebtViewModel = hiltViewModel(),
    onShowSnackbar: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("They Own Me", "I Own Them", "People")

    Scaffold(
        floatingActionButton = {
            if (selectedTab == 2) {
                FloatingActionButton(
                    onClick = { viewModel.showAddPersonSheet() },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Icon(Icons.Filled.Person, contentDescription = "Add Person")
                }
            } else {
                FloatingActionButton(
                    onClick = { viewModel.showRecordDebtSheet() },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Record Debt")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header
            Text(
                "People & Debts",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            // Summary Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DebtSummaryCard(
                    label = "Total They Own Me",
                    amount = uiState.totalIOwe,
                    color = ExpenseRed,
                    icon = Icons.Filled.ArrowUpward,
                    modifier = Modifier.weight(1f)
                )
                DebtSummaryCard(
                    label = "Total I Own Them",
                    amount = uiState.totalTheyOwe,
                    color = IncomeGreen,
                    icon = Icons.Filled.ArrowDownward,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tabs
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            // Lists
            when {
                uiState.isLoading -> ShimmerLoadingList()
                selectedTab == 2 -> {
                    // People Tab
                    if (uiState.people.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Filled.Handshake,
                            title = "No people added",
                            subtitle = "Add someone to start tracking debts!"
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 0.dp),
                            modifier = Modifier.animateContentSize()
                        ) {
                            items(uiState.people, key = { it.id }) { person ->
                                PersonCard(
                                    person = person,
                                    onDeletePerson = { viewModel.deletePerson(person) },
                                    onEditPerson = { viewModel.showEditPersonDialog(person) },
                                    onRepay = null
                                )
                            }
                        }
                    }
                }
                else -> {
                    // Debts Tabs
                    val people = if (selectedTab == 0) {
                        uiState.people.filter { it.balance < 0 }
                    } else {
                        uiState.people.filter { it.balance > 0 }
                    }

                    if (uiState.people.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Filled.Handshake,
                            title = "No people added",
                            subtitle = "Add someone to start tracking debts!"
                        )
                    } else if (people.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Filled.Handshake,
                            title = "No debts here",
                            subtitle = if (selectedTab == 0) "They don't own any of your money!" else "You don't own anyone's money!"
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 0.dp),
                            modifier = Modifier.animateContentSize()
                        ) {
                            items(people, key = { it.id }) { person ->
                                PersonCard(
                                    person = person,
                                    onDeletePerson = null,
                                    onEditPerson = { viewModel.showPersonTransactions(person) },
                                    onRepay = { viewModel.showRepaySheet(person) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Person Sheet
    if (uiState.showAddPersonSheet) {
        AddPersonBottomSheet(
            onDismiss = { viewModel.hideAddPersonSheet() },
            onConfirm = { name ->
                viewModel.addPerson(name)
                onShowSnackbar("Person '$name' added")
            }
        )
    }

    if (uiState.showRecordDebtSheet) {
        RecordDebtBottomSheet(
            people = uiState.people,
            liquidWallets = uiState.liquidWallets,
            onDismiss = { viewModel.hideRecordDebtSheet() },
            onConfirm = { amount, personId, walletId, isTheyOweMe, note ->
                viewModel.executeDebtTransaction(amount, personId, walletId, isTheyOweMe, note)
                onShowSnackbar("Debt recorded")
            }
        )
    }
    if (uiState.showEditPersonDialog && uiState.personToEdit != null) {
        EditPersonDialog(
            person = uiState.personToEdit!!,
            onDismiss = { viewModel.hideEditPersonDialog() },
            onConfirm = { id, name, balance ->
                viewModel.updatePerson(id, name, balance)
                onShowSnackbar("Person '$name' updated")
            },
            onDelete = { person ->
                viewModel.deletePerson(person)
                onShowSnackbar("Person '${person.name}' deleted")
            }
        )
    }

    if (uiState.showPersonTransactionsSheet && uiState.selectedPersonForTransactions != null) {
        PersonTransactionsBottomSheet(
            person = uiState.selectedPersonForTransactions!!,
            transactions = uiState.selectedPersonTransactions,
            onDismiss = { viewModel.hidePersonTransactions() },
            onDeleteTransaction = { transaction -> 
                viewModel.deleteDebtTransaction(transaction)
                onShowSnackbar("Debt deleted successfully")
            }
        )
    }

    if (uiState.showRepaySheet && uiState.personToRepay != null) {
        RepayDebtBottomSheet(
            person = uiState.personToRepay!!,
            liquidWallets = uiState.liquidWallets,
            onDismiss = { viewModel.hideRepaySheet() },
            onConfirm = { amount, walletId, isTheyOweMe ->
                viewModel.executeRepayment(amount, uiState.personToRepay!!.id, walletId, isTheyOweMe)
                onShowSnackbar("Repayment recorded")
            }
        )
    }
}

@Composable
private fun DebtSummaryCard(
    label: String,
    amount: Double,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(color.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(color.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(label, style = MaterialTheme.typography.labelMedium, color = color)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    formatAmount(amount),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
        }
    }
}

@Composable
private fun PersonCard(
    person: Wallet,
    onDeletePerson: (() -> Unit)?,
    onEditPerson: (() -> Unit)?,
    onRepay: (() -> Unit)?
) {
    val amountColor = if (person.balance > 0) IncomeGreen else if (person.balance < 0) ExpenseRed else MaterialTheme.colorScheme.onSurface

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(enabled = onEditPerson != null) { onEditPerson?.invoke() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = person.name.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = person.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (person.balance > 0) "You lent them ${formatAmount(person.balance)}"
                        else if (person.balance < 0) "They lent you ${formatAmount(kotlin.math.abs(person.balance))}"
                        else "Settled (0.0 DH)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = amountColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (onDeletePerson != null) {
                    androidx.compose.material3.IconButton(onClick = onDeletePerson) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete Person", tint = ExpenseRed)
                    }
                }
            }

            if (onRepay != null && person.balance != 0.0) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    FilledTonalButton(onClick = onRepay) {
                        val icon = if (person.balance > 0) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward
                        val text = if (person.balance > 0) "Record Repayment" else "Pay Them Back"
                        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPersonBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var personName by remember { mutableStateOf("") }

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
            Text("Add Person", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = personName,
                onValueChange = { personName = it },
                label = { Text("Person Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = {
                        if (personName.isNotBlank()) {
                            onConfirm(personName.trim())
                        }
                    }
                ) { Text("Save") }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordDebtBottomSheet(
    people: List<Wallet>,
    liquidWallets: List<Wallet>,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, personId: Long, walletId: Long, isTheyOweMe: Boolean, note: String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    
    var selectedWalletId by remember { mutableLongStateOf(liquidWallets.firstOrNull()?.id ?: 0L) }
    var walletExpanded by remember { mutableStateOf(false) }

    var selectedPersonId by remember { mutableLongStateOf(people.firstOrNull()?.id ?: 0L) }
    var personExpanded by remember { mutableStateOf(false) }

    var isTheyOweMe by remember { mutableStateOf(true) } // true = They Owe Me, false = I Owe Them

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
            Text("Record Debt", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            // Segmented buttons / Row for Type
            Row(modifier = Modifier.fillMaxWidth()) {
                FilledTonalButton(
                    onClick = { isTheyOweMe = true },
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (isTheyOweMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isTheyOweMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text("I Lent Money")
                }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = { isTheyOweMe = false },
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (!isTheyOweMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (!isTheyOweMe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text("I Borrowed")
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Amount (DH)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Person Dropdown
            ExposedDropdownMenuBox(
                expanded = personExpanded,
                onExpandedChange = { personExpanded = !personExpanded }
            ) {
                OutlinedTextField(
                    value = people.find { it.id == selectedPersonId }?.name ?: "Select Person",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Person") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = personExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(expanded = personExpanded, onDismissRequest = { personExpanded = false }) {
                    people.forEach { person ->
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

            // Wallet Dropdown
            ExposedDropdownMenuBox(
                expanded = walletExpanded,
                onExpandedChange = { walletExpanded = !walletExpanded }
            ) {
                OutlinedTextField(
                    value = liquidWallets.find { it.id == selectedWalletId }?.name ?: "Select Wallet",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(if (isTheyOweMe) "Wallet Used to Lend" else "Wallet Receiving Money") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = walletExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(expanded = walletExpanded, onDismissRequest = { walletExpanded = false }) {
                    liquidWallets.forEach { wallet ->
                        DropdownMenuItem(
                            text = { Text("${wallet.name} (${formatAmount(wallet.balance)})") },
                            onClick = {
                                selectedWalletId = wallet.id
                                walletExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Reason / Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = {
                        val amount = amountText.toDoubleOrNull()
                        if (amount != null && amount > 0 && selectedWalletId != 0L && selectedPersonId != 0L) {
                            onConfirm(amount, selectedPersonId, selectedWalletId, isTheyOweMe, note.ifBlank { null })
                        }
                    }
                ) { Text("Save Debt") }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RepayDebtBottomSheet(
    person: Wallet,
    liquidWallets: List<Wallet>,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, walletId: Long, isTheyOweMe: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    // If balance > 0, they owe me. So they are repaying me.
    val isTheyOweMe = person.balance > 0
    val totalDebt = kotlin.math.abs(person.balance)
    
    var amountText by remember { mutableStateOf(totalDebt.toString()) }
    var selectedWalletId by remember { mutableStateOf(liquidWallets.firstOrNull()?.id ?: 0L) }
    var expanded by remember { mutableStateOf(false) }
    val selectedWalletName = liquidWallets.find { it.id == selectedWalletId }?.name ?: "Select Wallet"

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
            Text(
                if (isTheyOweMe) "Record Repayment from ${person.name}" else "Pay Back ${person.name}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Total Debt: ${formatAmount(totalDebt)}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            // Amount Input
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Repayment Amount (DH)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = amountText == totalDebt.toString(),
                    onClick = { amountText = totalDebt.toString() },
                    label = { Text("Full Repayment") }
                )
                FilterChip(
                    selected = amountText != totalDebt.toString() && amountText.isNotEmpty(),
                    onClick = { amountText = "" },
                    label = { Text("Custom Amount") }
                )
            }

            // Wallet Selection
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedWalletName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(if (isTheyOweMe) "Receive to Wallet" else "Pay from Wallet") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true).fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    liquidWallets.forEach { wallet ->
                        DropdownMenuItem(
                            text = { Text(wallet.name) },
                            onClick = {
                                selectedWalletId = wallet.id
                                expanded = false
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = {
                        val amount = amountText.toDoubleOrNull()
                        if (amount != null && amount > 0 && selectedWalletId != 0L) {
                            // Ensure they don't repay more than they owe
                            val finalAmount = if (amount > totalDebt) totalDebt else amount
                            onConfirm(finalAmount, selectedWalletId, isTheyOweMe)
                        }
                    }
                ) { Text("Confirm Repayment") }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable

private fun EditPersonDialog(
    person: Wallet,
    onDismiss: () -> Unit,
    onConfirm: (Long, String, Double) -> Unit,
    onDelete: (Wallet) -> Unit
) {
    var name by remember { mutableStateOf(person.name) }
    var balanceText by remember { mutableStateOf(person.balance.toString()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Person") },
            text = { Text("Are you sure you want to delete this person? This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete(person)
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    } else {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Edit Person") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Person Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = balanceText,
                        onValueChange = { balanceText = it },
                        label = { Text("Balance (DH)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val balance = balanceText.toDoubleOrNull() ?: 0.0
                        if (name.isNotBlank()) {
                            onConfirm(person.id, name.trim(), balance)
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { showDeleteConfirm = true }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonTransactionsBottomSheet(
    person: Wallet,
    transactions: List<com.ouailal.moneytrack.domain.model.Transaction>,
    onDismiss: () -> Unit,
    onDeleteTransaction: (com.ouailal.moneytrack.domain.model.Transaction) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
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
            Text(
                "Debt History with ${person.name}", 
                style = MaterialTheme.typography.headlineSmall, 
                fontWeight = FontWeight.Bold
            )

            if (transactions.isEmpty()) {
                Text(
                    "No specific debts found for this person. Their balance might have been edited manually.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(transactions, key = { it.id }) { transaction ->
                        DebtTransactionItem(
                            transaction = transaction,
                            personId = person.id,
                            onDelete = { onDeleteTransaction(transaction) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtTransactionItem(
    transaction: com.ouailal.moneytrack.domain.model.Transaction,
    personId: Long,
    onDelete: () -> Unit
) {
    // If fromWallet == personId, it means Person -> Liquid (I Borrowed from them, so they gave me money)
    // If toWallet == personId, it means Liquid -> Person (I Lent to them, so I gave them money)
    val isILentThemMoney = transaction.toWalletId == personId
    
    val title = if (isILentThemMoney) "I Lent Money" else "I Borrowed"
    val color = if (isILentThemMoney) IncomeGreen else ExpenseRed
    val icon = if (isILentThemMoney) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                if (!transaction.note.isNullOrBlank()) {
                    Text(transaction.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(transaction.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (transaction.dueDate != null) {
                    Text(
                        "Due: " + java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(transaction.dueDate)),
                        style = MaterialTheme.typography.labelSmall,
                        color = ExpenseRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Text(
                formatAmount(transaction.amount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            
            // Delete Action
            androidx.compose.material3.IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete, 
                    contentDescription = "Delete Debt",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
