import sys

filepath = r'C:\Users\OUAILAL\Desktop\9rya\moneytrack\app\src\main\java\com\ouailal\moneytrack\ui\debts\DebtListScreen.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Update Title and Summary Cards
search1 = '''            // Header
            Text(
                "People & Debts (سلف)",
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
                    modifier = Modifier.weight(1f)
                )
                DebtSummaryCard(
                    label = "Total I Own Them",
                    amount = uiState.totalTheyOwe,
                    color = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )
            }'''

replace1 = '''            // Header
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
                    label = "Total They Owe Me",
                    amount = uiState.totalTheyOwe,
                    color = IncomeGreen,
                    icon = Icons.Filled.ArrowDownward,
                    modifier = Modifier.weight(1f)
                )
                DebtSummaryCard(
                    label = "Total I Owe Them",
                    amount = uiState.totalIOwe,
                    color = ExpenseRed,
                    icon = Icons.Filled.ArrowUpward,
                    modifier = Modifier.weight(1f)
                )
            }'''

content = content.replace(search1, replace1)

# 2. Update DebtSummaryCard signature and layout
search2 = '''@Composable
private fun DebtSummaryCard(
    label: String,
    amount: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = color)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                formatAmount(amount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}'''

replace2 = '''@Composable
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
}'''

content = content.replace(search2, replace2)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
