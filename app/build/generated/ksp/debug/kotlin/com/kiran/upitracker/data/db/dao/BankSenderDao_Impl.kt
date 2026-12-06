package com.kiran.upitracker.`data`.db.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.kiran.upitracker.`data`.db.entity.BankSenderEntity
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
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
public class BankSenderDao_Impl(
  __db: RoomDatabase,
) : BankSenderDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfBankSenderEntity: EntityInsertAdapter<BankSenderEntity>

  private val __insertAdapterOfBankSenderEntity_1: EntityInsertAdapter<BankSenderEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfBankSenderEntity = object : EntityInsertAdapter<BankSenderEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `bank_senders` (`code`,`displayName`,`enabled`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: BankSenderEntity) {
        statement.bindText(1, entity.code)
        statement.bindText(2, entity.displayName)
        val _tmp: Int = if (entity.enabled) 1 else 0
        statement.bindLong(3, _tmp.toLong())
      }
    }
    this.__insertAdapterOfBankSenderEntity_1 = object : EntityInsertAdapter<BankSenderEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `bank_senders` (`code`,`displayName`,`enabled`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: BankSenderEntity) {
        statement.bindText(1, entity.code)
        statement.bindText(2, entity.displayName)
        val _tmp: Int = if (entity.enabled) 1 else 0
        statement.bindLong(3, _tmp.toLong())
      }
    }
  }

  public override suspend fun insertAll(senders: List<BankSenderEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfBankSenderEntity.insert(_connection, senders)
  }

  public override suspend fun upsert(sender: BankSenderEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfBankSenderEntity_1.insert(_connection, sender)
  }

  public override fun observeAll(): Flow<List<BankSenderEntity>> {
    val _sql: String = "SELECT * FROM bank_senders ORDER BY displayName ASC"
    return createFlow(__db, false, arrayOf("bank_senders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfCode: Int = getColumnIndexOrThrow(_stmt, "code")
        val _columnIndexOfDisplayName: Int = getColumnIndexOrThrow(_stmt, "displayName")
        val _columnIndexOfEnabled: Int = getColumnIndexOrThrow(_stmt, "enabled")
        val _result: MutableList<BankSenderEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BankSenderEntity
          val _tmpCode: String
          _tmpCode = _stmt.getText(_columnIndexOfCode)
          val _tmpDisplayName: String
          _tmpDisplayName = _stmt.getText(_columnIndexOfDisplayName)
          val _tmpEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfEnabled).toInt()
          _tmpEnabled = _tmp != 0
          _item = BankSenderEntity(_tmpCode,_tmpDisplayName,_tmpEnabled)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAll(): List<BankSenderEntity> {
    val _sql: String = "SELECT * FROM bank_senders ORDER BY displayName ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfCode: Int = getColumnIndexOrThrow(_stmt, "code")
        val _columnIndexOfDisplayName: Int = getColumnIndexOrThrow(_stmt, "displayName")
        val _columnIndexOfEnabled: Int = getColumnIndexOrThrow(_stmt, "enabled")
        val _result: MutableList<BankSenderEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BankSenderEntity
          val _tmpCode: String
          _tmpCode = _stmt.getText(_columnIndexOfCode)
          val _tmpDisplayName: String
          _tmpDisplayName = _stmt.getText(_columnIndexOfDisplayName)
          val _tmpEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfEnabled).toInt()
          _tmpEnabled = _tmp != 0
          _item = BankSenderEntity(_tmpCode,_tmpDisplayName,_tmpEnabled)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeEnabledCodes(): Flow<List<String>> {
    val _sql: String = "SELECT code FROM bank_senders WHERE enabled = 1"
    return createFlow(__db, false, arrayOf("bank_senders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: MutableList<String> = mutableListOf()
        while (_stmt.step()) {
          val _item: String
          _item = _stmt.getText(0)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getEnabledCodes(): List<String> {
    val _sql: String = "SELECT code FROM bank_senders WHERE enabled = 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: MutableList<String> = mutableListOf()
        while (_stmt.step()) {
          val _item: String
          _item = _stmt.getText(0)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setEnabled(code: String, enabled: Boolean) {
    val _sql: String = "UPDATE bank_senders SET enabled = ? WHERE code = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: Int = if (enabled) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        _argIndex = 2
        _stmt.bindText(_argIndex, code)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun enableAll() {
    val _sql: String = "UPDATE bank_senders SET enabled = 1"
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
    val _sql: String = "DELETE FROM bank_senders"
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
