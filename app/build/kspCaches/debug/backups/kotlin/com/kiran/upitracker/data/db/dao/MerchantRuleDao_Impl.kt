package com.kiran.upitracker.`data`.db.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.kiran.upitracker.`data`.db.entity.MerchantRuleEntity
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
public class MerchantRuleDao_Impl(
  __db: RoomDatabase,
) : MerchantRuleDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfMerchantRuleEntity: EntityInsertAdapter<MerchantRuleEntity>

  private val __insertAdapterOfMerchantRuleEntity_1: EntityInsertAdapter<MerchantRuleEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfMerchantRuleEntity = object : EntityInsertAdapter<MerchantRuleEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `merchant_rules` (`id`,`pattern`,`categoryId`,`priority`,`isUserRule`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MerchantRuleEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.pattern)
        statement.bindLong(3, entity.categoryId)
        statement.bindLong(4, entity.priority.toLong())
        val _tmp: Int = if (entity.isUserRule) 1 else 0
        statement.bindLong(5, _tmp.toLong())
      }
    }
    this.__insertAdapterOfMerchantRuleEntity_1 = object : EntityInsertAdapter<MerchantRuleEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `merchant_rules` (`id`,`pattern`,`categoryId`,`priority`,`isUserRule`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MerchantRuleEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.pattern)
        statement.bindLong(3, entity.categoryId)
        statement.bindLong(4, entity.priority.toLong())
        val _tmp: Int = if (entity.isUserRule) 1 else 0
        statement.bindLong(5, _tmp.toLong())
      }
    }
  }

  public override suspend fun upsert(rule: MerchantRuleEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfMerchantRuleEntity.insertAndReturnId(_connection, rule)
    _result
  }

  public override suspend fun insertAll(rules: List<MerchantRuleEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfMerchantRuleEntity_1.insert(_connection, rules)
  }

  public override suspend fun getAllOrdered(): List<MerchantRuleEntity> {
    val _sql: String = "SELECT * FROM merchant_rules ORDER BY isUserRule DESC, priority DESC, id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPattern: Int = getColumnIndexOrThrow(_stmt, "pattern")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _columnIndexOfIsUserRule: Int = getColumnIndexOrThrow(_stmt, "isUserRule")
        val _result: MutableList<MerchantRuleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: MerchantRuleEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPattern: String
          _tmpPattern = _stmt.getText(_columnIndexOfPattern)
          val _tmpCategoryId: Long
          _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          val _tmpPriority: Int
          _tmpPriority = _stmt.getLong(_columnIndexOfPriority).toInt()
          val _tmpIsUserRule: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsUserRule).toInt()
          _tmpIsUserRule = _tmp != 0
          _item = MerchantRuleEntity(_tmpId,_tmpPattern,_tmpCategoryId,_tmpPriority,_tmpIsUserRule)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllOrdered(): Flow<List<MerchantRuleEntity>> {
    val _sql: String = "SELECT * FROM merchant_rules ORDER BY isUserRule DESC, priority DESC, id ASC"
    return createFlow(__db, false, arrayOf("merchant_rules")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPattern: Int = getColumnIndexOrThrow(_stmt, "pattern")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _columnIndexOfIsUserRule: Int = getColumnIndexOrThrow(_stmt, "isUserRule")
        val _result: MutableList<MerchantRuleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: MerchantRuleEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPattern: String
          _tmpPattern = _stmt.getText(_columnIndexOfPattern)
          val _tmpCategoryId: Long
          _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          val _tmpPriority: Int
          _tmpPriority = _stmt.getLong(_columnIndexOfPriority).toInt()
          val _tmpIsUserRule: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsUserRule).toInt()
          _tmpIsUserRule = _tmp != 0
          _item = MerchantRuleEntity(_tmpId,_tmpPattern,_tmpCategoryId,_tmpPriority,_tmpIsUserRule)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: Long) {
    val _sql: String = "DELETE FROM merchant_rules WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteUserRules() {
    val _sql: String = "DELETE FROM merchant_rules WHERE isUserRule = 1"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAll() {
    val _sql: String = "DELETE FROM merchant_rules"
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
