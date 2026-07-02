package com.ouailal.moneytrack.data.repository

import com.ouailal.moneytrack.data.local.dao.WalletDao
import com.ouailal.moneytrack.data.local.mapper.toDomain
import com.ouailal.moneytrack.data.local.mapper.toEntity
import com.ouailal.moneytrack.domain.model.Wallet
import com.ouailal.moneytrack.domain.repository.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletRepositoryImpl @Inject constructor(
    private val walletDao: WalletDao
) : WalletRepository {

    override fun getAllWallets(): Flow<List<Wallet>> =
        walletDao.getAllWallets().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getWalletById(id: Long): Flow<Wallet?> =
        walletDao.getWalletById(id).map { it?.toDomain() }

    override suspend fun getWalletByIdSync(id: Long): Wallet? =
        walletDao.getWalletByIdSync(id)?.toDomain()

    override fun getLiquidBalance(): Flow<Double> =
        walletDao.getLiquidBalance()

    override fun getPureBalance(): Flow<Double> =
        walletDao.getPureBalance()

    override suspend fun insertWallet(wallet: Wallet): Long =
        walletDao.insert(wallet.toEntity())

    override suspend fun updateWallet(wallet: Wallet) =
        walletDao.update(wallet.toEntity())

    override suspend fun deleteWallet(wallet: Wallet) =
        walletDao.delete(wallet.toEntity())

    override suspend fun updateBalance(walletId: Long, amount: Double) =
        walletDao.updateBalance(walletId, amount)
}
