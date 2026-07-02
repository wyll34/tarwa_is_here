package com.ouailal.moneytrack.ui.analytics

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analytics") }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Time Range Selector
                val scrollState = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimeRange.values().forEach { range ->
                        FilterChip(
                            selected = uiState.selectedTimeRange == range,
                            onClick = { viewModel.setTimeRange(range) },
                            label = { Text(range.displayName) }
                        )
                    }
                }
                
                if (uiState.expensesByCategory.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                        Text("No expenses recorded in this period.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Total Summary
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SummaryCard(title = "Total Income", amount = uiState.totalIncome, color = Color(0xFF4CAF50))
                        SummaryCard(title = "Total Expense", amount = uiState.totalExpenses, color = Color(0xFFF44336))
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                "Expenses by Category",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            PieChart(
                                expenses = uiState.expensesByCategory,
                                totalAmount = uiState.totalExpenses,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                        
                        items(uiState.expensesByCategory) { expense ->
                            CategoryExpenseRow(expense)
                        }
                        
                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                "Spending Trend",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            TrendGraph(
                                dataPoints = uiState.trendDataPoints,
                                modifier = Modifier.fillMaxWidth().height(220.dp) // Taller to fit text labels
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrendGraph(dataPoints: List<DailyExpensePoint>, modifier: Modifier = Modifier) {
    if (dataPoints.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("Not enough data for chart", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val color = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gradientColors = listOf(color.copy(alpha = 0.3f), Color.Transparent)
    
    val textMeasurer = rememberTextMeasurer()
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "MA"))
    val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())

    Canvas(modifier = modifier.padding(top = 24.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)) {
        val path = androidx.compose.ui.graphics.Path()
        val width = size.width
        val height = size.height

        val maxAmount = dataPoints.maxOfOrNull { it.amount } ?: 0f
        val minAmount = 0f
        val range = maxAmount - minAmount
        val rangeToUse = if (range == 0f) 1f else range

        // Need at least 2 points for a line. If only 1, draw a straight line across
        val points = if (dataPoints.size == 1) {
            val y = height - ((dataPoints.first().amount - minAmount) / rangeToUse * height)
            listOf(Offset(0f, y), Offset(width, y))
        } else {
            val startTime = dataPoints.first().date
            val endTime = dataPoints.last().date
            val timeRange = endTime - startTime
            val timeRangeToUse = if (timeRange == 0L) 1L else timeRange

            dataPoints.map { point ->
                val x = ((point.date - startTime).toFloat() / timeRangeToUse.toFloat()) * width
                val y = height - ((point.amount - minAmount) / rangeToUse * height)
                Offset(x, y)
            }
        }

        path.moveTo(points.first().x, points.first().y)
        for (i in 0 until points.size - 1) {
            val p1 = points[i]
            val p2 = points[i + 1]
            val controlPoint1 = Offset((p1.x + p2.x) / 2, p1.y)
            val controlPoint2 = Offset((p1.x + p2.x) / 2, p2.y)
            path.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p2.x, p2.y)
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )

        val fillPath = androidx.compose.ui.graphics.Path().apply {
            addPath(path)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = androidx.compose.ui.graphics.Brush.verticalGradient(gradientColors)
        )
        
        // Draw points and labels
        points.forEachIndexed { index, point ->
            val actualIndex = if (dataPoints.size == 1) 0 else index
            
            // Draw dot on the line
            drawCircle(color = color, radius = 5.dp.toPx(), center = point)
            drawCircle(color = Color.White, radius = 3.dp.toPx(), center = point)
            
            // Format text
            val amountStr = currencyFormat.format(dataPoints[actualIndex].amount)
            val dateStr = dateFormat.format(Date(dataPoints[actualIndex].date))
            
            val textLayoutResult = textMeasurer.measure(
                text = "$amountStr\n$dateStr",
                style = TextStyle(
                    color = textColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            )
            
            val textX = point.x - (textLayoutResult.size.width / 2)
            var textY = point.y - textLayoutResult.size.height - 8.dp.toPx()
            
            // Prevent text from clipping out the top of the canvas
            if (textY < 0) {
                textY = point.y + 12.dp.toPx()
            }
            
            drawText(
                textLayoutResult = textLayoutResult,
                color = textColor,
                topLeft = Offset(textX, textY)
            )
        }
    }
}


@Composable
fun SummaryCard(title: String, amount: Double, color: Color) {
    ElevatedCard(
        modifier = Modifier.width(150.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            val format = NumberFormat.getCurrencyInstance(Locale("en", "MA"))
            Text(format.format(amount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun PieChart(
    expenses: List<CategoryExpense>,
    totalAmount: Double,
    modifier: Modifier = Modifier
) {
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(expenses) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1500, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        )
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sweepAngles = expenses.map { it.percentage * 360f }
            var startAngle = -90f
            val strokeWidth = 80f
            
            val radius = size.minDimension / 2 - strokeWidth
            
            // Draw background track
            drawCircle(
                color = Color.Gray.copy(alpha = 0.1f),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth)
            )
            
            // Draw thin outer layer for aesthetics
            drawCircle(
                color = Color.Gray.copy(alpha = 0.05f),
                radius = radius + strokeWidth * 0.8f,
                center = center,
                style = Stroke(width = 4f)
            )

            // Draw data arcs
            sweepAngles.forEachIndexed { index, sweepAngle ->
                val gap = if (sweepAngle > 2f) 2f else 0f
                val sweep = (sweepAngle - gap) * animationProgress.value
                
                if (sweep > 0) {
                    drawArc(
                        color = expenses[index].color,
                        startAngle = startAngle + gap/2,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2, radius * 2),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                startAngle += sweepAngle
            }
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Total Spent", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val format = NumberFormat.getCurrencyInstance(Locale("en", "MA"))
            Text(
                format.format(totalAmount * animationProgress.value), 
                style = MaterialTheme.typography.titleLarge, 
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CategoryExpenseRow(expense: CategoryExpense) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(expense.color, CircleShape)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(expense.categoryName, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        
        val format = NumberFormat.getCurrencyInstance(Locale("en", "MA"))
        Text(format.format(expense.amount), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(8.dp))
        Text("(${(expense.percentage * 100).toInt()}%)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
