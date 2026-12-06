package com.kiran.upitracker.data.db.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

data class DailyTotalRow(
    val day: String,
    val totalPaise: Long,
    val count: Int,
)

data class CategoryBreakdownRow(
    val categoryId: Long?,
    val totalPaise: Long,
    val count: Int,
)

data class TopPayeeRow(
    val payee: String,
    val totalPaise: Long,
    val count: Int,
)

data class TransactionWithCategory(
    @Embedded val transaction: TransactionEntity,
    @Embedded(prefix = "cat_") val category: CategoryEntity?,
)

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(transactions: List<TransactionEntity>): List<Long>

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE id = :id")
    fun observeById(id: Long): Flow<TransactionEntity?>

    @Query(
        """
        SELECT t.*,
               c.id AS cat_id, c.name AS cat_name, c.iconKey AS cat_iconKey,
               c.colorKey AS cat_colorKey, c.isDefault AS cat_isDefault
        FROM transactions t
        LEFT JOIN categories c ON t.categoryId = c.id
        WHERE t.id = :id
        """
    )
    fun observeWithCategoryById(id: Long): Flow<TransactionWithCategory?>

    @Query("SELECT EXISTS(SELECT 1 FROM transactions WHERE upiRef = :upiRef)")
    suspend fun existsByUpiRef(upiRef: String): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM transactions WHERE dedupeKey = :dedupeKey)")
    suspend fun existsByDedupeKey(dedupeKey: String): Boolean

    @Query(
        """
        SELECT t.*,
               c.id AS cat_id, c.name AS cat_name, c.iconKey AS cat_iconKey,
               c.colorKey AS cat_colorKey, c.isDefault AS cat_isDefault
        FROM transactions t
        LEFT JOIN categories c ON t.categoryId = c.id
        WHERE t.occurredAt BETWEEN :fromMs AND :toMs
        ORDER BY t.occurredAt DESC, t.id DESC
        """
    )
    fun observeInRange(fromMs: Long, toMs: Long): Flow<List<TransactionWithCategory>>

    @Query(
        """
        SELECT t.*,
               c.id AS cat_id, c.name AS cat_name, c.iconKey AS cat_iconKey,
               c.colorKey AS cat_colorKey, c.isDefault AS cat_isDefault
        FROM transactions t
        LEFT JOIN categories c ON t.categoryId = c.id
        ORDER BY t.occurredAt DESC, t.id DESC
        """
    )
    fun observeAll(): Flow<List<TransactionWithCategory>>

    @Query("SELECT * FROM transactions ORDER BY occurredAt DESC, id DESC")
    suspend fun getAllSnapshot(): List<TransactionEntity>

    @Query(
        """
        SELECT strftime('%Y-%m-%d', occurredAt / 1000, 'unixepoch', 'localtime') AS day,
               SUM(amountPaise) AS totalPaise,
               COUNT(*) AS count
        FROM transactions
        WHERE direction = 'DEBIT' AND occurredAt BETWEEN :fromMs AND :toMs
        GROUP BY day
        ORDER BY day
        """
    )
    fun observeDailyTotals(fromMs: Long, toMs: Long): Flow<List<DailyTotalRow>>

    @Query(
        """
        SELECT strftime('%Y-%m-%d', occurredAt / 1000, 'unixepoch', 'localtime') AS day,
               SUM(amountPaise) AS totalPaise,
               COUNT(*) AS count
        FROM transactions
        WHERE direction = 'DEBIT' AND occurredAt BETWEEN :fromMs AND :toMs
        GROUP BY day
        ORDER BY day
        """
    )
    suspend fun getDailyTotals(fromMs: Long, toMs: Long): List<DailyTotalRow>

    @Query(
        """
        SELECT categoryId, SUM(amountPaise) AS totalPaise, COUNT(*) AS count
        FROM transactions
        WHERE direction = 'DEBIT' AND occurredAt BETWEEN :fromMs AND :toMs
        GROUP BY categoryId
        ORDER BY totalPaise DESC
        """
    )
    fun observeCategoryBreakdown(fromMs: Long, toMs: Long): Flow<List<CategoryBreakdownRow>>

    @Query(
        """
        SELECT COALESCE(payeeName, payeeVpa, 'Unknown') AS payee,
               SUM(amountPaise) AS totalPaise,
               COUNT(*) AS count
        FROM transactions
        WHERE direction = 'DEBIT' AND occurredAt BETWEEN :fromMs AND :toMs
        GROUP BY payee
        ORDER BY totalPaise DESC
        LIMIT :limit
        """
    )
    fun observeTopPayees(fromMs: Long, toMs: Long, limit: Int): Flow<List<TopPayeeRow>>

    @Query(
        """
        SELECT COALESCE(SUM(amountPaise), 0)
        FROM transactions
        WHERE direction = 'DEBIT' AND occurredAt BETWEEN :fromMs AND :toMs
        """
    )
    fun observeDebitSum(fromMs: Long, toMs: Long): Flow<Long>

    @Query(
        """
        SELECT MIN(occurredAt)
        FROM transactions
        WHERE direction = 'DEBIT'
        """
    )
    fun observeEarliestDebitTime(): Flow<Long?>

    @Query(
        """
        SELECT * FROM transactions
        WHERE direction = 'DEBIT'
          AND amountPaise = :amountPaise
          AND occurredAt BETWEEN :fromMs AND :toMs
          AND (payeeName IS NULL OR payeeName = '')
        ORDER BY ABS(occurredAt - :targetMs) ASC
        LIMIT 1
        """
    )
    suspend fun findCandidateForEnrichment(
        amountPaise: Long,
        fromMs: Long,
        toMs: Long,
        targetMs: Long,
    ): TransactionEntity?

    @Query(
        """
        SELECT t.*,
               c.id AS cat_id, c.name AS cat_name, c.iconKey AS cat_iconKey,
               c.colorKey AS cat_colorKey, c.isDefault AS cat_isDefault
        FROM transactions t
        LEFT JOIN categories c ON t.categoryId = c.id
        WHERE t.direction = 'DEBIT' AND t.userEdited = 0
        ORDER BY t.occurredAt DESC, t.id DESC
        LIMIT :limit
        """
    )
    fun observeUntaggedDebits(limit: Int = 10): Flow<List<TransactionWithCategory>>

    @Query("UPDATE transactions SET categoryId = :categoryId, userEdited = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateCategory(id: Long, categoryId: Long?, updatedAt: Long)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}
