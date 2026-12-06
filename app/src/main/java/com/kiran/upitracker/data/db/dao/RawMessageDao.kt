package com.kiran.upitracker.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kiran.upitracker.data.db.entity.RawMessageEntity
import com.kiran.upitracker.domain.model.RawStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface RawMessageDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(rawMessage: RawMessageEntity): Long

    @Query("SELECT EXISTS(SELECT 1 FROM raw_messages WHERE bodyHash = :bodyHash)")
    suspend fun existsByBodyHash(bodyHash: String): Boolean

    @Query("SELECT * FROM raw_messages WHERE id = :id")
    suspend fun getById(id: Long): RawMessageEntity?

    @Query("SELECT COUNT(*) FROM raw_messages WHERE status = 'NEEDS_REVIEW'")
    fun observeReviewCount(): Flow<Int>

    @Query("SELECT * FROM raw_messages WHERE status = 'NEEDS_REVIEW' ORDER BY receivedAt DESC, id DESC")
    fun observeReviewItems(): Flow<List<RawMessageEntity>>

    @Query("UPDATE raw_messages SET status = :status, body = :body, reason = :reason WHERE id = :id")
    suspend fun updateResolution(id: Long, status: RawStatus, body: String?, reason: String?)

    @Query("DELETE FROM raw_messages WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM raw_messages")
    suspend fun deleteAll()
}
