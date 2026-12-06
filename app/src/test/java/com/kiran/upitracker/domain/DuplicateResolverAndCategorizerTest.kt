package com.kiran.upitracker.domain

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.model.ParsedTxn
import com.kiran.upitracker.domain.model.Source
import com.kiran.upitracker.util.HashUtil
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DuplicateResolverAndCategorizerTest {

    private lateinit var db: AppDatabase
    private lateinit var resolver: DuplicateResolver
    private lateinit var categorizer: Categorizer

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(AppDatabase.seedCallback())
            .build()
        resolver = DefaultDuplicateResolver(db.transactionDao())
        categorizer = DefaultCategorizer(db.merchantRuleDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun duplicateResolver_detectsUpiRefAndDedupeKeyAndHandlesConcurrency() = runBlocking {
        val now = 1_733_400_000_000L
        val txn1 = ParsedTxn(
            upiRef = "123456789012",
            amount = Money(25_000L),
            direction = Direction.DEBIT,
            payeeName = "Swiggy",
            payeeVpa = "swiggy@icici",
            accountLast4 = "1234",
            occurredAt = now,
        )
        val dedupe1 = HashUtil.computeDedupeKey("HDFCBK", "1234", 25_000L, now, "Swiggy", "swiggy@icici")
        db.transactionDao().insert(
            TransactionEntity(
                upiRef = txn1.upiRef,
                dedupeKey = dedupe1,
                amountPaise = txn1.amount.paise,
                direction = txn1.direction,
                payeeName = txn1.payeeName,
                payeeVpa = txn1.payeeVpa,
                bankCode = "HDFCBK",
                accountLast4 = txn1.accountLast4,
                categoryId = 1L,
                occurredAt = now,
                source = Source.SMS,
                rawMessageId = null,
                note = null,
                createdAt = now,
                updatedAt = now,
            )
        )

        // Same upiRef => duplicate
        assertThat(resolver.isDuplicate(txn1, "HDFCBK")).isTrue()

        // Different day, no upiRef => NOT duplicate
        val nextDayTxn = txn1.copy(upiRef = null, occurredAt = now + 86_400_000L)
        assertThat(resolver.isDuplicate(nextDayTxn, "HDFCBK")).isFalse()

        // Same minute, null upiRef, same amount & payee => duplicate via dedupeKey
        val nullRefSameMinute = txn1.copy(upiRef = null, occurredAt = now + 5_000L)
        assertThat(resolver.isDuplicate(nullRefSameMinute, "HDFCBK")).isTrue()

        // Same minute & amount & payee, DIFFERENT upiRef => dedupeKey differs only if DB allows;
        // note: per spec 4.3 dedupeKey doesn't include upiRef, and upiRef check runs first;
        // different amount is never duplicate:
        assertThat(resolver.isDuplicate(txn1.copy(upiRef = "999999999999", amount = Money(30_000L)), "HDFCBK")).isFalse()

        // Concurrent inserts of identical transaction -> exactly 1 row survives
        val raceKey = HashUtil.computeDedupeKey("ICICIB", "9999", 50_000L, now, "Zomato", null)
        val results = (1..8).map {
            async {
                db.transactionDao().insert(
                    TransactionEntity(
                        upiRef = "888877776666",
                        dedupeKey = raceKey,
                        amountPaise = 50_000L,
                        direction = Direction.DEBIT,
                        payeeName = "Zomato",
                        payeeVpa = null,
                        bankCode = "ICICIB",
                        accountLast4 = "9999",
                        categoryId = 1L,
                        occurredAt = now,
                        source = Source.SMS,
                        rawMessageId = null,
                        note = null,
                        createdAt = now,
                        updatedAt = now,
                    )
                )
            }
        }.awaitAll()
        assertThat(results.count { it > 0L }).isEqualTo(1)
    }

    @Test
    fun categorizer_respectsPriorityAndLearnsUserRules() = runBlocking {
        // Built-in rule: Swiggy -> Food (1)
        assertThat(categorizer.categoryFor("SWIGGY", "swiggy123@icici")).isEqualTo(1L)
        // Unknown payee -> null
        assertThat(categorizer.categoryFor("Local Tailor", null)).isNull()
        assertThat(categorizer.categoryFor("", null)).isNull()

        // User rule overrides built-in rule (e.g. reclassify Swiggy to Entertainment 5)
        categorizer.learn("Swiggy", 5L)
        assertThat(categorizer.categoryFor("Swiggy India", "swiggy@okicici")).isEqualTo(5L)

        // Learn rule for previously unknown payee
        categorizer.learn("Local Tailor 42", 3L)
        assertThat(categorizer.categoryFor("Local Tailor", null)).isEqualTo(3L)
    }
}
