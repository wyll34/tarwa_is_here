import sys

filepath = r'C:\Users\OUAILAL\Desktop\9rya\moneytrack\app\src\main\java\com\ouailal\moneytrack\ui\transactions\TransactionListScreen.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Add Type filter chips
search1 = '''        // ─── Category Filter Chips ──────────────────────'''
replace1 = '''        // ─── Type Filter Chips ──────────────────────────────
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

        // ─── Category Filter Chips ──────────────────────'''

content = content.replace(search1, replace1)

# 2. Update TransactionItem
search2 = '''    val icon = when (transaction.type) {
        TransactionType.INCOME -> Icons.Filled.ArrowDownward
        TransactionType.EXPENSE -> Icons.Filled.ArrowUpward
        TransactionType.TRANSFER -> Icons.Filled.SwapHoriz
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
                .size(44.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        }'''

replace2 = '''    val icon = if (transaction.type == TransactionType.TRANSFER) {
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
        }'''

content = content.replace(search2, replace2)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
