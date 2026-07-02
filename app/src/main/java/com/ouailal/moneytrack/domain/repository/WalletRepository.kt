package com.ouailal.moneytrack.domain.repository

import com.ouailal.moneytrack.domain.model.Wallet
import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    fun getAllWallets(): Flow<List<Wallet>>
    fun getWalletById(id: Long): Flow<Wallet?>
    suspend fun getWalletByIdSync(id: Long): Wallet?
    fun getLiquidBalance(): Flow<Double>
    fun getPureBalance(): Flow<Double>
    suspend fun insertWallet(wallet: Wallet): Long
    suspend fun updateWallet(wallet: Wallet)
    suspend fun deleteWallet(wallet: Wallet)
    suspend fun updateBalance(walletId: Long, amount: Double)
}
