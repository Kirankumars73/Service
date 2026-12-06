package com.kiran.upitracker.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kiran.upitracker.data.db.entity.BankSenderEntity
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.MerchantRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<CategoryEntity>): List<Long>

    @Query("SELECT * FROM categories ORDER BY id ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY id ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): CategoryEntity?

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface MerchantRuleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rule: MerchantRuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(rules: List<MerchantRuleEntity>)

    @Query("SELECT * FROM merchant_rules ORDER BY isUserRule DESC, priority DESC, id ASC")
    suspend fun getAllOrdered(): List<MerchantRuleEntity>

    @Query("SELECT * FROM merchant_rules ORDER BY isUserRule DESC, priority DESC, id ASC")
    fun observeAllOrdered(): Flow<List<MerchantRuleEntity>>

    @Query("DELETE FROM merchant_rules WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM merchant_rules WHERE isUserRule = 1")
    suspend fun deleteUserRules()

    @Query("DELETE FROM merchant_rules")
    suspend fun deleteAll()
}

@Dao
interface BankSenderDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(senders: List<BankSenderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(sender: BankSenderEntity)

    @Query("SELECT * FROM bank_senders ORDER BY displayName ASC")
    fun observeAll(): Flow<List<BankSenderEntity>>

    @Query("SELECT * FROM bank_senders ORDER BY displayName ASC")
    suspend fun getAll(): List<BankSenderEntity>

    @Query("SELECT code FROM bank_senders WHERE enabled = 1")
    fun observeEnabledCodes(): Flow<List<String>>

    @Query("SELECT code FROM bank_senders WHERE enabled = 1")
    suspend fun getEnabledCodes(): List<String>

    @Query("UPDATE bank_senders SET enabled = :enabled WHERE code = :code")
    suspend fun setEnabled(code: String, enabled: Boolean)

    @Query("UPDATE bank_senders SET enabled = 1")
    suspend fun enableAll()

    @Query("DELETE FROM bank_senders")
    suspend fun deleteAll()
}
