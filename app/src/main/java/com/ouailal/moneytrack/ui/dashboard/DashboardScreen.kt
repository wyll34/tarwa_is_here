package com.ouailal.moneytrack.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedCard
import com.ouailal.moneytrack.ui.components.GlassmorphismCard
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ouailal.moneytrack.domain.model.Category
import com.ouailal.moneytrack.domain.model.CategoryExpense

import com.ouailal.moneytrack.domain.model.TransactionType
import com.ouailal.moneytrack.domain.model.Wallet
import com.ouailal.moneytrack.domain.model.WalletType
import com.ouailal.moneytrack.ui.components.EmptyStateView
import com.ouailal.moneytrack.ui.components.ShimmerLoadingList
import com.ouailal.moneytrack.ui.components.displayName
import com.ouailal.moneytrack.ui.components.formatAmount
import com.ouailal.moneytrack.ui.components.getIconForName
import com.ouailal.moneytrack.ui.components.getWalletIcon
import com.ouailal.moneytrack.ui.theme.ChartColors
import com.ouailal.moneytrack.ui.theme.ExpenseRed
import com.ouailal.moneytrack.ui.theme.GradientEnd
import com.ouailal.moneytrack.ui.theme.GradientStart
import com.ouailal.moneytrack.ui.theme.IncomeGreen
import com.ouailal.moneytrack.ui.theme.TransferBlue
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onShowSnackbar: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        ShimmerLoadingList()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ─── Net Worth Card ─────────────────────────────
        item {
            NetWorthCard(
                availableBalance = uiState.availableBalance,
                pureBalance = uiState.pureBalance,
                balancedWallet = uiState.balancedWallet,
                monthlyIncome = uiState.monthlyIncome,
                monthlyExpense = uiState.monthlyExpenseTotal
            )
        }

        // ─── Wallet Carousel ────────────────────────────
        item {
            WalletCarousel(
                wallets = uiState.wallets,
                onAddWallet = { viewModel.showAddWalletDialog() },
                onEditWallet = { wallet -> viewModel.showEditWalletDialog(wallet) }
            )
        }

        // ─── Upcoming Subscriptions ─────────────────────
        if (uiState.upcomingSubscriptions.isNotEmpty()) {
            item {
                SubscriptionsOverviewCard(
                    subscriptions = uiState.upcomingSubscriptions
                )
            }
        }

        // ─── Quick Actions ──────────────────────────────
        item {
            QuickActionsBar(
                onAddIncome = { viewModel.showAddTransactionSheet("income") },
                onAddExpense = { viewModel.showAddTransactionSheet("expense") },
                onTransfer = { viewModel.showAddTransactionSheet("transfer") }
            )
        }

        // ─── Monthly Analytics ──────────────────────────
        item {
            if (uiState.monthlyExpenses.isNotEmpty()) {
                MonthlyAnalyticsCard(
                    expenses = uiState.monthlyExpenses,
                    totalExpense = uiState.monthlyExpenseTotal
                )
            }
        }

        // ─── Income vs Expense Summary ──────────────────
        item {
            IncomeExpenseSummary(
                income = uiState.monthlyIncome,
                expense = uiState.monthlyExpenseTotal
            )
        }
    }

    // ─── Dialogs & Bottom Sheets ────────────────────────
    if (uiState.showAddWalletDialog) {
        AddWalletDialog(
            onDismiss = { viewModel.hideAddWalletDialog() },
            onConfirm = { name, type, balance ->
                viewModel.addWallet(name, type, balance)
                onShowSnackbar("Wallet '$name' created")
            }
        )
    }

    if (uiState.showEditWalletDialog && uiState.walletToEdit != null) {
        EditWalletDialog(
            wallet = uiState.walletToEdit!!,
            onDismiss = { viewModel.hideEditWalletDialog() },
            onConfirm = { id, name, type, balance ->
                viewModel.updateWallet(id, name, type, balance)
                onShowSnackbar("Wallet '$name' updated")
            },
            onDelete = { wallet ->
                viewModel.deleteWallet(wallet)
                onShowSnackbar("Wallet '${wallet.name}' deleted")
            }
        )
    }

    if (uiState.showAddTransactionSheet) {
        AddTransactionSheet(
            transactionType = uiState.transactionTypeToAdd ?: "expense",
            wallets = uiState.wallets,
            categories = categories,
            onDismiss = { viewModel.hideAddTransactionSheet() },
            onConfirm = { type, amount, fromId, toId, catId, note ->
                viewModel.addTransaction(type, amount, fromId, toId, catId, note)
                onShowSnackbar("Transaction added")
            }
        )
    }
}

// ─── Net Worth Card ─────────────────────────────────────────────────────────

@Composable
private fun NetWorthCard(
    availableBalance: Double,
    pureBalance: Double,
    balancedWallet: Double,
    monthlyIncome: Double,
    monthlyExpense: Double
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(100); visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { -it / 2 }
    ) {
        GlassmorphismCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            gradientColors = listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Background subtle circles for credit card effect
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        radius = size.width * 0.4f,
                        center = androidx.compose.ui.geometry.Offset(size.width, 0f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        radius = size.width * 0.2f,
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height)
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Available Balance",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        // Chip icon
                        Icon(
                            androidx.compose.material.icons.Icons.Filled.AccountBalanceWallet,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    com.ouailal.moneytrack.ui.components.AnimatedCounter(
                        count = availableBalance,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Pure Net Worth: ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        com.ouailal.moneytrack.ui.components.AnimatedCounter(
                            count = pureBalance,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Balanced Wallet: ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        com.ouailal.moneytrack.ui.components.AnimatedCounter(
                            count = balancedWallet,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MiniStatCard(
                            icon = Icons.Filled.TrendingUp,
                            label = "Income",
                            amount = formatAmount(monthlyIncome),
                            tint = Color(0xFF69F0AE)
                        )
                        MiniStatCard(
                            icon = Icons.Filled.TrendingDown,
                            label = "Expenses",
                            amount = formatAmount(monthlyExpense),
                            tint = Color(0xFFFF8A80)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatCard(
    icon: ImageVector,
    label: String,
    amount: String,
    tint: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
            Text(amount, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ─── Wallet Carousel ────────────────────────────────────────────────────────

@Composable
private fun WalletCarousel(
    wallets: List<Wallet>,
    onAddWallet: () -> Unit,
    onEditWallet: (Wallet) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("My Wallets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = onAddWallet) {
                Icon(Icons.Filled.Add, contentDescription = "Add Wallet", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }

    if (wallets.isEmpty()) {
        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            onClick = onAddWallet,
            colors = CardDefaults.outlinedCardColors(
                containerColor = Color.Transparent
            ),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Add your first wallet",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    } else {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(wallets, key = { it.id }) { wallet ->
                WalletCarouselCard(wallet = wallet, onClick = { onEditWallet(wallet) })
            }
        }
    }
}

@Composable
private fun WalletCarouselCard(wallet: Wallet, onClick: () -> Unit) {
    val cardColors = when (wallet.type) {
        WalletType.CASH -> listOf(Color(0xFF004D40), Color(0xFF00695C))
        WalletType.BANK_ACCOUNT -> listOf(Color(0xFF0D47A1), Color(0xFF1565C0))
        WalletType.CREDIT_CARD -> listOf(Color(0xFF4A148C), Color(0xFF6A1B9A))
        WalletType.PERSON -> listOf(Color(0xFF37474F), Color(0xFF455A64))
    }

    ElevatedCard(
        modifier = Modifier
            .width(220.dp)
            .height(130.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(cardColors))
        ) {
            // Draw background mesh/texture
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.05f),
                    radius = size.width * 0.5f,
                    center = androidx.compose.ui.geometry.Offset(size.width, 0f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.05f),
                    radius = size.width * 0.3f,
                    center = androidx.compose.ui.geometry.Offset(0f, size.height)
                )
            }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = wallet.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        getWalletIcon(wallet.type),
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                // Emulated NFC/Chip area
                Box(
                    modifier = Modifier
                        .size(width = 32.dp, height = 22.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFD4AF37).copy(alpha = 0.8f)) // Gold color
                        .padding(horizontal = 4.dp)
                ) {
                    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                        drawLine(
                            color = Color.Black.copy(alpha = 0.3f),
                            start = androidx.compose.ui.geometry.Offset(0f, size.height * 0.5f),
                            end = androidx.compose.ui.geometry.Offset(size.width * 0.3f, size.height * 0.5f),
                            strokeWidth = 2f
                        )
                    }
                }

                Column {
                    Text(
                        wallet.type.displayName(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        formatAmount(wallet.balance),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = com.ouailal.moneytrack.ui.theme.PlayfairDisplayFamily
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

// ─── Upcoming Subscriptions ─────────────────────────────────────────────────

@Composable
private fun SubscriptionsOverviewCard(
    subscriptions: List<com.ouailal.moneytrack.data.local.entity.RecurringTransactionEntity>
) {
    val topSubs = subscriptions.take(3)
    
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Upcoming Subscriptions",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    Icons.Filled.Autorenew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            // Mini-timeline
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                topSubs.forEach { sub ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = formatAmount(sub.amount),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = sub.note ?: "Bill",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ─── Quick Actions ──────────────────────────────────────────────────────────

@Composable
private fun QuickActionsBar(
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onTransfer: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HubActionItem(
                icon = Icons.Filled.ArrowDownward,
                label = "Income",
                color = IncomeGreen,
                onClick = onAddIncome
            )
            HorizontalDivider(
                modifier = Modifier
                    .height(40.dp)
                    .width(1.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            )
            HubActionItem(
                icon = Icons.Filled.ArrowUpward,
                label = "Expense",
                color = ExpenseRed,
                onClick = onAddExpense
            )
            HorizontalDivider(
                modifier = Modifier
                    .height(40.dp)
                    .width(1.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            )
            HubActionItem(
                icon = Icons.Filled.SwapHoriz,
                label = "Transfer",
                color = TransferBlue,
                onClick = onTransfer
            )
        }
    }
}

@Composable
private fun HubActionItem(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}

// ─── Monthly Analytics ──────────────────────────────────────────────────────

@Composable
private fun MonthlyAnalyticsCard(
    expenses: List<CategoryExpense>,
    totalExpense: Double
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "Monthly Expenses",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (expenses.isNotEmpty()) {
                val pieChartData = expenses.mapIndexed { index, expense ->
                    com.ouailal.moneytrack.ui.components.PieChartData(
                        value = expense.totalAmount.toFloat(),
                        color = ChartColors[index % ChartColors.size],
                        label = expense.categoryName
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    com.ouailal.moneytrack.ui.components.DonutPieChart(
                        data = pieChartData,
                        modifier = Modifier.size(160.dp) // Adjust size as needed
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }

            expenses.forEachIndexed { index, expense ->
                val color = ChartColors[index % ChartColors.size]
                CategoryExpenseItem(
                    expense = expense,
                    color = color,
                    totalExpense = totalExpense
                )
                if (index < expenses.size - 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun CategoryExpenseItem(
    expense: CategoryExpense,
    color: Color,
    totalExpense: Double
) {
    val progress by animateFloatAsState(
        targetValue = if (totalExpense > 0) (expense.totalAmount / totalExpense).toFloat() else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "progress"
    )

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        getIconForName(expense.iconName),
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    expense.categoryName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                formatAmount(expense.totalAmount),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )
    }
}

// ─── Income vs Expense Summary ──────────────────────────────────────────────

@Composable
private fun IncomeExpenseSummary(income: Double, expense: Double) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("This Month", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryItem(
                    label = "Income",
                    amount = formatAmount(income),
                    color = IncomeGreen,
                    icon = Icons.Filled.TrendingUp
                )
                SummaryItem(
                    label = "Expenses",
                    amount = formatAmount(expense),
                    color = ExpenseRed,
                    icon = Icons.Filled.TrendingDown
                )
                SummaryItem(
                    label = "Balance",
                    amount = formatAmount(income - expense),
                    color = if (income >= expense) IncomeGreen else ExpenseRed,
                    icon = Icons.Filled.AccountBalanceWallet
                )
            }
        }
    }
}

@Composable
private fun SummaryItem(
    label: String,
    amount: String,
    color: Color,
    icon: ImageVector
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        Text(amount, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

// ─── Add Wallet Dialog ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddWalletDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, WalletType, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(WalletType.CASH) }
    var balanceText by remember { mutableStateOf("0") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Wallet") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Wallet Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedType.displayName(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        WalletType.entries.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.displayName()) },
                                onClick = {
                                    selectedType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = balanceText,
                    onValueChange = { balanceText = it },
                    label = { Text("Initial Balance (DH)") },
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
                        onConfirm(name.trim(), selectedType, balance)
                    }
                }
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditWalletDialog(
    wallet: Wallet,
    onDismiss: () -> Unit,
    onConfirm: (Long, String, WalletType, Double) -> Unit,
    onDelete: (Wallet) -> Unit
) {
    var name by remember { mutableStateOf(wallet.name) }
    var selectedType by remember { mutableStateOf(wallet.type) }
    var balanceText by remember { mutableStateOf(wallet.balance.toString()) }
    var expanded by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Wallet") },
            text = { Text("Are you sure you want to delete this wallet? This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete(wallet)
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Edit Wallet") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Wallet Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedType.displayName(),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            WalletType.entries.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type.displayName()) },
                                    onClick = {
                                        selectedType = type
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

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
                            onConfirm(wallet.id, name.trim(), selectedType, balance)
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

// ─── Add Transaction Bottom Sheet ───────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTransactionSheet(
    transactionType: String,
    wallets: List<Wallet>,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onConfirm: (TransactionType, Double, Long?, Long?, Long, String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedFromWalletId by remember { mutableLongStateOf(wallets.firstOrNull()?.id ?: 0L) }
    var selectedToWalletId by remember { mutableLongStateOf(wallets.getOrNull(1)?.id ?: wallets.firstOrNull()?.id ?: 0L) }
    var selectedCategoryId by remember { mutableLongStateOf(categories.firstOrNull()?.id ?: 0L) }
    var walletExpanded by remember { mutableStateOf(false) }
    var toWalletExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val type = when (transactionType) {
        "income" -> TransactionType.INCOME
        "transfer" -> TransactionType.TRANSFER
        else -> TransactionType.EXPENSE
    }

    val title = when (type) {
        TransactionType.INCOME -> "Add Income"
        TransactionType.EXPENSE -> "Add Expense"
        TransactionType.TRANSFER -> "Transfer Between Wallets"
    }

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
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Amount (DH)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (type == TransactionType.EXPENSE || type == TransactionType.TRANSFER) {
                // From Wallet
                ExposedDropdownMenuBox(
                    expanded = walletExpanded,
                    onExpandedChange = { walletExpanded = !walletExpanded }
                ) {
                    OutlinedTextField(
                        value = wallets.find { it.id == selectedFromWalletId }?.name ?: "Select Wallet",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("From Wallet") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = walletExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = walletExpanded, onDismissRequest = { walletExpanded = false }) {
                        wallets.forEach { wallet ->
                            DropdownMenuItem(
                                text = { Text("${wallet.name} (${formatAmount(wallet.balance)})") },
                                onClick = {
                                    selectedFromWalletId = wallet.id
                                    walletExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (type == TransactionType.INCOME || type == TransactionType.TRANSFER) {
                // To Wallet
                ExposedDropdownMenuBox(
                    expanded = toWalletExpanded,
                    onExpandedChange = { toWalletExpanded = !toWalletExpanded }
                ) {
                    OutlinedTextField(
                        value = wallets.find { it.id == selectedToWalletId }?.name ?: "Select Wallet",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("To Wallet") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = toWalletExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = toWalletExpanded, onDismissRequest = { toWalletExpanded = false }) {
                        wallets.forEach { wallet ->
                            DropdownMenuItem(
                                text = { Text("${wallet.name} (${formatAmount(wallet.balance)})") },
                                onClick = {
                                    selectedToWalletId = wallet.id
                                    toWalletExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Category
            if (type != TransactionType.TRANSFER) {
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = categories.find { it.id == selectedCategoryId }?.name ?: "Select Category",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            getIconForName(category.iconName),
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(category.name)
                                    }
                                },
                                onClick = {
                                    selectedCategoryId = category.id
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = {
                        val amount = amountText.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            val transferCategoryId = if (type == TransactionType.TRANSFER) {
                                categories.find { it.name == "Transfer" }?.id ?: selectedCategoryId
                            } else selectedCategoryId

                            onConfirm(
                                type,
                                amount,
                                if (type != TransactionType.INCOME) selectedFromWalletId else null,
                                if (type != TransactionType.EXPENSE) selectedToWalletId else null,
                                transferCategoryId,
                                note.ifBlank { null }
                            )
                        }
                    }
                ) { Text("Save") }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

