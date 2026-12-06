package com.kiran.upitracker.`data`.db.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.kiran.upitracker.`data`.db.DbConverters
import com.kiran.upitracker.`data`.db.entity.CategoryEntity
import com.kiran.upitracker.`data`.db.entity.TransactionEntity
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Source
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
public class TransactionDao_Impl(
  __db: RoomDatabase,
) : TransactionDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTransactionEntity: EntityInsertAdapter<TransactionEntity>

  private val __dbConverters: DbConverters = DbConverters()

  private val __updateAdapterOfTransactionEntity: EntityDeleteOrUpdateAdapter<TransactionEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfTransactionEntity = object : EntityInsertAdapter<TransactionEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `transactions` (`id`,`upiRef`,`dedupeKey`,`amountPaise`,`direction`,`payeeName`,`payeeVpa`,`bankCode`,`accountLast4`,`categoryId`,`occurredAt`,`source`,`rawMessageId`,`note`,`userEdited`,`createdAt`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TransactionEntity) {
        statement.bindLong(1, entity.id)
        val _tmpUpiRef: String? = entity.upiRef
        if (_tmpUpiRef == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpUpiRef)
        }
        statement.bindText(3, entity.dedupeKey)
        statement.bindLong(4, entity.amountPaise)
        val _tmp: String = __dbConverters.fromDirection(entity.direction)
        statement.bindText(5, _tmp)
        val _tmpPayeeName: String? = entity.payeeName
        if (_tmpPayeeName == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpPayeeName)
        }
        val _tmpPayeeVpa: String? = entity.payeeVpa
        if (_tmpPayeeVpa == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpPayeeVpa)
        }
        statement.bindText(8, entity.bankCode)
        val _tmpAccountLast4: String? = entity.accountLast4
        if (_tmpAccountLast4 == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpAccountLast4)
        }
        val _tmpCategoryId: Long? = entity.categoryId
        if (_tmpCategoryId == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmpCategoryId)
        }
        statement.bindLong(11, entity.occurredAt)
        val _tmp_1: String = __dbConverters.fromSource(entity.source)
        statement.bindText(12, _tmp_1)
        val _tmpRawMessageId: Long? = entity.rawMessageId
        if (_tmpRawMessageId == null) {
          statement.bindNull(13)
        } else {
          statement.bindLong(13, _tmpRawMessageId)
        }
        val _tmpNote: String? = entity.note
        if (_tmpNote == null) {
          statement.bindNull(14)
        } else {
          statement.bindText(14, _tmpNote)
        }
        val _tmp_2: Int = if (entity.userEdited) 1 else 0
        statement.bindLong(15, _tmp_2.toLong())
        statement.bindLong(16, entity.createdAt)
        statement.bindLong(17, entity.updatedAt)
      }
    }
    this.__updateAdapterOfTransactionEntity = object : EntityDeleteOrUpdateAdapter<TransactionEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `transactions` SET `id` = ?,`upiRef` = ?,`dedupeKey` = ?,`amountPaise` = ?,`direction` = ?,`payeeName` = ?,`payeeVpa` = ?,`bankCode` = ?,`accountLast4` = ?,`categoryId` = ?,`occurredAt` = ?,`source` = ?,`rawMessageId` = ?,`note` = ?,`userEdited` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: TransactionEntity) {
        statement.bindLong(1, entity.id)
        val _tmpUpiRef: String? = entity.upiRef
        if (_tmpUpiRef == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpUpiRef)
        }
        statement.bindText(3, entity.dedupeKey)
        statement.bindLong(4, entity.amountPaise)
        val _tmp: String = __dbConverters.fromDirection(entity.direction)
        statement.bindText(5, _tmp)
        val _tmpPayeeName: String? = entity.payeeName
        if (_tmpPayeeName == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpPayeeName)
        }
        val _tmpPayeeVpa: String? = entity.payeeVpa
        if (_tmpPayeeVpa == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpPayeeVpa)
        }
        statement.bindText(8, entity.bankCode)
        val _tmpAccountLast4: String? = entity.accountLast4
        if (_tmpAccountLast4 == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpAccountLast4)
        }
        val _tmpCategoryId: Long? = entity.categoryId
        if (_tmpCategoryId == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmpCategoryId)
        }
        statement.bindLong(11, entity.occurredAt)
        val _tmp_1: String = __dbConverters.fromSource(entity.source)
        statement.bindText(12, _tmp_1)
        val _tmpRawMessageId: Long? = entity.rawMessageId
        if (_tmpRawMessageId == null) {
          statement.bindNull(13)
        } else {
          statement.bindLong(13, _tmpRawMessageId)
        }
        val _tmpNote: String? = entity.note
        if (_tmpNote == null) {
          statement.bindNull(14)
        } else {
          statement.bindText(14, _tmpNote)
        }
        val _tmp_2: Int = if (entity.userEdited) 1 else 0
        statement.bindLong(15, _tmp_2.toLong())
        statement.bindLong(16, entity.createdAt)
        statement.bindLong(17, entity.updatedAt)
        statement.bindLong(18, entity.id)
      }
    }
  }

  public override suspend fun insert(transaction: TransactionEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfTransactionEntity.insertAndReturnId(_connection, transaction)
    _result
  }

  public override suspend fun insertAll(transactions: List<TransactionEntity>): List<Long> = performSuspending(__db, false, true) { _connection ->
    val _result: List<Long> = __insertAdapterOfTransactionEntity.insertAndReturnIdsList(_connection, transactions)
    _result
  }

  public override suspend fun update(transaction: TransactionEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfTransactionEntity.handle(_connection, transaction)
  }

  public override suspend fun getById(id: Long): TransactionEntity? {
    val _sql: String = "SELECT * FROM transactions WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUpiRef: Int = getColumnIndexOrThrow(_stmt, "upiRef")
        val _columnIndexOfDedupeKey: Int = getColumnIndexOrThrow(_stmt, "dedupeKey")
        val _columnIndexOfAmountPaise: Int = getColumnIndexOrThrow(_stmt, "amountPaise")
        val _columnIndexOfDirection: Int = getColumnIndexOrThrow(_stmt, "direction")
        val _columnIndexOfPayeeName: Int = getColumnIndexOrThrow(_stmt, "payeeName")
        val _columnIndexOfPayeeVpa: Int = getColumnIndexOrThrow(_stmt, "payeeVpa")
        val _columnIndexOfBankCode: Int = getColumnIndexOrThrow(_stmt, "bankCode")
        val _columnIndexOfAccountLast4: Int = getColumnIndexOrThrow(_stmt, "accountLast4")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfOccurredAt: Int = getColumnIndexOrThrow(_stmt, "occurredAt")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfRawMessageId: Int = getColumnIndexOrThrow(_stmt, "rawMessageId")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfUserEdited: Int = getColumnIndexOrThrow(_stmt, "userEdited")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: TransactionEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpUpiRef: String?
          if (_stmt.isNull(_columnIndexOfUpiRef)) {
            _tmpUpiRef = null
          } else {
            _tmpUpiRef = _stmt.getText(_columnIndexOfUpiRef)
          }
          val _tmpDedupeKey: String
          _tmpDedupeKey = _stmt.getText(_columnIndexOfDedupeKey)
          val _tmpAmountPaise: Long
          _tmpAmountPaise = _stmt.getLong(_columnIndexOfAmountPaise)
          val _tmpDirection: Direction
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDirection)
          _tmpDirection = __dbConverters.toDirection(_tmp)
          val _tmpPayeeName: String?
          if (_stmt.isNull(_columnIndexOfPayeeName)) {
            _tmpPayeeName = null
          } else {
            _tmpPayeeName = _stmt.getText(_columnIndexOfPayeeName)
          }
          val _tmpPayeeVpa: String?
          if (_stmt.isNull(_columnIndexOfPayeeVpa)) {
            _tmpPayeeVpa = null
          } else {
            _tmpPayeeVpa = _stmt.getText(_columnIndexOfPayeeVpa)
          }
          val _tmpBankCode: String
          _tmpBankCode = _stmt.getText(_columnIndexOfBankCode)
          val _tmpAccountLast4: String?
          if (_stmt.isNull(_columnIndexOfAccountLast4)) {
            _tmpAccountLast4 = null
          } else {
            _tmpAccountLast4 = _stmt.getText(_columnIndexOfAccountLast4)
          }
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpOccurredAt: Long
          _tmpOccurredAt = _stmt.getLong(_columnIndexOfOccurredAt)
          val _tmpSource: Source
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfSource)
          _tmpSource = __dbConverters.toSource(_tmp_1)
          val _tmpRawMessageId: Long?
          if (_stmt.isNull(_columnIndexOfRawMessageId)) {
            _tmpRawMessageId = null
          } else {
            _tmpRawMessageId = _stmt.getLong(_columnIndexOfRawMessageId)
          }
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          val _tmpUserEdited: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfUserEdited).toInt()
          _tmpUserEdited = _tmp_2 != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = TransactionEntity(_tmpId,_tmpUpiRef,_tmpDedupeKey,_tmpAmountPaise,_tmpDirection,_tmpPayeeName,_tmpPayeeVpa,_tmpBankCode,_tmpAccountLast4,_tmpCategoryId,_tmpOccurredAt,_tmpSource,_tmpRawMessageId,_tmpNote,_tmpUserEdited,_tmpCreatedAt,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeById(id: Long): Flow<TransactionEntity?> {
    val _sql: String = "SELECT * FROM transactions WHERE id = ?"
    return createFlow(__db, false, arrayOf("transactions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUpiRef: Int = getColumnIndexOrThrow(_stmt, "upiRef")
        val _columnIndexOfDedupeKey: Int = getColumnIndexOrThrow(_stmt, "dedupeKey")
        val _columnIndexOfAmountPaise: Int = getColumnIndexOrThrow(_stmt, "amountPaise")
        val _columnIndexOfDirection: Int = getColumnIndexOrThrow(_stmt, "direction")
        val _columnIndexOfPayeeName: Int = getColumnIndexOrThrow(_stmt, "payeeName")
        val _columnIndexOfPayeeVpa: Int = getColumnIndexOrThrow(_stmt, "payeeVpa")
        val _columnIndexOfBankCode: Int = getColumnIndexOrThrow(_stmt, "bankCode")
        val _columnIndexOfAccountLast4: Int = getColumnIndexOrThrow(_stmt, "accountLast4")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfOccurredAt: Int = getColumnIndexOrThrow(_stmt, "occurredAt")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfRawMessageId: Int = getColumnIndexOrThrow(_stmt, "rawMessageId")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfUserEdited: Int = getColumnIndexOrThrow(_stmt, "userEdited")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: TransactionEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpUpiRef: String?
          if (_stmt.isNull(_columnIndexOfUpiRef)) {
            _tmpUpiRef = null
          } else {
            _tmpUpiRef = _stmt.getText(_columnIndexOfUpiRef)
          }
          val _tmpDedupeKey: String
          _tmpDedupeKey = _stmt.getText(_columnIndexOfDedupeKey)
          val _tmpAmountPaise: Long
          _tmpAmountPaise = _stmt.getLong(_columnIndexOfAmountPaise)
          val _tmpDirection: Direction
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDirection)
          _tmpDirection = __dbConverters.toDirection(_tmp)
          val _tmpPayeeName: String?
          if (_stmt.isNull(_columnIndexOfPayeeName)) {
            _tmpPayeeName = null
          } else {
            _tmpPayeeName = _stmt.getText(_columnIndexOfPayeeName)
          }
          val _tmpPayeeVpa: String?
          if (_stmt.isNull(_columnIndexOfPayeeVpa)) {
            _tmpPayeeVpa = null
          } else {
            _tmpPayeeVpa = _stmt.getText(_columnIndexOfPayeeVpa)
          }
          val _tmpBankCode: String
          _tmpBankCode = _stmt.getText(_columnIndexOfBankCode)
          val _tmpAccountLast4: String?
          if (_stmt.isNull(_columnIndexOfAccountLast4)) {
            _tmpAccountLast4 = null
          } else {
            _tmpAccountLast4 = _stmt.getText(_columnIndexOfAccountLast4)
          }
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpOccurredAt: Long
          _tmpOccurredAt = _stmt.getLong(_columnIndexOfOccurredAt)
          val _tmpSource: Source
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfSource)
          _tmpSource = __dbConverters.toSource(_tmp_1)
          val _tmpRawMessageId: Long?
          if (_stmt.isNull(_columnIndexOfRawMessageId)) {
            _tmpRawMessageId = null
          } else {
            _tmpRawMessageId = _stmt.getLong(_columnIndexOfRawMessageId)
          }
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          val _tmpUserEdited: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfUserEdited).toInt()
          _tmpUserEdited = _tmp_2 != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = TransactionEntity(_tmpId,_tmpUpiRef,_tmpDedupeKey,_tmpAmountPaise,_tmpDirection,_tmpPayeeName,_tmpPayeeVpa,_tmpBankCode,_tmpAccountLast4,_tmpCategoryId,_tmpOccurredAt,_tmpSource,_tmpRawMessageId,_tmpNote,_tmpUserEdited,_tmpCreatedAt,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeWithCategoryById(id: Long): Flow<TransactionWithCategory?> {
    val _sql: String = """
        |
        |        SELECT t.*,
        |               c.id AS cat_id, c.name AS cat_name, c.iconKey AS cat_iconKey,
        |               c.colorKey AS cat_colorKey, c.isDefault AS cat_isDefault
        |        FROM transactions t
        |        LEFT JOIN categories c ON t.categoryId = c.id
        |        WHERE t.id = ?
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("transactions", "categories")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUpiRef: Int = getColumnIndexOrThrow(_stmt, "upiRef")
        val _columnIndexOfDedupeKey: Int = getColumnIndexOrThrow(_stmt, "dedupeKey")
        val _columnIndexOfAmountPaise: Int = getColumnIndexOrThrow(_stmt, "amountPaise")
        val _columnIndexOfDirection: Int = getColumnIndexOrThrow(_stmt, "direction")
        val _columnIndexOfPayeeName: Int = getColumnIndexOrThrow(_stmt, "payeeName")
        val _columnIndexOfPayeeVpa: Int = getColumnIndexOrThrow(_stmt, "payeeVpa")
        val _columnIndexOfBankCode: Int = getColumnIndexOrThrow(_stmt, "bankCode")
        val _columnIndexOfAccountLast4: Int = getColumnIndexOrThrow(_stmt, "accountLast4")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfOccurredAt: Int = getColumnIndexOrThrow(_stmt, "occurredAt")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfRawMessageId: Int = getColumnIndexOrThrow(_stmt, "rawMessageId")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfUserEdited: Int = getColumnIndexOrThrow(_stmt, "userEdited")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfId_1: Int = getColumnIndexOrThrow(_stmt, "cat_id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "cat_name")
        val _columnIndexOfIconKey: Int = getColumnIndexOrThrow(_stmt, "cat_iconKey")
        val _columnIndexOfColorKey: Int = getColumnIndexOrThrow(_stmt, "cat_colorKey")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "cat_isDefault")
        val _result: TransactionWithCategory?
        if (_stmt.step()) {
          val _tmpTransaction: TransactionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpUpiRef: String?
          if (_stmt.isNull(_columnIndexOfUpiRef)) {
            _tmpUpiRef = null
          } else {
            _tmpUpiRef = _stmt.getText(_columnIndexOfUpiRef)
          }
          val _tmpDedupeKey: String
          _tmpDedupeKey = _stmt.getText(_columnIndexOfDedupeKey)
          val _tmpAmountPaise: Long
          _tmpAmountPaise = _stmt.getLong(_columnIndexOfAmountPaise)
          val _tmpDirection: Direction
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDirection)
          _tmpDirection = __dbConverters.toDirection(_tmp)
          val _tmpPayeeName: String?
          if (_stmt.isNull(_columnIndexOfPayeeName)) {
            _tmpPayeeName = null
          } else {
            _tmpPayeeName = _stmt.getText(_columnIndexOfPayeeName)
          }
          val _tmpPayeeVpa: String?
          if (_stmt.isNull(_columnIndexOfPayeeVpa)) {
            _tmpPayeeVpa = null
          } else {
            _tmpPayeeVpa = _stmt.getText(_columnIndexOfPayeeVpa)
          }
          val _tmpBankCode: String
          _tmpBankCode = _stmt.getText(_columnIndexOfBankCode)
          val _tmpAccountLast4: String?
          if (_stmt.isNull(_columnIndexOfAccountLast4)) {
            _tmpAccountLast4 = null
          } else {
            _tmpAccountLast4 = _stmt.getText(_columnIndexOfAccountLast4)
          }
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpOccurredAt: Long
          _tmpOccurredAt = _stmt.getLong(_columnIndexOfOccurredAt)
          val _tmpSource: Source
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfSource)
          _tmpSource = __dbConverters.toSource(_tmp_1)
          val _tmpRawMessageId: Long?
          if (_stmt.isNull(_columnIndexOfRawMessageId)) {
            _tmpRawMessageId = null
          } else {
            _tmpRawMessageId = _stmt.getLong(_columnIndexOfRawMessageId)
          }
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          val _tmpUserEdited: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfUserEdited).toInt()
          _tmpUserEdited = _tmp_2 != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _tmpTransaction = TransactionEntity(_tmpId,_tmpUpiRef,_tmpDedupeKey,_tmpAmountPaise,_tmpDirection,_tmpPayeeName,_tmpPayeeVpa,_tmpBankCode,_tmpAccountLast4,_tmpCategoryId,_tmpOccurredAt,_tmpSource,_tmpRawMessageId,_tmpNote,_tmpUserEdited,_tmpCreatedAt,_tmpUpdatedAt)
          val _tmpCategory: CategoryEntity?
          if (!(_stmt.isNull(_columnIndexOfId_1) && _stmt.isNull(_columnIndexOfName) && _stmt.isNull(_columnIndexOfIconKey) && _stmt.isNull(_columnIndexOfColorKey) && _stmt.isNull(_columnIndexOfIsDefault))) {
            val _tmpId_1: Long
            _tmpId_1 = _stmt.getLong(_columnIndexOfId_1)
            val _tmpName: String
            _tmpName = _stmt.getText(_columnIndexOfName)
            val _tmpIconKey: String
            _tmpIconKey = _stmt.getText(_columnIndexOfIconKey)
            val _tmpColorKey: String
            _tmpColorKey = _stmt.getText(_columnIndexOfColorKey)
            val _tmpIsDefault: Boolean
            val _tmp_3: Int
            _tmp_3 = _stmt.getLong(_columnIndexOfIsDefault).toInt()
            _tmpIsDefault = _tmp_3 != 0
            _tmpCategory = CategoryEntity(_tmpId_1,_tmpName,_tmpIconKey,_tmpColorKey,_tmpIsDefault)
          } else {
            _tmpCategory = null
          }
          _result = TransactionWithCategory(_tmpTransaction,_tmpCategory)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun existsByUpiRef(upiRef: String): Boolean {
    val _sql: String = "SELECT EXISTS(SELECT 1 FROM transactions WHERE upiRef = ?)"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, upiRef)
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

  public override suspend fun existsByDedupeKey(dedupeKey: String): Boolean {
    val _sql: String = "SELECT EXISTS(SELECT 1 FROM transactions WHERE dedupeKey = ?)"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, dedupeKey)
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

  public override fun observeInRange(fromMs: Long, toMs: Long): Flow<List<TransactionWithCategory>> {
    val _sql: String = """
        |
        |        SELECT t.*,
        |               c.id AS cat_id, c.name AS cat_name, c.iconKey AS cat_iconKey,
        |               c.colorKey AS cat_colorKey, c.isDefault AS cat_isDefault
        |        FROM transactions t
        |        LEFT JOIN categories c ON t.categoryId = c.id
        |        WHERE t.occurredAt BETWEEN ? AND ?
        |        ORDER BY t.occurredAt DESC, t.id DESC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("transactions", "categories")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, fromMs)
        _argIndex = 2
        _stmt.bindLong(_argIndex, toMs)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUpiRef: Int = getColumnIndexOrThrow(_stmt, "upiRef")
        val _columnIndexOfDedupeKey: Int = getColumnIndexOrThrow(_stmt, "dedupeKey")
        val _columnIndexOfAmountPaise: Int = getColumnIndexOrThrow(_stmt, "amountPaise")
        val _columnIndexOfDirection: Int = getColumnIndexOrThrow(_stmt, "direction")
        val _columnIndexOfPayeeName: Int = getColumnIndexOrThrow(_stmt, "payeeName")
        val _columnIndexOfPayeeVpa: Int = getColumnIndexOrThrow(_stmt, "payeeVpa")
        val _columnIndexOfBankCode: Int = getColumnIndexOrThrow(_stmt, "bankCode")
        val _columnIndexOfAccountLast4: Int = getColumnIndexOrThrow(_stmt, "accountLast4")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfOccurredAt: Int = getColumnIndexOrThrow(_stmt, "occurredAt")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfRawMessageId: Int = getColumnIndexOrThrow(_stmt, "rawMessageId")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfUserEdited: Int = getColumnIndexOrThrow(_stmt, "userEdited")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfId_1: Int = getColumnIndexOrThrow(_stmt, "cat_id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "cat_name")
        val _columnIndexOfIconKey: Int = getColumnIndexOrThrow(_stmt, "cat_iconKey")
        val _columnIndexOfColorKey: Int = getColumnIndexOrThrow(_stmt, "cat_colorKey")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "cat_isDefault")
        val _result: MutableList<TransactionWithCategory> = mutableListOf()
        while (_stmt.step()) {
          val _item: TransactionWithCategory
          val _tmpTransaction: TransactionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpUpiRef: String?
          if (_stmt.isNull(_columnIndexOfUpiRef)) {
            _tmpUpiRef = null
          } else {
            _tmpUpiRef = _stmt.getText(_columnIndexOfUpiRef)
          }
          val _tmpDedupeKey: String
          _tmpDedupeKey = _stmt.getText(_columnIndexOfDedupeKey)
          val _tmpAmountPaise: Long
          _tmpAmountPaise = _stmt.getLong(_columnIndexOfAmountPaise)
          val _tmpDirection: Direction
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDirection)
          _tmpDirection = __dbConverters.toDirection(_tmp)
          val _tmpPayeeName: String?
          if (_stmt.isNull(_columnIndexOfPayeeName)) {
            _tmpPayeeName = null
          } else {
            _tmpPayeeName = _stmt.getText(_columnIndexOfPayeeName)
          }
          val _tmpPayeeVpa: String?
          if (_stmt.isNull(_columnIndexOfPayeeVpa)) {
            _tmpPayeeVpa = null
          } else {
            _tmpPayeeVpa = _stmt.getText(_columnIndexOfPayeeVpa)
          }
          val _tmpBankCode: String
          _tmpBankCode = _stmt.getText(_columnIndexOfBankCode)
          val _tmpAccountLast4: String?
          if (_stmt.isNull(_columnIndexOfAccountLast4)) {
            _tmpAccountLast4 = null
          } else {
            _tmpAccountLast4 = _stmt.getText(_columnIndexOfAccountLast4)
          }
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpOccurredAt: Long
          _tmpOccurredAt = _stmt.getLong(_columnIndexOfOccurredAt)
          val _tmpSource: Source
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfSource)
          _tmpSource = __dbConverters.toSource(_tmp_1)
          val _tmpRawMessageId: Long?
          if (_stmt.isNull(_columnIndexOfRawMessageId)) {
            _tmpRawMessageId = null
          } else {
            _tmpRawMessageId = _stmt.getLong(_columnIndexOfRawMessageId)
          }
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          val _tmpUserEdited: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfUserEdited).toInt()
          _tmpUserEdited = _tmp_2 != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _tmpTransaction = TransactionEntity(_tmpId,_tmpUpiRef,_tmpDedupeKey,_tmpAmountPaise,_tmpDirection,_tmpPayeeName,_tmpPayeeVpa,_tmpBankCode,_tmpAccountLast4,_tmpCategoryId,_tmpOccurredAt,_tmpSource,_tmpRawMessageId,_tmpNote,_tmpUserEdited,_tmpCreatedAt,_tmpUpdatedAt)
          val _tmpCategory: CategoryEntity?
          if (!(_stmt.isNull(_columnIndexOfId_1) && _stmt.isNull(_columnIndexOfName) && _stmt.isNull(_columnIndexOfIconKey) && _stmt.isNull(_columnIndexOfColorKey) && _stmt.isNull(_columnIndexOfIsDefault))) {
            val _tmpId_1: Long
            _tmpId_1 = _stmt.getLong(_columnIndexOfId_1)
            val _tmpName: String
            _tmpName = _stmt.getText(_columnIndexOfName)
            val _tmpIconKey: String
            _tmpIconKey = _stmt.getText(_columnIndexOfIconKey)
            val _tmpColorKey: String
            _tmpColorKey = _stmt.getText(_columnIndexOfColorKey)
            val _tmpIsDefault: Boolean
            val _tmp_3: Int
            _tmp_3 = _stmt.getLong(_columnIndexOfIsDefault).toInt()
            _tmpIsDefault = _tmp_3 != 0
            _tmpCategory = CategoryEntity(_tmpId_1,_tmpName,_tmpIconKey,_tmpColorKey,_tmpIsDefault)
          } else {
            _tmpCategory = null
          }
          _item = TransactionWithCategory(_tmpTransaction,_tmpCategory)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAll(): Flow<List<TransactionWithCategory>> {
    val _sql: String = """
        |
        |        SELECT t.*,
        |               c.id AS cat_id, c.name AS cat_name, c.iconKey AS cat_iconKey,
        |               c.colorKey AS cat_colorKey, c.isDefault AS cat_isDefault
        |        FROM transactions t
        |        LEFT JOIN categories c ON t.categoryId = c.id
        |        ORDER BY t.occurredAt DESC, t.id DESC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("transactions", "categories")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUpiRef: Int = getColumnIndexOrThrow(_stmt, "upiRef")
        val _columnIndexOfDedupeKey: Int = getColumnIndexOrThrow(_stmt, "dedupeKey")
        val _columnIndexOfAmountPaise: Int = getColumnIndexOrThrow(_stmt, "amountPaise")
        val _columnIndexOfDirection: Int = getColumnIndexOrThrow(_stmt, "direction")
        val _columnIndexOfPayeeName: Int = getColumnIndexOrThrow(_stmt, "payeeName")
        val _columnIndexOfPayeeVpa: Int = getColumnIndexOrThrow(_stmt, "payeeVpa")
        val _columnIndexOfBankCode: Int = getColumnIndexOrThrow(_stmt, "bankCode")
        val _columnIndexOfAccountLast4: Int = getColumnIndexOrThrow(_stmt, "accountLast4")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfOccurredAt: Int = getColumnIndexOrThrow(_stmt, "occurredAt")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfRawMessageId: Int = getColumnIndexOrThrow(_stmt, "rawMessageId")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfUserEdited: Int = getColumnIndexOrThrow(_stmt, "userEdited")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfId_1: Int = getColumnIndexOrThrow(_stmt, "cat_id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "cat_name")
        val _columnIndexOfIconKey: Int = getColumnIndexOrThrow(_stmt, "cat_iconKey")
        val _columnIndexOfColorKey: Int = getColumnIndexOrThrow(_stmt, "cat_colorKey")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "cat_isDefault")
        val _result: MutableList<TransactionWithCategory> = mutableListOf()
        while (_stmt.step()) {
          val _item: TransactionWithCategory
          val _tmpTransaction: TransactionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpUpiRef: String?
          if (_stmt.isNull(_columnIndexOfUpiRef)) {
            _tmpUpiRef = null
          } else {
            _tmpUpiRef = _stmt.getText(_columnIndexOfUpiRef)
          }
          val _tmpDedupeKey: String
          _tmpDedupeKey = _stmt.getText(_columnIndexOfDedupeKey)
          val _tmpAmountPaise: Long
          _tmpAmountPaise = _stmt.getLong(_columnIndexOfAmountPaise)
          val _tmpDirection: Direction
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDirection)
          _tmpDirection = __dbConverters.toDirection(_tmp)
          val _tmpPayeeName: String?
          if (_stmt.isNull(_columnIndexOfPayeeName)) {
            _tmpPayeeName = null
          } else {
            _tmpPayeeName = _stmt.getText(_columnIndexOfPayeeName)
          }
          val _tmpPayeeVpa: String?
          if (_stmt.isNull(_columnIndexOfPayeeVpa)) {
            _tmpPayeeVpa = null
          } else {
            _tmpPayeeVpa = _stmt.getText(_columnIndexOfPayeeVpa)
          }
          val _tmpBankCode: String
          _tmpBankCode = _stmt.getText(_columnIndexOfBankCode)
          val _tmpAccountLast4: String?
          if (_stmt.isNull(_columnIndexOfAccountLast4)) {
            _tmpAccountLast4 = null
          } else {
            _tmpAccountLast4 = _stmt.getText(_columnIndexOfAccountLast4)
          }
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpOccurredAt: Long
          _tmpOccurredAt = _stmt.getLong(_columnIndexOfOccurredAt)
          val _tmpSource: Source
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfSource)
          _tmpSource = __dbConverters.toSource(_tmp_1)
          val _tmpRawMessageId: Long?
          if (_stmt.isNull(_columnIndexOfRawMessageId)) {
            _tmpRawMessageId = null
          } else {
            _tmpRawMessageId = _stmt.getLong(_columnIndexOfRawMessageId)
          }
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          val _tmpUserEdited: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfUserEdited).toInt()
          _tmpUserEdited = _tmp_2 != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _tmpTransaction = TransactionEntity(_tmpId,_tmpUpiRef,_tmpDedupeKey,_tmpAmountPaise,_tmpDirection,_tmpPayeeName,_tmpPayeeVpa,_tmpBankCode,_tmpAccountLast4,_tmpCategoryId,_tmpOccurredAt,_tmpSource,_tmpRawMessageId,_tmpNote,_tmpUserEdited,_tmpCreatedAt,_tmpUpdatedAt)
          val _tmpCategory: CategoryEntity?
          if (!(_stmt.isNull(_columnIndexOfId_1) && _stmt.isNull(_columnIndexOfName) && _stmt.isNull(_columnIndexOfIconKey) && _stmt.isNull(_columnIndexOfColorKey) && _stmt.isNull(_columnIndexOfIsDefault))) {
            val _tmpId_1: Long
            _tmpId_1 = _stmt.getLong(_columnIndexOfId_1)
            val _tmpName: String
            _tmpName = _stmt.getText(_columnIndexOfName)
            val _tmpIconKey: String
            _tmpIconKey = _stmt.getText(_columnIndexOfIconKey)
            val _tmpColorKey: String
            _tmpColorKey = _stmt.getText(_columnIndexOfColorKey)
            val _tmpIsDefault: Boolean
            val _tmp_3: Int
            _tmp_3 = _stmt.getLong(_columnIndexOfIsDefault).toInt()
            _tmpIsDefault = _tmp_3 != 0
            _tmpCategory = CategoryEntity(_tmpId_1,_tmpName,_tmpIconKey,_tmpColorKey,_tmpIsDefault)
          } else {
            _tmpCategory = null
          }
          _item = TransactionWithCategory(_tmpTransaction,_tmpCategory)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllSnapshot(): List<TransactionEntity> {
    val _sql: String = "SELECT * FROM transactions ORDER BY occurredAt DESC, id DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUpiRef: Int = getColumnIndexOrThrow(_stmt, "upiRef")
        val _columnIndexOfDedupeKey: Int = getColumnIndexOrThrow(_stmt, "dedupeKey")
        val _columnIndexOfAmountPaise: Int = getColumnIndexOrThrow(_stmt, "amountPaise")
        val _columnIndexOfDirection: Int = getColumnIndexOrThrow(_stmt, "direction")
        val _columnIndexOfPayeeName: Int = getColumnIndexOrThrow(_stmt, "payeeName")
        val _columnIndexOfPayeeVpa: Int = getColumnIndexOrThrow(_stmt, "payeeVpa")
        val _columnIndexOfBankCode: Int = getColumnIndexOrThrow(_stmt, "bankCode")
        val _columnIndexOfAccountLast4: Int = getColumnIndexOrThrow(_stmt, "accountLast4")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfOccurredAt: Int = getColumnIndexOrThrow(_stmt, "occurredAt")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfRawMessageId: Int = getColumnIndexOrThrow(_stmt, "rawMessageId")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfUserEdited: Int = getColumnIndexOrThrow(_stmt, "userEdited")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<TransactionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TransactionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpUpiRef: String?
          if (_stmt.isNull(_columnIndexOfUpiRef)) {
            _tmpUpiRef = null
          } else {
            _tmpUpiRef = _stmt.getText(_columnIndexOfUpiRef)
          }
          val _tmpDedupeKey: String
          _tmpDedupeKey = _stmt.getText(_columnIndexOfDedupeKey)
          val _tmpAmountPaise: Long
          _tmpAmountPaise = _stmt.getLong(_columnIndexOfAmountPaise)
          val _tmpDirection: Direction
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDirection)
          _tmpDirection = __dbConverters.toDirection(_tmp)
          val _tmpPayeeName: String?
          if (_stmt.isNull(_columnIndexOfPayeeName)) {
            _tmpPayeeName = null
          } else {
            _tmpPayeeName = _stmt.getText(_columnIndexOfPayeeName)
          }
          val _tmpPayeeVpa: String?
          if (_stmt.isNull(_columnIndexOfPayeeVpa)) {
            _tmpPayeeVpa = null
          } else {
            _tmpPayeeVpa = _stmt.getText(_columnIndexOfPayeeVpa)
          }
          val _tmpBankCode: String
          _tmpBankCode = _stmt.getText(_columnIndexOfBankCode)
          val _tmpAccountLast4: String?
          if (_stmt.isNull(_columnIndexOfAccountLast4)) {
            _tmpAccountLast4 = null
          } else {
            _tmpAccountLast4 = _stmt.getText(_columnIndexOfAccountLast4)
          }
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpOccurredAt: Long
          _tmpOccurredAt = _stmt.getLong(_columnIndexOfOccurredAt)
          val _tmpSource: Source
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfSource)
          _tmpSource = __dbConverters.toSource(_tmp_1)
          val _tmpRawMessageId: Long?
          if (_stmt.isNull(_columnIndexOfRawMessageId)) {
            _tmpRawMessageId = null
          } else {
            _tmpRawMessageId = _stmt.getLong(_columnIndexOfRawMessageId)
          }
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          val _tmpUserEdited: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfUserEdited).toInt()
          _tmpUserEdited = _tmp_2 != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item = TransactionEntity(_tmpId,_tmpUpiRef,_tmpDedupeKey,_tmpAmountPaise,_tmpDirection,_tmpPayeeName,_tmpPayeeVpa,_tmpBankCode,_tmpAccountLast4,_tmpCategoryId,_tmpOccurredAt,_tmpSource,_tmpRawMessageId,_tmpNote,_tmpUserEdited,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeDailyTotals(fromMs: Long, toMs: Long): Flow<List<DailyTotalRow>> {
    val _sql: String = """
        |
        |        SELECT strftime('%Y-%m-%d', occurredAt / 1000, 'unixepoch', 'localtime') AS day,
        |               SUM(amountPaise) AS totalPaise,
        |               COUNT(*) AS count
        |        FROM transactions
        |        WHERE direction = 'DEBIT' AND occurredAt BETWEEN ? AND ?
        |        GROUP BY day
        |        ORDER BY day
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("transactions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, fromMs)
        _argIndex = 2
        _stmt.bindLong(_argIndex, toMs)
        val _columnIndexOfDay: Int = 0
        val _columnIndexOfTotalPaise: Int = 1
        val _columnIndexOfCount: Int = 2
        val _result: MutableList<DailyTotalRow> = mutableListOf()
        while (_stmt.step()) {
          val _item: DailyTotalRow
          val _tmpDay: String
          _tmpDay = _stmt.getText(_columnIndexOfDay)
          val _tmpTotalPaise: Long
          _tmpTotalPaise = _stmt.getLong(_columnIndexOfTotalPaise)
          val _tmpCount: Int
          _tmpCount = _stmt.getLong(_columnIndexOfCount).toInt()
          _item = DailyTotalRow(_tmpDay,_tmpTotalPaise,_tmpCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getDailyTotals(fromMs: Long, toMs: Long): List<DailyTotalRow> {
    val _sql: String = """
        |
        |        SELECT strftime('%Y-%m-%d', occurredAt / 1000, 'unixepoch', 'localtime') AS day,
        |               SUM(amountPaise) AS totalPaise,
        |               COUNT(*) AS count
        |        FROM transactions
        |        WHERE direction = 'DEBIT' AND occurredAt BETWEEN ? AND ?
        |        GROUP BY day
        |        ORDER BY day
        |        
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, fromMs)
        _argIndex = 2
        _stmt.bindLong(_argIndex, toMs)
        val _columnIndexOfDay: Int = 0
        val _columnIndexOfTotalPaise: Int = 1
        val _columnIndexOfCount: Int = 2
        val _result: MutableList<DailyTotalRow> = mutableListOf()
        while (_stmt.step()) {
          val _item: DailyTotalRow
          val _tmpDay: String
          _tmpDay = _stmt.getText(_columnIndexOfDay)
          val _tmpTotalPaise: Long
          _tmpTotalPaise = _stmt.getLong(_columnIndexOfTotalPaise)
          val _tmpCount: Int
          _tmpCount = _stmt.getLong(_columnIndexOfCount).toInt()
          _item = DailyTotalRow(_tmpDay,_tmpTotalPaise,_tmpCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeCategoryBreakdown(fromMs: Long, toMs: Long): Flow<List<CategoryBreakdownRow>> {
    val _sql: String = """
        |
        |        SELECT categoryId, SUM(amountPaise) AS totalPaise, COUNT(*) AS count
        |        FROM transactions
        |        WHERE direction = 'DEBIT' AND occurredAt BETWEEN ? AND ?
        |        GROUP BY categoryId
        |        ORDER BY totalPaise DESC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("transactions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, fromMs)
        _argIndex = 2
        _stmt.bindLong(_argIndex, toMs)
        val _columnIndexOfCategoryId: Int = 0
        val _columnIndexOfTotalPaise: Int = 1
        val _columnIndexOfCount: Int = 2
        val _result: MutableList<CategoryBreakdownRow> = mutableListOf()
        while (_stmt.step()) {
          val _item: CategoryBreakdownRow
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpTotalPaise: Long
          _tmpTotalPaise = _stmt.getLong(_columnIndexOfTotalPaise)
          val _tmpCount: Int
          _tmpCount = _stmt.getLong(_columnIndexOfCount).toInt()
          _item = CategoryBreakdownRow(_tmpCategoryId,_tmpTotalPaise,_tmpCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeTopPayees(
    fromMs: Long,
    toMs: Long,
    limit: Int,
  ): Flow<List<TopPayeeRow>> {
    val _sql: String = """
        |
        |        SELECT COALESCE(payeeName, payeeVpa, 'Unknown') AS payee,
        |               SUM(amountPaise) AS totalPaise,
        |               COUNT(*) AS count
        |        FROM transactions
        |        WHERE direction = 'DEBIT' AND occurredAt BETWEEN ? AND ?
        |        GROUP BY payee
        |        ORDER BY totalPaise DESC
        |        LIMIT ?
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("transactions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, fromMs)
        _argIndex = 2
        _stmt.bindLong(_argIndex, toMs)
        _argIndex = 3
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfPayee: Int = 0
        val _columnIndexOfTotalPaise: Int = 1
        val _columnIndexOfCount: Int = 2
        val _result: MutableList<TopPayeeRow> = mutableListOf()
        while (_stmt.step()) {
          val _item: TopPayeeRow
          val _tmpPayee: String
          _tmpPayee = _stmt.getText(_columnIndexOfPayee)
          val _tmpTotalPaise: Long
          _tmpTotalPaise = _stmt.getLong(_columnIndexOfTotalPaise)
          val _tmpCount: Int
          _tmpCount = _stmt.getLong(_columnIndexOfCount).toInt()
          _item = TopPayeeRow(_tmpPayee,_tmpTotalPaise,_tmpCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeDebitSum(fromMs: Long, toMs: Long): Flow<Long> {
    val _sql: String = """
        |
        |        SELECT COALESCE(SUM(amountPaise), 0)
        |        FROM transactions
        |        WHERE direction = 'DEBIT' AND occurredAt BETWEEN ? AND ?
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("transactions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, fromMs)
        _argIndex = 2
        _stmt.bindLong(_argIndex, toMs)
        val _result: Long
        if (_stmt.step()) {
          val _tmp: Long
          _tmp = _stmt.getLong(0)
          _result = _tmp
        } else {
          _result = 0L
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeEarliestDebitTime(): Flow<Long?> {
    val _sql: String = """
        |
        |        SELECT MIN(occurredAt)
        |        FROM transactions
        |        WHERE direction = 'DEBIT'
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("transactions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Long?
        if (_stmt.step()) {
          val _tmp: Long?
          if (_stmt.isNull(0)) {
            _tmp = null
          } else {
            _tmp = _stmt.getLong(0)
          }
          _result = _tmp
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findCandidateForEnrichment(
    amountPaise: Long,
    fromMs: Long,
    toMs: Long,
    targetMs: Long,
  ): TransactionEntity? {
    val _sql: String = """
        |
        |        SELECT * FROM transactions
        |        WHERE direction = 'DEBIT'
        |          AND amountPaise = ?
        |          AND occurredAt BETWEEN ? AND ?
        |          AND (payeeName IS NULL OR payeeName = '')
        |        ORDER BY ABS(occurredAt - ?) ASC
        |        LIMIT 1
        |        
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, amountPaise)
        _argIndex = 2
        _stmt.bindLong(_argIndex, fromMs)
        _argIndex = 3
        _stmt.bindLong(_argIndex, toMs)
        _argIndex = 4
        _stmt.bindLong(_argIndex, targetMs)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUpiRef: Int = getColumnIndexOrThrow(_stmt, "upiRef")
        val _columnIndexOfDedupeKey: Int = getColumnIndexOrThrow(_stmt, "dedupeKey")
        val _columnIndexOfAmountPaise: Int = getColumnIndexOrThrow(_stmt, "amountPaise")
        val _columnIndexOfDirection: Int = getColumnIndexOrThrow(_stmt, "direction")
        val _columnIndexOfPayeeName: Int = getColumnIndexOrThrow(_stmt, "payeeName")
        val _columnIndexOfPayeeVpa: Int = getColumnIndexOrThrow(_stmt, "payeeVpa")
        val _columnIndexOfBankCode: Int = getColumnIndexOrThrow(_stmt, "bankCode")
        val _columnIndexOfAccountLast4: Int = getColumnIndexOrThrow(_stmt, "accountLast4")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfOccurredAt: Int = getColumnIndexOrThrow(_stmt, "occurredAt")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfRawMessageId: Int = getColumnIndexOrThrow(_stmt, "rawMessageId")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfUserEdited: Int = getColumnIndexOrThrow(_stmt, "userEdited")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: TransactionEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpUpiRef: String?
          if (_stmt.isNull(_columnIndexOfUpiRef)) {
            _tmpUpiRef = null
          } else {
            _tmpUpiRef = _stmt.getText(_columnIndexOfUpiRef)
          }
          val _tmpDedupeKey: String
          _tmpDedupeKey = _stmt.getText(_columnIndexOfDedupeKey)
          val _tmpAmountPaise: Long
          _tmpAmountPaise = _stmt.getLong(_columnIndexOfAmountPaise)
          val _tmpDirection: Direction
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDirection)
          _tmpDirection = __dbConverters.toDirection(_tmp)
          val _tmpPayeeName: String?
          if (_stmt.isNull(_columnIndexOfPayeeName)) {
            _tmpPayeeName = null
          } else {
            _tmpPayeeName = _stmt.getText(_columnIndexOfPayeeName)
          }
          val _tmpPayeeVpa: String?
          if (_stmt.isNull(_columnIndexOfPayeeVpa)) {
            _tmpPayeeVpa = null
          } else {
            _tmpPayeeVpa = _stmt.getText(_columnIndexOfPayeeVpa)
          }
          val _tmpBankCode: String
          _tmpBankCode = _stmt.getText(_columnIndexOfBankCode)
          val _tmpAccountLast4: String?
          if (_stmt.isNull(_columnIndexOfAccountLast4)) {
            _tmpAccountLast4 = null
          } else {
            _tmpAccountLast4 = _stmt.getText(_columnIndexOfAccountLast4)
          }
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpOccurredAt: Long
          _tmpOccurredAt = _stmt.getLong(_columnIndexOfOccurredAt)
          val _tmpSource: Source
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfSource)
          _tmpSource = __dbConverters.toSource(_tmp_1)
          val _tmpRawMessageId: Long?
          if (_stmt.isNull(_columnIndexOfRawMessageId)) {
            _tmpRawMessageId = null
          } else {
            _tmpRawMessageId = _stmt.getLong(_columnIndexOfRawMessageId)
          }
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          val _tmpUserEdited: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfUserEdited).toInt()
          _tmpUserEdited = _tmp_2 != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = TransactionEntity(_tmpId,_tmpUpiRef,_tmpDedupeKey,_tmpAmountPaise,_tmpDirection,_tmpPayeeName,_tmpPayeeVpa,_tmpBankCode,_tmpAccountLast4,_tmpCategoryId,_tmpOccurredAt,_tmpSource,_tmpRawMessageId,_tmpNote,_tmpUserEdited,_tmpCreatedAt,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeUntaggedDebits(limit: Int): Flow<List<TransactionWithCategory>> {
    val _sql: String = """
        |
        |        SELECT t.*,
        |               c.id AS cat_id, c.name AS cat_name, c.iconKey AS cat_iconKey,
        |               c.colorKey AS cat_colorKey, c.isDefault AS cat_isDefault
        |        FROM transactions t
        |        LEFT JOIN categories c ON t.categoryId = c.id
        |        WHERE t.direction = 'DEBIT' AND t.userEdited = 0
        |        ORDER BY t.occurredAt DESC, t.id DESC
        |        LIMIT ?
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("transactions", "categories")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUpiRef: Int = getColumnIndexOrThrow(_stmt, "upiRef")
        val _columnIndexOfDedupeKey: Int = getColumnIndexOrThrow(_stmt, "dedupeKey")
        val _columnIndexOfAmountPaise: Int = getColumnIndexOrThrow(_stmt, "amountPaise")
        val _columnIndexOfDirection: Int = getColumnIndexOrThrow(_stmt, "direction")
        val _columnIndexOfPayeeName: Int = getColumnIndexOrThrow(_stmt, "payeeName")
        val _columnIndexOfPayeeVpa: Int = getColumnIndexOrThrow(_stmt, "payeeVpa")
        val _columnIndexOfBankCode: Int = getColumnIndexOrThrow(_stmt, "bankCode")
        val _columnIndexOfAccountLast4: Int = getColumnIndexOrThrow(_stmt, "accountLast4")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfOccurredAt: Int = getColumnIndexOrThrow(_stmt, "occurredAt")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfRawMessageId: Int = getColumnIndexOrThrow(_stmt, "rawMessageId")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfUserEdited: Int = getColumnIndexOrThrow(_stmt, "userEdited")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfId_1: Int = getColumnIndexOrThrow(_stmt, "cat_id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "cat_name")
        val _columnIndexOfIconKey: Int = getColumnIndexOrThrow(_stmt, "cat_iconKey")
        val _columnIndexOfColorKey: Int = getColumnIndexOrThrow(_stmt, "cat_colorKey")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "cat_isDefault")
        val _result: MutableList<TransactionWithCategory> = mutableListOf()
        while (_stmt.step()) {
          val _item: TransactionWithCategory
          val _tmpTransaction: TransactionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpUpiRef: String?
          if (_stmt.isNull(_columnIndexOfUpiRef)) {
            _tmpUpiRef = null
          } else {
            _tmpUpiRef = _stmt.getText(_columnIndexOfUpiRef)
          }
          val _tmpDedupeKey: String
          _tmpDedupeKey = _stmt.getText(_columnIndexOfDedupeKey)
          val _tmpAmountPaise: Long
          _tmpAmountPaise = _stmt.getLong(_columnIndexOfAmountPaise)
          val _tmpDirection: Direction
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfDirection)
          _tmpDirection = __dbConverters.toDirection(_tmp)
          val _tmpPayeeName: String?
          if (_stmt.isNull(_columnIndexOfPayeeName)) {
            _tmpPayeeName = null
          } else {
            _tmpPayeeName = _stmt.getText(_columnIndexOfPayeeName)
          }
          val _tmpPayeeVpa: String?
          if (_stmt.isNull(_columnIndexOfPayeeVpa)) {
            _tmpPayeeVpa = null
          } else {
            _tmpPayeeVpa = _stmt.getText(_columnIndexOfPayeeVpa)
          }
          val _tmpBankCode: String
          _tmpBankCode = _stmt.getText(_columnIndexOfBankCode)
          val _tmpAccountLast4: String?
          if (_stmt.isNull(_columnIndexOfAccountLast4)) {
            _tmpAccountLast4 = null
          } else {
            _tmpAccountLast4 = _stmt.getText(_columnIndexOfAccountLast4)
          }
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpOccurredAt: Long
          _tmpOccurredAt = _stmt.getLong(_columnIndexOfOccurredAt)
          val _tmpSource: Source
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfSource)
          _tmpSource = __dbConverters.toSource(_tmp_1)
          val _tmpRawMessageId: Long?
          if (_stmt.isNull(_columnIndexOfRawMessageId)) {
            _tmpRawMessageId = null
          } else {
            _tmpRawMessageId = _stmt.getLong(_columnIndexOfRawMessageId)
          }
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          val _tmpUserEdited: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfUserEdited).toInt()
          _tmpUserEdited = _tmp_2 != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _tmpTransaction = TransactionEntity(_tmpId,_tmpUpiRef,_tmpDedupeKey,_tmpAmountPaise,_tmpDirection,_tmpPayeeName,_tmpPayeeVpa,_tmpBankCode,_tmpAccountLast4,_tmpCategoryId,_tmpOccurredAt,_tmpSource,_tmpRawMessageId,_tmpNote,_tmpUserEdited,_tmpCreatedAt,_tmpUpdatedAt)
          val _tmpCategory: CategoryEntity?
          if (!(_stmt.isNull(_columnIndexOfId_1) && _stmt.isNull(_columnIndexOfName) && _stmt.isNull(_columnIndexOfIconKey) && _stmt.isNull(_columnIndexOfColorKey) && _stmt.isNull(_columnIndexOfIsDefault))) {
            val _tmpId_1: Long
            _tmpId_1 = _stmt.getLong(_columnIndexOfId_1)
            val _tmpName: String
            _tmpName = _stmt.getText(_columnIndexOfName)
            val _tmpIconKey: String
            _tmpIconKey = _stmt.getText(_columnIndexOfIconKey)
            val _tmpColorKey: String
            _tmpColorKey = _stmt.getText(_columnIndexOfColorKey)
            val _tmpIsDefault: Boolean
            val _tmp_3: Int
            _tmp_3 = _stmt.getLong(_columnIndexOfIsDefault).toInt()
            _tmpIsDefault = _tmp_3 != 0
            _tmpCategory = CategoryEntity(_tmpId_1,_tmpName,_tmpIconKey,_tmpColorKey,_tmpIsDefault)
          } else {
            _tmpCategory = null
          }
          _item = TransactionWithCategory(_tmpTransaction,_tmpCategory)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateCategory(
    id: Long,
    categoryId: Long?,
    updatedAt: Long,
  ) {
    val _sql: String = "UPDATE transactions SET categoryId = ?, userEdited = 1, updatedAt = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (categoryId == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindLong(_argIndex, categoryId)
        }
        _argIndex = 2
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 3
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: Long) {
    val _sql: String = "DELETE FROM transactions WHERE id = ?"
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
    val _sql: String = "DELETE FROM transactions"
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
