package com.kiran.upitracker.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Source

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["upiRef"], unique = true),
        Index(value = ["dedupeKey"], unique = true),
        Index(value = ["occurredAt"]),
        Index(value = ["categoryId"]),
        Index(value = ["rawMessageId"]),
    ],
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = RawMessageEntity::class,
            parentColumns = ["id"],
            childColumns = ["rawMessageId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val upiRef: String?,
    val dedupeKey: String,
    val amountPaise: Long,
    val direction: Direction,
    val payeeName: String?,
    val payeeVpa: String?,
    val bankCode: String,
    val accountLast4: String?,
    val categoryId: Long?,
    val occurredAt: Long,
    val source: Source,
    val rawMessageId: Long?,
    val note: String?,
    val userEdited: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
)
