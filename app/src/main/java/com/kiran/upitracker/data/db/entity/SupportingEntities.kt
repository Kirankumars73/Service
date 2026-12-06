package com.kiran.upitracker.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String,
    val colorKey: String,
    val isDefault: Boolean,
)

@Entity(
    tableName = "merchant_rules",
    indices = [Index(value = ["pattern"], unique = true)],
)
data class MerchantRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pattern: String,
    val categoryId: Long,
    val priority: Int,
    val isUserRule: Boolean,
)

@Entity(tableName = "bank_senders")
data class BankSenderEntity(
    @PrimaryKey val code: String,
    val displayName: String,
    val enabled: Boolean,
)
