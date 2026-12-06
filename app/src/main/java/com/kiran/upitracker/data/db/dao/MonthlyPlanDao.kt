package com.kiran.upitracker.data.db.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.MonthlyAllocationEntity
import com.kiran.upitracker.data.db.entity.MonthlyBudgetEntity
import kotlinx.coroutines.flow.Flow

data class MonthlyAllocationWithCategory(
    @Embedded val allocation: MonthlyAllocationEntity,
    @Embedded(prefix = "cat_") val category: CategoryEntity,
)

@Dao
interface MonthlyPlanDao {

    @Query("SELECT * FROM monthly_budgets WHERE monthKey = :monthKey LIMIT 1")
    fun observeBudget(monthKey: String): Flow<MonthlyBudgetEntity?>

    @Query("SELECT * FROM monthly_budgets WHERE monthKey = :monthKey LIMIT 1")
    suspend fun getBudget(monthKey: String): MonthlyBudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: MonthlyBudgetEntity)

    @Query("DELETE FROM monthly_budgets WHERE monthKey = :monthKey")
    suspend fun deleteBudget(monthKey: String)

    @Query(
        """
        SELECT a.*,
               c.id AS cat_id, c.name AS cat_name, c.iconKey AS cat_iconKey,
               c.colorKey AS cat_colorKey, c.isDefault AS cat_isDefault
        FROM monthly_allocations a
        INNER JOIN categories c ON a.categoryId = c.id
        WHERE a.monthKey = :monthKey
        ORDER BY a.allocatedPaise DESC, a.id ASC
        """
    )
    fun observeAllocationsWithCategory(monthKey: String): Flow<List<MonthlyAllocationWithCategory>>

    @Query("SELECT * FROM monthly_allocations WHERE monthKey = :monthKey AND categoryId = :categoryId LIMIT 1")
    suspend fun getAllocation(monthKey: String, categoryId: Long): MonthlyAllocationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllocation(allocation: MonthlyAllocationEntity): Long

    @Query("UPDATE monthly_allocations SET allocatedPaise = :allocatedPaise WHERE id = :id")
    suspend fun updateAllocationAmount(id: Long, allocatedPaise: Long)

    @Query("DELETE FROM monthly_allocations WHERE monthKey = :monthKey AND categoryId = :categoryId")
    suspend fun deleteAllocation(monthKey: String, categoryId: Long)

    @Query("DELETE FROM monthly_allocations WHERE monthKey = :monthKey")
    suspend fun deleteAllocationsForMonth(monthKey: String)

    @Query("DELETE FROM monthly_allocations")
    suspend fun deleteAllAllocations()

    @Query("DELETE FROM monthly_budgets")
    suspend fun deleteAllBudgets()
}
