package com.kiran.upitracker.`data`.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.kiran.upitracker.`data`.db.dao.BankSenderDao
import com.kiran.upitracker.`data`.db.dao.BankSenderDao_Impl
import com.kiran.upitracker.`data`.db.dao.CategoryDao
import com.kiran.upitracker.`data`.db.dao.CategoryDao_Impl
import com.kiran.upitracker.`data`.db.dao.MerchantRuleDao
import com.kiran.upitracker.`data`.db.dao.MerchantRuleDao_Impl
import com.kiran.upitracker.`data`.db.dao.MonthlyPlanDao
import com.kiran.upitracker.`data`.db.dao.MonthlyPlanDao_Impl
import com.kiran.upitracker.`data`.db.dao.RawMessageDao
import com.kiran.upitracker.`data`.db.dao.RawMessageDao_Impl
import com.kiran.upitracker.`data`.db.dao.TransactionDao
import com.kiran.upitracker.`data`.db.dao.TransactionDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _transactionDao: Lazy<TransactionDao> = lazy {
    TransactionDao_Impl(this)
  }

  private val _rawMessageDao: Lazy<RawMessageDao> = lazy {
    RawMessageDao_Impl(this)
  }

  private val _categoryDao: Lazy<CategoryDao> = lazy {
    CategoryDao_Impl(this)
  }

  private val _merchantRuleDao: Lazy<MerchantRuleDao> = lazy {
    MerchantRuleDao_Impl(this)
  }

  private val _bankSenderDao: Lazy<BankSenderDao> = lazy {
    BankSenderDao_Impl(this)
  }

  private val _monthlyPlanDao: Lazy<MonthlyPlanDao> = lazy {
    MonthlyPlanDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(2, "160058b3be2a68b953be14fd94243948", "95d28be9017aa0e3b4577e81f7bd6bdf") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `transactions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `upiRef` TEXT, `dedupeKey` TEXT NOT NULL, `amountPaise` INTEGER NOT NULL, `direction` TEXT NOT NULL, `payeeName` TEXT, `payeeVpa` TEXT, `bankCode` TEXT NOT NULL, `accountLast4` TEXT, `categoryId` INTEGER, `occurredAt` INTEGER NOT NULL, `source` TEXT NOT NULL, `rawMessageId` INTEGER, `note` TEXT, `userEdited` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL , FOREIGN KEY(`rawMessageId`) REFERENCES `raw_messages`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_transactions_upiRef` ON `transactions` (`upiRef`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_transactions_dedupeKey` ON `transactions` (`dedupeKey`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_occurredAt` ON `transactions` (`occurredAt`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_categoryId` ON `transactions` (`categoryId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_rawMessageId` ON `transactions` (`rawMessageId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `raw_messages` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sender` TEXT NOT NULL, `bankCode` TEXT NOT NULL, `body` TEXT, `bodyHash` TEXT NOT NULL, `receivedAt` INTEGER NOT NULL, `status` TEXT NOT NULL, `reason` TEXT)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_raw_messages_bodyHash` ON `raw_messages` (`bodyHash`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_raw_messages_status` ON `raw_messages` (`status`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `categories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `iconKey` TEXT NOT NULL, `colorKey` TEXT NOT NULL, `isDefault` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `merchant_rules` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `pattern` TEXT NOT NULL, `categoryId` INTEGER NOT NULL, `priority` INTEGER NOT NULL, `isUserRule` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_merchant_rules_pattern` ON `merchant_rules` (`pattern`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `bank_senders` (`code` TEXT NOT NULL, `displayName` TEXT NOT NULL, `enabled` INTEGER NOT NULL, PRIMARY KEY(`code`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `monthly_budgets` (`monthKey` TEXT NOT NULL, `initialPaise` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`monthKey`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `monthly_allocations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `monthKey` TEXT NOT NULL, `categoryId` INTEGER NOT NULL, `allocatedPaise` INTEGER NOT NULL, FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_monthly_allocations_monthKey_categoryId` ON `monthly_allocations` (`monthKey`, `categoryId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_monthly_allocations_categoryId` ON `monthly_allocations` (`categoryId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '160058b3be2a68b953be14fd94243948')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `transactions`")
        connection.execSQL("DROP TABLE IF EXISTS `raw_messages`")
        connection.execSQL("DROP TABLE IF EXISTS `categories`")
        connection.execSQL("DROP TABLE IF EXISTS `merchant_rules`")
        connection.execSQL("DROP TABLE IF EXISTS `bank_senders`")
        connection.execSQL("DROP TABLE IF EXISTS `monthly_budgets`")
        connection.execSQL("DROP TABLE IF EXISTS `monthly_allocations`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsTransactions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTransactions.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("upiRef", TableInfo.Column("upiRef", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("dedupeKey", TableInfo.Column("dedupeKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("amountPaise", TableInfo.Column("amountPaise", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("direction", TableInfo.Column("direction", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("payeeName", TableInfo.Column("payeeName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("payeeVpa", TableInfo.Column("payeeVpa", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("bankCode", TableInfo.Column("bankCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("accountLast4", TableInfo.Column("accountLast4", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("categoryId", TableInfo.Column("categoryId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("occurredAt", TableInfo.Column("occurredAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("source", TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("rawMessageId", TableInfo.Column("rawMessageId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("note", TableInfo.Column("note", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("userEdited", TableInfo.Column("userEdited", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTransactions.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTransactions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysTransactions.add(TableInfo.ForeignKey("categories", "SET NULL", "NO ACTION", listOf("categoryId"), listOf("id")))
        _foreignKeysTransactions.add(TableInfo.ForeignKey("raw_messages", "SET NULL", "NO ACTION", listOf("rawMessageId"), listOf("id")))
        val _indicesTransactions: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesTransactions.add(TableInfo.Index("index_transactions_upiRef", true, listOf("upiRef"), listOf("ASC")))
        _indicesTransactions.add(TableInfo.Index("index_transactions_dedupeKey", true, listOf("dedupeKey"), listOf("ASC")))
        _indicesTransactions.add(TableInfo.Index("index_transactions_occurredAt", false, listOf("occurredAt"), listOf("ASC")))
        _indicesTransactions.add(TableInfo.Index("index_transactions_categoryId", false, listOf("categoryId"), listOf("ASC")))
        _indicesTransactions.add(TableInfo.Index("index_transactions_rawMessageId", false, listOf("rawMessageId"), listOf("ASC")))
        val _infoTransactions: TableInfo = TableInfo("transactions", _columnsTransactions, _foreignKeysTransactions, _indicesTransactions)
        val _existingTransactions: TableInfo = read(connection, "transactions")
        if (!_infoTransactions.equals(_existingTransactions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |transactions(com.kiran.upitracker.data.db.entity.TransactionEntity).
              | Expected:
              |""".trimMargin() + _infoTransactions + """
              |
              | Found:
              |""".trimMargin() + _existingTransactions)
        }
        val _columnsRawMessages: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsRawMessages.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRawMessages.put("sender", TableInfo.Column("sender", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRawMessages.put("bankCode", TableInfo.Column("bankCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRawMessages.put("body", TableInfo.Column("body", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRawMessages.put("bodyHash", TableInfo.Column("bodyHash", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRawMessages.put("receivedAt", TableInfo.Column("receivedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRawMessages.put("status", TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRawMessages.put("reason", TableInfo.Column("reason", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysRawMessages: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesRawMessages: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesRawMessages.add(TableInfo.Index("index_raw_messages_bodyHash", true, listOf("bodyHash"), listOf("ASC")))
        _indicesRawMessages.add(TableInfo.Index("index_raw_messages_status", false, listOf("status"), listOf("ASC")))
        val _infoRawMessages: TableInfo = TableInfo("raw_messages", _columnsRawMessages, _foreignKeysRawMessages, _indicesRawMessages)
        val _existingRawMessages: TableInfo = read(connection, "raw_messages")
        if (!_infoRawMessages.equals(_existingRawMessages)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |raw_messages(com.kiran.upitracker.data.db.entity.RawMessageEntity).
              | Expected:
              |""".trimMargin() + _infoRawMessages + """
              |
              | Found:
              |""".trimMargin() + _existingRawMessages)
        }
        val _columnsCategories: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCategories.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategories.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategories.put("iconKey", TableInfo.Column("iconKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategories.put("colorKey", TableInfo.Column("colorKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategories.put("isDefault", TableInfo.Column("isDefault", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCategories: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCategories: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoCategories: TableInfo = TableInfo("categories", _columnsCategories, _foreignKeysCategories, _indicesCategories)
        val _existingCategories: TableInfo = read(connection, "categories")
        if (!_infoCategories.equals(_existingCategories)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |categories(com.kiran.upitracker.data.db.entity.CategoryEntity).
              | Expected:
              |""".trimMargin() + _infoCategories + """
              |
              | Found:
              |""".trimMargin() + _existingCategories)
        }
        val _columnsMerchantRules: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMerchantRules.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMerchantRules.put("pattern", TableInfo.Column("pattern", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMerchantRules.put("categoryId", TableInfo.Column("categoryId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMerchantRules.put("priority", TableInfo.Column("priority", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMerchantRules.put("isUserRule", TableInfo.Column("isUserRule", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMerchantRules: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesMerchantRules: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesMerchantRules.add(TableInfo.Index("index_merchant_rules_pattern", true, listOf("pattern"), listOf("ASC")))
        val _infoMerchantRules: TableInfo = TableInfo("merchant_rules", _columnsMerchantRules, _foreignKeysMerchantRules, _indicesMerchantRules)
        val _existingMerchantRules: TableInfo = read(connection, "merchant_rules")
        if (!_infoMerchantRules.equals(_existingMerchantRules)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |merchant_rules(com.kiran.upitracker.data.db.entity.MerchantRuleEntity).
              | Expected:
              |""".trimMargin() + _infoMerchantRules + """
              |
              | Found:
              |""".trimMargin() + _existingMerchantRules)
        }
        val _columnsBankSenders: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsBankSenders.put("code", TableInfo.Column("code", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBankSenders.put("displayName", TableInfo.Column("displayName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBankSenders.put("enabled", TableInfo.Column("enabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysBankSenders: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesBankSenders: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoBankSenders: TableInfo = TableInfo("bank_senders", _columnsBankSenders, _foreignKeysBankSenders, _indicesBankSenders)
        val _existingBankSenders: TableInfo = read(connection, "bank_senders")
        if (!_infoBankSenders.equals(_existingBankSenders)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |bank_senders(com.kiran.upitracker.data.db.entity.BankSenderEntity).
              | Expected:
              |""".trimMargin() + _infoBankSenders + """
              |
              | Found:
              |""".trimMargin() + _existingBankSenders)
        }
        val _columnsMonthlyBudgets: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMonthlyBudgets.put("monthKey", TableInfo.Column("monthKey", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMonthlyBudgets.put("initialPaise", TableInfo.Column("initialPaise", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMonthlyBudgets.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMonthlyBudgets: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesMonthlyBudgets: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoMonthlyBudgets: TableInfo = TableInfo("monthly_budgets", _columnsMonthlyBudgets, _foreignKeysMonthlyBudgets, _indicesMonthlyBudgets)
        val _existingMonthlyBudgets: TableInfo = read(connection, "monthly_budgets")
        if (!_infoMonthlyBudgets.equals(_existingMonthlyBudgets)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |monthly_budgets(com.kiran.upitracker.data.db.entity.MonthlyBudgetEntity).
              | Expected:
              |""".trimMargin() + _infoMonthlyBudgets + """
              |
              | Found:
              |""".trimMargin() + _existingMonthlyBudgets)
        }
        val _columnsMonthlyAllocations: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMonthlyAllocations.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMonthlyAllocations.put("monthKey", TableInfo.Column("monthKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMonthlyAllocations.put("categoryId", TableInfo.Column("categoryId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMonthlyAllocations.put("allocatedPaise", TableInfo.Column("allocatedPaise", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMonthlyAllocations: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysMonthlyAllocations.add(TableInfo.ForeignKey("categories", "CASCADE", "NO ACTION", listOf("categoryId"), listOf("id")))
        val _indicesMonthlyAllocations: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesMonthlyAllocations.add(TableInfo.Index("index_monthly_allocations_monthKey_categoryId", true, listOf("monthKey", "categoryId"), listOf("ASC", "ASC")))
        _indicesMonthlyAllocations.add(TableInfo.Index("index_monthly_allocations_categoryId", false, listOf("categoryId"), listOf("ASC")))
        val _infoMonthlyAllocations: TableInfo = TableInfo("monthly_allocations", _columnsMonthlyAllocations, _foreignKeysMonthlyAllocations, _indicesMonthlyAllocations)
        val _existingMonthlyAllocations: TableInfo = read(connection, "monthly_allocations")
        if (!_infoMonthlyAllocations.equals(_existingMonthlyAllocations)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |monthly_allocations(com.kiran.upitracker.data.db.entity.MonthlyAllocationEntity).
              | Expected:
              |""".trimMargin() + _infoMonthlyAllocations + """
              |
              | Found:
              |""".trimMargin() + _existingMonthlyAllocations)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "transactions", "raw_messages", "categories", "merchant_rules", "bank_senders", "monthly_budgets", "monthly_allocations")
  }

  public override fun clearAllTables() {
    super.performClear(true, "transactions", "raw_messages", "categories", "merchant_rules", "bank_senders", "monthly_budgets", "monthly_allocations")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(TransactionDao::class, TransactionDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(RawMessageDao::class, RawMessageDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(CategoryDao::class, CategoryDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(MerchantRuleDao::class, MerchantRuleDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(BankSenderDao::class, BankSenderDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(MonthlyPlanDao::class, MonthlyPlanDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun transactionDao(): TransactionDao = _transactionDao.value

  public override fun rawMessageDao(): RawMessageDao = _rawMessageDao.value

  public override fun categoryDao(): CategoryDao = _categoryDao.value

  public override fun merchantRuleDao(): MerchantRuleDao = _merchantRuleDao.value

  public override fun bankSenderDao(): BankSenderDao = _bankSenderDao.value

  public override fun monthlyPlanDao(): MonthlyPlanDao = _monthlyPlanDao.value
}
