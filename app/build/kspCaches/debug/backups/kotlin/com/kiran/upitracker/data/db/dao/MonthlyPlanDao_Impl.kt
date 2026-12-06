package com.kiran.upitracker.`data`.db.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.kiran.upitracker.`data`.db.entity.CategoryEntity
import com.kiran.upitracker.`data`.db.entity.MonthlyAllocationEntity
import com.kiran.upitracker.`data`.db.entity.MonthlyBudgetEntity
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class MonthlyPlanDao_Impl(
  __db: RoomDatabase,
) : MonthlyPlanDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfMonthlyBudgetEntity: EntityInsertAdapter<MonthlyBudgetEntity>

  private val __insertAdapterOfMonthlyAllocationEntity: EntityInsertAdapter<MonthlyAllocationEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfMonthlyBudgetEntity = object : EntityInsertAdapter<MonthlyBudgetEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `monthly_budgets` (`monthKey`,`initialPaise`,`updatedAt`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MonthlyBudgetEntity) {
        statement.bindText(1, entity.monthKey)
        statement.bindLong(2, entity.initialPaise)
        statement.bindLong(3, entity.updatedAt)
      }
    }
    this.__insertAdapterOfMonthlyAllocationEntity = object : EntityInsertAdapter<MonthlyAllocationEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `monthly_allocations` (`id`,`monthKey`,`categoryId`,`allocatedPaise`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MonthlyAllocationEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.monthKey)
        statement.bindLong(3, entity.categoryId)
        statement.bindLong(4, entity.allocatedPaise)
      }
    }
  }

  public override suspend fun upsertBudget(budget: MonthlyBudgetEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfMonthlyBudgetEntity.insert(_connection, budget)
  }

  public override suspend fun insertAllocation(allocation: MonthlyAllocationEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfMonthlyAllocationEntity.insertAndReturnId(_connection, allocation)
    _result
  }

  public override fun observeBudget(monthKey: String): Flow<MonthlyBudgetEntity?> {
    val _sql: String = "SELECT * FROM monthly_budgets WHERE monthKey = ? LIMIT 1"
    return createFlow(__db, false, arrayOf("monthly_budgets")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, monthKey)
        val _columnIndexOfMonthKey: Int = getColumnIndexOrThrow(_stmt, "monthKey")
        val _columnIndexOfInitialPaise: Int = getColumnIndexOrThrow(_stmt, "initialPaise")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MonthlyBudgetEntity?
        if (_stmt.step()) {
          val _tmpMonthKey: String
          _tmpMonthKey = _stmt.getText(_columnIndexOfMonthKey)
          val _tmpInitialPaise: Long
          _tmpInitialPaise = _stmt.getLong(_columnIndexOfInitialPaise)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = MonthlyBudgetEntity(_tmpMonthKey,_tmpInitialPaise,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getBudget(monthKey: String): MonthlyBudgetEntity? {
    val _sql: String = "SELECT * FROM monthly_budgets WHERE monthKey = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, monthKey)
        val _columnIndexOfMonthKey: Int = getColumnIndexOrThrow(_stmt, "monthKey")
        val _columnIndexOfInitialPaise: Int = getColumnIndexOrThrow(_stmt, "initialPaise")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MonthlyBudgetEntity?
        if (_stmt.step()) {
          val _tmpMonthKey: String
          _tmpMonthKey = _stmt.getText(_columnIndexOfMonthKey)
          val _tmpInitialPaise: Long
          _tmpInitialPaise = _stmt.getLong(_columnIndexOfInitialPaise)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = MonthlyBudgetEntity(_tmpMonthKey,_tmpInitialPaise,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllocationsWithCategory(monthKey: String): Flow<List<MonthlyAllocationWithCategory>> {
    val _sql: String = """
        |
        |        SELECT a.*,
        |               c.id AS cat_id, c.name AS cat_name, c.iconKey AS cat_iconKey,
        |               c.colorKey AS cat_colorKey, c.isDefault AS cat_isDefault
        |        FROM monthly_allocations a
        |        INNER JOIN categories c ON a.categoryId = c.id
        |        WHERE a.monthKey = ?
        |        ORDER BY a.allocatedPaise DESC, a.id ASC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("monthly_allocations", "categories")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, monthKey)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMonthKey: Int = getColumnIndexOrThrow(_stmt, "monthKey")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfAllocatedPaise: Int = getColumnIndexOrThrow(_stmt, "allocatedPaise")
        val _columnIndexOfId_1: Int = getColumnIndexOrThrow(_stmt, "cat_id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "cat_name")
        val _columnIndexOfIconKey: Int = getColumnIndexOrThrow(_stmt, "cat_iconKey")
        val _columnIndexOfColorKey: Int = getColumnIndexOrThrow(_stmt, "cat_colorKey")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "cat_isDefault")
        val _result: MutableList<MonthlyAllocationWithCategory> = mutableListOf()
        while (_stmt.step()) {
          val _item: MonthlyAllocationWithCategory
          val _tmpAllocation: MonthlyAllocationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMonthKey: String
          _tmpMonthKey = _stmt.getText(_columnIndexOfMonthKey)
          val _tmpCategoryId: Long
          _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          val _tmpAllocatedPaise: Long
          _tmpAllocatedPaise = _stmt.getLong(_columnIndexOfAllocatedPaise)
          _tmpAllocation = MonthlyAllocationEntity(_tmpId,_tmpMonthKey,_tmpCategoryId,_tmpAllocatedPaise)
          val _tmpCategory: CategoryEntity
          val _tmpId_1: Long
          _tmpId_1 = _stmt.getLong(_columnIndexOfId_1)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIconKey: String
          _tmpIconKey = _stmt.getText(_columnIndexOfIconKey)
          val _tmpColorKey: String
          _tmpColorKey = _stmt.getText(_columnIndexOfColorKey)
          val _tmpIsDefault: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsDefault).toInt()
          _tmpIsDefault = _tmp != 0
          _tmpCategory = CategoryEntity(_tmpId_1,_tmpName,_tmpIconKey,_tmpColorKey,_tmpIsDefault)
          _item = MonthlyAllocationWithCategory(_tmpAllocation,_tmpCategory)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllocation(monthKey: String, categoryId: Long): MonthlyAllocationEntity? {
    val _sql: String = "SELECT * FROM monthly_allocations WHERE monthKey = ? AND categoryId = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, monthKey)
        _argIndex = 2
        _stmt.bindLong(_argIndex, categoryId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMonthKey: Int = getColumnIndexOrThrow(_stmt, "monthKey")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfAllocatedPaise: Int = getColumnIndexOrThrow(_stmt, "allocatedPaise")
        val _result: MonthlyAllocationEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMonthKey: String
          _tmpMonthKey = _stmt.getText(_columnIndexOfMonthKey)
          val _tmpCategoryId: Long
          _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          val _tmpAllocatedPaise: Long
          _tmpAllocatedPaise = _stmt.getLong(_columnIndexOfAllocatedPaise)
          _result = MonthlyAllocationEntity(_tmpId,_tmpMonthKey,_tmpCategoryId,_tmpAllocatedPaise)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteBudget(monthKey: String) {
    val _sql: String = "DELETE FROM monthly_budgets WHERE monthKey = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, monthKey)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateAllocationAmount(id: Long, allocatedPaise: Long) {
    val _sql: String = "UPDATE monthly_allocations SET allocatedPaise = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, allocatedPaise)
        _argIndex = 2
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllocation(monthKey: String, categoryId: Long) {
    val _sql: String = "DELETE FROM monthly_allocations WHERE monthKey = ? AND categoryId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, monthKey)
        _argIndex = 2
        _stmt.bindLong(_argIndex, categoryId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllocationsForMonth(monthKey: String) {
    val _sql: String = "DELETE FROM monthly_allocations WHERE monthKey = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, monthKey)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllAllocations() {
    val _sql: String = "DELETE FROM monthly_allocations"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllBudgets() {
    val _sql: String = "DELETE FROM monthly_budgets"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
