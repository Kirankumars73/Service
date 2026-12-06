package com.kiran.upitracker.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.entity.BankSenderEntity
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.MerchantRuleEntity
import com.kiran.upitracker.data.db.entity.RawMessageEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.RawStatus
import com.kiran.upitracker.domain.model.Source
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DatabaseEntitiesTest {

    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(AppDatabase.seedCallback())
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun seedData_populatesDefaultsOnCreate() = runBlocking {
        assertThat(db.categoryDao().getAll()).hasSize(8)
        assertThat(db.merchantRuleDao().getAllOrdered()).isNotEmpty()
        assertThat(db.bankSenderDao().getAll()).isNotEmpty()
    }

    @Test
    fun duplicateUpiRef_isIgnoredAndMultipleNullUpiRefsAreAllowed() = runBlocking {
        val now = 1_700_000_000_000L
        val first = TransactionEntity(
            upiRef = "123456789012",
            dedupeKey = "key-1",
            amountPaise = 25000L,
            direction = Direction.DEBIT,
            payeeName = "Swiggy",
            payeeVpa = "swiggy@icici",
            bankCode = "HDFCBK",
            accountLast4 = "1234",
            categoryId = 1L,
            occurredAt = now,
            source = Source.SMS,
            rawMessageId = null,
            note = null,
            createdAt = now,
            updatedAt = now,
        )
        val id1 = db.transactionDao().insert(first)
        val id2 = db.transactionDao().insert(first.copy(dedupeKey = "key-2"))
        assertThat(id1).isGreaterThan(0L)
        assertThat(id2).isEqualTo(-1L)

        // Two rows with upiRef = null and distinct dedupeKey are both accepted
        val null1 = db.transactionDao().insert(first.copy(upiRef = null, dedupeKey = "null-1"))
        val null2 = db.transactionDao().insert(first.copy(upiRef = null, dedupeKey = "null-2"))
        assertThat(null1).isGreaterThan(0L)
        assertThat(null2).isGreaterThan(0L)

        // Duplicate dedupeKey with different upiRef is ignored
        val dupDedupe = db.transactionDao().insert(first.copy(upiRef = "999999999999", dedupeKey = "key-1"))
        assertThat(dupDedupe).isEqualTo(-1L)
    }

    @Test
    fun deletingCategoryOrRawMessage_setsForeignKeyToNull() = runBlocking {
        val now = 1_700_000_000_000L
        val catId = db.categoryDao().insert(
            CategoryEntity(name = "Temp", iconKey = "star", colorKey = "other", isDefault = false)
        )
        val rawId = db.rawMessageDao().insert(
            RawMessageEntity(
                sender = "VM-HDFCBK-S",
                bankCode = "HDFCBK",
                body = "Rs 100 debited",
                bodyHash = "hash-1",
                receivedAt = now,
                status = RawStatus.PARSED,
                reason = null,
            )
        )
        val txnId = db.transactionDao().insert(
            TransactionEntity(
                upiRef = "111122223333",
                dedupeKey = "k-fk",
                amountPaise = 10000L,
                direction = Direction.DEBIT,
                payeeName = "Shop",
                payeeVpa = "shop@upi",
                bankCode = "HDFCBK",
                accountLast4 = "1234",
                categoryId = catId,
                occurredAt = now,
                source = Source.SMS,
                rawMessageId = rawId,
                note = null,
                createdAt = now,
                updatedAt = now,
            )
        )

        db.categoryDao().deleteById(catId)
        db.rawMessageDao().deleteById(rawId)

        val updated = db.transactionDao().getById(txnId)
        assertThat(updated).isNotNull()
        assertThat(updated!!.categoryId).isNull()
        assertThat(updated.rawMessageId).isNull()
    }

    @Test
    fun insert1000Transactions_andSupportingEntities_succeeds() = runBlocking {
        val base = 1_700_000_000_000L
        val rows = (1..1000).map { i ->
            TransactionEntity(
                upiRef = "10000000${i.toString().padStart(4, '0')}",
                dedupeKey = "bulk-$i",
                amountPaise = (i * 100).toLong(),
                direction = Direction.DEBIT,
                payeeName = "Merchant $i",
                payeeVpa = "m$i@upi",
                bankCode = "HDFCBK",
                accountLast4 = "1234",
                categoryId = ((i % 7) + 1).toLong(),
                occurredAt = base + i * 60_000L,
                source = Source.SMS,
                rawMessageId = null,
                note = null,
                createdAt = base,
                updatedAt = base,
            )
        }
        val ids = db.transactionDao().insertAll(rows)
        assertThat(ids).hasSize(1000)
        assertThat(db.transactionDao().getAllSnapshot()).hasSize(1000)

        db.merchantRuleDao().upsert(
            MerchantRuleEntity(pattern = "customshop", categoryId = 3L, priority = 500, isUserRule = true)
        )
        assertThat(db.merchantRuleDao().getAllOrdered().first().pattern).isEqualTo("customshop")

        db.bankSenderDao().upsert(BankSenderEntity(code = "TESTBK", displayName = "Test Bank", enabled = false))
        assertThat(db.bankSenderDao().getEnabledCodes()).doesNotContain("TESTBK")
    }
}
