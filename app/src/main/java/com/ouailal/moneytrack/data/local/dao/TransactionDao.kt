package com.ouailal.moneytrack.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ouailal.moneytrack.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

data class CategoryExpenseDto(
    val categoryId: Long,
    val categoryName: String,
    val iconName: String,
    val totalAmount: Double
)

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    fun getTransactionById(id: Long): Flow<TransactionEntity?>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionByIdSync(id: Long): TransactionEntity?

    @Query("""
        SELECT * FROM transactions 
        WHERE timestamp BETWEEN :startTime AND :endTime 
        ORDER BY timestamp DESC
    """)
    fun getTransactionsByDateRange(startTime: Long, endTime: Long): Flow<List<TransactionEntity>>

    @Query("""
        SELECT c.id as categoryId, c.name as categoryName, c.iconName as iconName, 
               COALESCE(SUM(t.amount), 0.0) as totalAmount
        FROM categories c
        LEFT JOIN transactions t ON t.categoryId = c.id 
            AND t.type = 'EXPENSE' 
            AND t.timestamp BETWEEN :startTime AND :endTime
        GROUP BY c.id
        HAVING totalAmount > 0
        ORDER BY totalAmount DESC
    """)
    fun getExpensesByCategory(startTime: Long, endTime: Long): Flow<List<CategoryExpenseDto>>

    @Query("""
        SELECT COALESCE(SUM(amount), 0.0) FROM transactions 
        WHERE type = 'INCOME' AND timestamp BETWEEN :startTime AND :endTime
    """)
    fun getTotalIncome(startTime: Long, endTime: Long): Flow<Double>

    @Query("""
        SELECT COALESCE(SUM(amount), 0.0) FROM transactions 
        WHERE type = 'EXPENSE' AND timestamp BETWEEN :startTime AND :endTime
    """)
    fun getTotalExpense(startTime: Long, endTime: Long): Flow<Double>

    @Query("""
        SELECT * FROM transactions 
        WHERE (note LIKE '%' || :query || '%') 
        ORDER BY timestamp DESC
    """)
    fun searchTransactions(query: String): Flow<List<TransactionEntity>>
}
