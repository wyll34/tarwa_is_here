package com.ouailal.moneytrack.ui.analytics

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ouailal.moneytrack.domain.model.TransactionType
import com.ouailal.moneytrack.domain.repository.CategoryRepository
import com.ouailal.moneytrack.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

enum class TimeRange(val displayName: String) {
    TODAY("Today"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    LAST_MONTH("Last Month"),
    THIS_YEAR("This Year"),
    ALL_TIME("All Time")
}

data class DailyExpensePoint(
    val date: Long,
    val amount: Float
)

data class CategoryExpense(
    val categoryName: String,
    val color: Color,
    val amount: Double,
    val percentage: Float
)

data class AnalyticsUiState(
    val isLoading: Boolean = true,
    val selectedTimeRange: TimeRange = TimeRange.THIS_MONTH,
    val expensesByCategory: List<CategoryExpense> = emptyList(),
    val trendDataPoints: List<DailyExpensePoint> = emptyList(),
    val totalExpenses: Double = 0.0,
    val totalIncome: Double = 0.0
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _selectedTimeRange = MutableStateFlow(TimeRange.THIS_MONTH)
    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    private val colors = listOf(
        Color(0xFFE57373), // Red
        Color(0xFF81C784), // Green
        Color(0xFF64B5F6), // Blue
        Color(0xFFFFD54F), // Yellow
        Color(0xFFBA68C8), // Purple
        Color(0xFF4DB6AC), // Teal
        Color(0xFFFF8A65), // Orange
        Color(0xFFA1887F), // Brown
        Color(0xFF90A4AE)  // Blue Grey
    )

    init {
        loadAnalytics()
    }

    fun setTimeRange(range: TimeRange) {
        _selectedTimeRange.value = range
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun loadAnalytics() {
        viewModelScope.launch {
            _selectedTimeRange
                .onEach { _uiState.update { state -> state.copy(isLoading = true, selectedTimeRange = it) } }
                .flatMapLatest { range ->
                    val (start, end) = getTimeRangeTimestamps(range)
                    combine(
                        transactionRepository.getTransactionsByDateRange(start, end),
                        categoryRepository.getAllCategories()
                    ) { transactions, categories ->
                        
                        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
                        val incomes = transactions.filter { it.type == TransactionType.INCOME }
                        
                        val totalExp = expenses.sumOf { it.amount }
                        val totalInc = incomes.sumOf { it.amount }
                        
                        // Group by category
                        val grouped = expenses.groupBy { it.categoryId }
                        val categoryExpenses = grouped.mapNotNull { (catId, txs) ->
                            val category = categories.find { it.id == catId }
                            if (category != null) {
                                val amount = txs.sumOf { it.amount }
                                val percentage = if (totalExp > 0) (amount / totalExp).toFloat() else 0f
                                val color = colors[(catId % colors.size).toInt()]
                                CategoryExpense(
                                    categoryName = category.name,
                                    color = color,
                                    amount = amount,
                                    percentage = percentage
                                )
                            } else null
                        }.sortedByDescending { it.amount }

                        // Generate trend data points
                        val trendDataPoints = if (expenses.isNotEmpty()) {
                            val groupedByDay = expenses.groupBy { tx ->
                                val cal = Calendar.getInstance()
                                cal.timeInMillis = tx.timestamp
                                cal.set(Calendar.HOUR_OF_DAY, 0)
                                cal.clear(Calendar.MINUTE)
                                cal.clear(Calendar.SECOND)
                                cal.clear(Calendar.MILLISECOND)
                                cal.timeInMillis
                            }
                            groupedByDay.map { (date, txs) ->
                                DailyExpensePoint(date, txs.sumOf { it.amount }.toFloat())
                            }.sortedBy { it.date }
                        } else {
                            emptyList()
                        }

                        AnalyticsUiState(
                            isLoading = false,
                            selectedTimeRange = range,
                            expensesByCategory = categoryExpenses,
                            trendDataPoints = trendDataPoints,
                            totalExpenses = totalExp,
                            totalIncome = totalInc
                        )
                    }
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    private fun getTimeRangeTimestamps(range: TimeRange): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        val end = System.currentTimeMillis()

        return when (range) {
            TimeRange.TODAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.clear(Calendar.MINUTE)
                calendar.clear(Calendar.SECOND)
                calendar.clear(Calendar.MILLISECOND)
                Pair(calendar.timeInMillis, System.currentTimeMillis())
            }
            TimeRange.THIS_WEEK -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.clear(Calendar.MINUTE)
                calendar.clear(Calendar.SECOND)
                calendar.clear(Calendar.MILLISECOND)
                Pair(calendar.timeInMillis, System.currentTimeMillis())
            }
            TimeRange.THIS_MONTH -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.clear(Calendar.MINUTE)
                calendar.clear(Calendar.SECOND)
                calendar.clear(Calendar.MILLISECOND)
                Pair(calendar.timeInMillis, System.currentTimeMillis())
            }
            TimeRange.LAST_MONTH -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.add(Calendar.MONTH, -1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.clear(Calendar.MINUTE)
                calendar.clear(Calendar.SECOND)
                calendar.clear(Calendar.MILLISECOND)
                val start = calendar.timeInMillis
                
                calendar.add(Calendar.MONTH, 1)
                calendar.add(Calendar.MILLISECOND, -1)
                val endOfLastMonth = calendar.timeInMillis
                Pair(start, endOfLastMonth)
            }
            TimeRange.THIS_YEAR -> {
                calendar.set(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.clear(Calendar.MINUTE)
                calendar.clear(Calendar.SECOND)
                calendar.clear(Calendar.MILLISECOND)
                Pair(calendar.timeInMillis, System.currentTimeMillis())
            }
            TimeRange.ALL_TIME -> {
                Pair(0L, System.currentTimeMillis())
            }
        }
    }
}
