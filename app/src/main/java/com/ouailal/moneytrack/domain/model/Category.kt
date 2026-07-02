package com.ouailal.moneytrack.domain.model

/**
 * Represents a transaction category (e.g., Food, Transport, Salary).
 */
data class Category(
    val id: Long = 0,
    val name: String,
    val iconName: String,
    val isDefault: Boolean = false
)
