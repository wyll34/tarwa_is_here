package com.ouailal.moneytrack.domain.repository

import kotlinx.coroutines.flow.Flow

data class UserPreferences(
    val theme: AppTheme = AppTheme.SYSTEM,
    val currency: String = "DH"
)

enum class AppTheme {
    LIGHT, DARK, SYSTEM
}

interface UserPreferencesRepository {
    val userPreferencesFlow: Flow<UserPreferences>
    suspend fun updateTheme(theme: AppTheme)
    suspend fun updateCurrency(currency: String)
}
