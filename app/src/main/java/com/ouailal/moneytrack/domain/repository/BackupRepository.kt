package com.ouailal.moneytrack.domain.repository

interface BackupRepository {
    suspend fun exportData(): String
    suspend fun importData(jsonString: String)
}
