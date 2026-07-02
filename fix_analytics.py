import sys

filepath = r'C:\Users\OUAILAL\Desktop\9rya\moneytrack\app\src\main\java\com\ouailal\moneytrack\ui\analytics\AnalyticsScreen.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Update PieChart to DonutChart with total in center
search1 = '''@Composable
fun PieChart(
    expenses: List<CategoryExpense>,
    modifier: Modifier = Modifier
) {
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(expenses) {
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
    }

    Canvas(modifier = modifier) {
        val sweepAngles = expenses.map { it.percentage * 360f }
        var startAngle = -90f
        val strokeWidth = 100f
        
        val radius = size.minDimension / 2 - strokeWidth / 2
        
        sweepAngles.forEachIndexed { index, sweepAngle ->
            drawArc(
                color = expenses[index].color,
                startAngle = startAngle,
                sweepAngle = sweepAngle * animationProgress.value,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            startAngle += sweepAngle
        }
    }
}'''

replace1 = '''@Composable
fun PieChart(
    expenses: List<CategoryExpense>,
    totalAmount: Double,
    modifier: Modifier = Modifier
) {
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(expenses) {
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
                // Add a tiny gap between arcs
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
        
        // Inner Text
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
}'''

content = content.replace(search1, replace1)

# 2. Update PieChart call
search2 = '''                    PieChart(
                        expenses = uiState.expensesByCategory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(horizontal = 32.dp)
                    )'''
replace2 = '''                    PieChart(
                        expenses = uiState.expensesByCategory,
                        totalAmount = uiState.totalExpenses,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .padding(horizontal = 16.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Mock Trend Graph Title
                    Text(
                        "Monthly Trend (Forecast)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    MockTrendGraph(modifier = Modifier.fillMaxWidth().height(120.dp).padding(horizontal = 16.dp))
                    '''
content = content.replace(search2, replace2)

# 3. Add MockTrendGraph
mock_graph = '''

@Composable
fun MockTrendGraph(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val gradientColors = listOf(color.copy(alpha = 0.3f), Color.Transparent)
    
    Canvas(modifier = modifier) {
        val path = androidx.compose.ui.graphics.Path()
        val width = size.width
        val height = size.height
        
        // Mock data points
        val points = listOf(
            Offset(0f, height * 0.8f),
            Offset(width * 0.2f, height * 0.6f),
            Offset(width * 0.4f, height * 0.7f),
            Offset(width * 0.6f, height * 0.3f),
            Offset(width * 0.8f, height * 0.4f),
            Offset(width, height * 0.1f)
        )
        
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
        
        // Draw fill gradient
        path.lineTo(width, height)
        path.lineTo(0f, height)
        path.close()
        drawPath(
            path = path,
            brush = androidx.compose.ui.graphics.Brush.verticalGradient(gradientColors)
        )
    }
}
'''
if 'MockTrendGraph' not in content:
    content += mock_graph

# 4. Update CategoryExpenseRow to add percentage change mock
search3 = '''        Text("(${(expense.percentage * 100).toInt()}%)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}'''
replace3 = '''        Text("(${(expense.percentage * 100).toInt()}%)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    
    // Mock percentage change insight
    val change = (expense.amount.hashCode() % 30) - 10 // Mock a random change between -10 and +20
    val changeColor = if (change > 0) Color(0xFFF44336) else Color(0xFF4CAF50)
    val changeText = if (change > 0) "+$change% from last month" else "$change% from last month"
    
    Row(modifier = Modifier.padding(start = 32.dp, top = 4.dp)) {
        Text(changeText, style = MaterialTheme.typography.labelSmall, color = changeColor)
    }
}'''
content = content.replace(search3, replace3)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
