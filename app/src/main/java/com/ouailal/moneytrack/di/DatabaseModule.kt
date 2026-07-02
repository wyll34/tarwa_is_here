package com.ouailal.moneytrack.di

import android.content.Context
import androidx.room.Room
import com.ouailal.moneytrack.data.local.MoneyTrackDatabase
import com.ouailal.moneytrack.data.local.dao.CategoryDao

import com.ouailal.moneytrack.data.local.dao.TransactionDao
import com.ouailal.moneytrack.data.local.dao.WalletDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `recurring_transactions` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `type` TEXT NOT NULL,
                    `amount` REAL NOT NULL,
                    `currency` TEXT NOT NULL,
                    `fromWalletId` INTEGER,
                    `toWalletId` INTEGER,
                    `categoryId` INTEGER NOT NULL,
                    `note` TEXT,
                    `frequency` TEXT NOT NULL,
                    `nextExecutionTime` INTEGER NOT NULL,
                    `isActive` INTEGER NOT NULL
                )
            """.trimIndent())
        }
    }

    val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `transactions` ADD COLUMN `dueDate` INTEGER")
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MoneyTrackDatabase {
        return Room.databaseBuilder(
            context,
            MoneyTrackDatabase::class.java,
            MoneyTrackDatabase.DATABASE_NAME
        )
            .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideWalletDao(database: MoneyTrackDatabase): WalletDao =
        database.walletDao()

    @Provides
    fun provideTransactionDao(database: MoneyTrackDatabase): TransactionDao =
        database.transactionDao()

    @Provides
    fun provideCategoryDao(database: MoneyTrackDatabase): CategoryDao =
        database.categoryDao()

    @Provides
    fun provideRecurringTransactionDao(database: MoneyTrackDatabase): com.ouailal.moneytrack.data.local.dao.RecurringTransactionDao =
        database.recurringTransactionDao()
}
