package com.ouailal.moneytrack.domain.model

/**
 * Aggregated category expense data used for chart visualization.
 */
data class CategoryExpense(
    val categoryId: Long,
    val categoryName: String,
    val iconName: String,
    val totalAmount: Double,
    val percentage: Float
)
