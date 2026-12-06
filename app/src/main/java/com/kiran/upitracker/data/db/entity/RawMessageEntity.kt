package com.kiran.upitracker.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.kiran.upitracker.domain.model.RawStatus

@Entity(
    tableName = "raw_messages",
    indices = [
        Index(value = ["bodyHash"], unique = true),
        Index(value = ["status"]),
    ],
)
data class RawMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String,
    val bankCode: String,
    val body: String?,
    val bodyHash: String,
    val receivedAt: Long,
    val status: RawStatus,
    val reason: String?,
)
