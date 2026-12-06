package com.kiran.upitracker.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "monthly_budgets")
data class MonthlyBudgetEntity(
    @PrimaryKey val monthKey: String,
    val initialPaise: Long,
    val updatedAt: Long,
)

@Entity(
    tableName = "monthly_allocations",
    indices = [
        Index(value = ["monthKey", "categoryId"], unique = true),
        Index(value = ["categoryId"]),
    ],
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class MonthlyAllocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val monthKey: String,
    val categoryId: Long,
    val allocatedPaise: Long,
)
