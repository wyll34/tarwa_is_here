import sys

filepath = r'C:\Users\OUAILAL\Desktop\9rya\moneytrack\app\src\main\java\com\ouailal\moneytrack\ui\analytics\AnalyticsScreen.kt'
with open(filepath, 'a', encoding='utf-8') as f:
    f.write('''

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
''')
