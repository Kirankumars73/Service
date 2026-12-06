package com.kiran.upitracker.`data`.db.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.kiran.upitracker.`data`.db.DbConverters
import com.kiran.upitracker.`data`.db.entity.RawMessageEntity
import com.kiran.upitracker.domain.model.RawStatus
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class RawMessageDao_Impl(
  __db: RoomDatabase,
) : RawMessageDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfRawMessageEntity: EntityInsertAdapter<RawMessageEntity>

  private val __dbConverters: DbConverters = DbConverters()
  init {
    this.__db = __db
    this.__insertAdapterOfRawMessageEntity = object : EntityInsertAdapter<RawMessageEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `raw_messages` (`id`,`sender`,`bankCode`,`body`,`bodyHash`,`receivedAt`,`status`,`reason`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: RawMessageEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.sender)
        statement.bindText(3, entity.bankCode)
        val _tmpBody: String? = entity.body
        if (_tmpBody == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpBody)
        }
        statement.bindText(5, entity.bodyHash)
        statement.bindLong(6, entity.receivedAt)
        val _tmp: String = __dbConverters.fromRawStatus(entity.status)
        statement.bindText(7, _tmp)
        val _tmpReason: String? = entity.reason
        if (_tmpReason == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpReason)
        }
      }
    }
  }

  public override suspend fun insert(rawMessage: RawMessageEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfRawMessageEntity.insertAndReturnId(_connection, rawMessage)
    _result
  }

  public override suspend fun existsByBodyHash(bodyHash: String): Boolean {
    val _sql: String = "SELECT EXISTS(SELECT 1 FROM raw_messages WHERE bodyHash = ?)"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, bodyHash)
        val _result: Boolean
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp != 0
        } else {
          _result = false
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getById(id: Long): RawMessageEntity? {
    val _sql: String = "SELECT * FROM raw_messages WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSender: Int = getColumnIndexOrThrow(_stmt, "sender")
        val _columnIndexOfBankCode: Int = getColumnIndexOrThrow(_stmt, "bankCode")
        val _columnIndexOfBody: Int = getColumnIndexOrThrow(_stmt, "body")
        val _columnIndexOfBodyHash: Int = getColumnIndexOrThrow(_stmt, "bodyHash")
        val _columnIndexOfReceivedAt: Int = getColumnIndexOrThrow(_stmt, "receivedAt")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfReason: Int = getColumnIndexOrThrow(_stmt, "reason")
        val _result: RawMessageEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSender: String
          _tmpSender = _stmt.getText(_columnIndexOfSender)
          val _tmpBankCode: String
          _tmpBankCode = _stmt.getText(_columnIndexOfBankCode)
          val _tmpBody: String?
          if (_stmt.isNull(_columnIndexOfBody)) {
            _tmpBody = null
          } else {
            _tmpBody = _stmt.getText(_columnIndexOfBody)
          }
          val _tmpBodyHash: String
          _tmpBodyHash = _stmt.getText(_columnIndexOfBodyHash)
          val _tmpReceivedAt: Long
          _tmpReceivedAt = _stmt.getLong(_columnIndexOfReceivedAt)
          val _tmpStatus: RawStatus
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfStatus)
          _tmpStatus = __dbConverters.toRawStatus(_tmp)
          val _tmpReason: String?
          if (_stmt.isNull(_columnIndexOfReason)) {
            _tmpReason = null
          } else {
            _tmpReason = _stmt.getText(_columnIndexOfReason)
          }
          _result = RawMessageEntity(_tmpId,_tmpSender,_tmpBankCode,_tmpBody,_tmpBodyHash,_tmpReceivedAt,_tmpStatus,_tmpReason)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeReviewCount(): Flow<Int> {
    val _sql: String = "SELECT COUNT(*) FROM raw_messages WHERE status = 'NEEDS_REVIEW'"
    return createFlow(__db, false, arrayOf("raw_messages")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeReviewItems(): Flow<List<RawMessageEntity>> {
    val _sql: String = "SELECT * FROM raw_messages WHERE status = 'NEEDS_REVIEW' ORDER BY receivedAt DESC, id DESC"
    return createFlow(__db, false, arrayOf("raw_messages")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSender: Int = getColumnIndexOrThrow(_stmt, "sender")
        val _columnIndexOfBankCode: Int = getColumnIndexOrThrow(_stmt, "bankCode")
        val _columnIndexOfBody: Int = getColumnIndexOrThrow(_stmt, "body")
        val _columnIndexOfBodyHash: Int = getColumnIndexOrThrow(_stmt, "bodyHash")
        val _columnIndexOfReceivedAt: Int = getColumnIndexOrThrow(_stmt, "receivedAt")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfReason: Int = getColumnIndexOrThrow(_stmt, "reason")
        val _result: MutableList<RawMessageEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RawMessageEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSender: String
          _tmpSender = _stmt.getText(_columnIndexOfSender)
          val _tmpBankCode: String
          _tmpBankCode = _stmt.getText(_columnIndexOfBankCode)
          val _tmpBody: String?
          if (_stmt.isNull(_columnIndexOfBody)) {
            _tmpBody = null
          } else {
            _tmpBody = _stmt.getText(_columnIndexOfBody)
          }
          val _tmpBodyHash: String
          _tmpBodyHash = _stmt.getText(_columnIndexOfBodyHash)
          val _tmpReceivedAt: Long
          _tmpReceivedAt = _stmt.getLong(_columnIndexOfReceivedAt)
          val _tmpStatus: RawStatus
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfStatus)
          _tmpStatus = __dbConverters.toRawStatus(_tmp)
          val _tmpReason: String?
          if (_stmt.isNull(_columnIndexOfReason)) {
            _tmpReason = null
          } else {
            _tmpReason = _stmt.getText(_columnIndexOfReason)
          }
          _item = RawMessageEntity(_tmpId,_tmpSender,_tmpBankCode,_tmpBody,_tmpBodyHash,_tmpReceivedAt,_tmpStatus,_tmpReason)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateResolution(
    id: Long,
    status: RawStatus,
    body: String?,
    reason: String?,
  ) {
    val _sql: String = "UPDATE raw_messages SET status = ?, body = ?, reason = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: String = __dbConverters.fromRawStatus(status)
        _stmt.bindText(_argIndex, _tmp)
        _argIndex = 2
        if (body == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, body)
        }
        _argIndex = 3
        if (reason == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, reason)
        }
        _argIndex = 4
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: Long) {
    val _sql: String = "DELETE FROM raw_messages WHERE id = ?"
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

  public override suspend fun deleteAll() {
    val _sql: String = "DELETE FROM raw_messages"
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
