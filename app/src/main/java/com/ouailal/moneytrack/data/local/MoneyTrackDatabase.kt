package com.ouailal.moneytrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ouailal.moneytrack.data.local.converter.Converters
import com.ouailal.moneytrack.data.local.dao.CategoryDao

import com.ouailal.moneytrack.data.local.dao.TransactionDao
import com.ouailal.moneytrack.data.local.dao.WalletDao
import com.ouailal.moneytrack.data.local.entity.CategoryEntity

import com.ouailal.moneytrack.data.local.entity.RecurringTransactionEntity
import com.ouailal.moneytrack.data.local.entity.TransactionEntity
import com.ouailal.moneytrack.data.local.entity.WalletEntity

@Database(
    entities = [
        WalletEntity::class,
        TransactionEntity::class,
        CategoryEntity::class,
        RecurringTransactionEntity::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class MoneyTrackDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun recurringTransactionDao(): com.ouailal.moneytrack.data.local.dao.RecurringTransactionDao
    

    companion object {
        const val DATABASE_NAME = "moneytrack_db"
    }
}
