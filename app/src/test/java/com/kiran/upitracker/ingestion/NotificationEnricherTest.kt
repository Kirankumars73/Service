package com.kiran.upitracker.ingestion

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.domain.DefaultCategorizer
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.domain.model.Source
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NotificationEnricherTest {

    private lateinit var db: AppDatabase
    private lateinit var processor: NotificationEnrichmentProcessor

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(AppDatabase.seedCallback())
            .build()
        processor = NotificationEnrichmentProcessor(
            transactionDao = db.transactionDao(),
            categorizer = DefaultCategorizer(db.merchantRuleDao()),
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun gpayParser_parsesSupportedFormatsAndRejectsUnrecognizedText() {
        val p1 = GPayNotificationParser.parse("Paid ₹420 to Swiggy", "Paid via HDFC Bank")
        assertThat(p1).isEqualTo(EnrichedNotificationPayee(Money(42_000L), "Swiggy"))

        val p2 = GPayNotificationParser.parse("Google Pay", "You paid Rs. 1,250.50 to Chai Point via UPI")
        assertThat(p2).isEqualTo(EnrichedNotificationPayee(Money(125_050L), "Chai Point"))

        // Format change / promo / request must return null and never crash
        assertThat(GPayNotificationParser.parse("Cashback unlocked!", "Win ₹100 on your next transfer")).isNull()
        assertThat(GPayNotificationParser.parse("Payment request", "Alex requested ₹500")).isNull()
        assertThat(GPayNotificationParser.parse(null, null)).isNull()
    }

    @Test
    fun enrichFromNotification_fillsPayeeNameAndCategoryOnClosestMatch() = runBlocking {
        val baseTime = 1_765_000_000_000L
        val olderId = db.transactionDao().insert(
            txn(upiRef = "111111111111", key = "k1", amountPaise = 42_000L, at = baseTime - 240_000L, payeeName = null)
        )
        val closerId = db.transactionDao().insert(
            txn(upiRef = "222222222222", key = "k2", amountPaise = 42_000L, at = baseTime - 15_000L, payeeName = null)
        )

        val matchedId = processor.enrichFromNotification(
            packageName = GPayNotificationParser.GPAY_PACKAGE,
            title = "Paid ₹420 to Swiggy",
            text = null,
            postedAtMs = baseTime,
        )

        assertThat(matchedId).isEqualTo(closerId)
        val updatedCloser = db.transactionDao().getById(closerId)!!
        assertThat(updatedCloser.payeeName).isEqualTo("Swiggy")
        assertThat(updatedCloser.categoryId).isEqualTo(1L) // Food category seeded as id 1
        assertThat(db.transactionDao().getById(olderId)!!.payeeName).isNull()
    }

    @Test
    fun enrichFromNotification_ignoresWhenBeforeSmsNonGpayOrAlreadyNamed() = runBlocking {
        val baseTime = 1_765_000_000_000L

        // Arrives before SMS (no matching transaction) -> must NOT create a transaction
        val beforeSms = processor.enrichFromNotification(
            packageName = GPayNotificationParser.GPAY_PACKAGE,
            title = "Paid ₹250 to Blue Tokai",
            text = null,
            postedAtMs = baseTime,
        )
        assertThat(beforeSms).isNull()
        assertThat(db.transactionDao().getAllSnapshot()).isEmpty()

        // Existing transaction with payeeName already present is untouched
        val existingId = db.transactionDao().insert(
            txn(upiRef = "333333333333", key = "k3", amountPaise = 25_000L, at = baseTime, payeeName = "Existing Merchant")
        )
        assertThat(
            processor.enrichFromNotification(
                packageName = "com.other.app",
                title = "Paid ₹250 to Blue Tokai",
                text = null,
                postedAtMs = baseTime,
            )
        ).isNull()
        assertThat(
            processor.enrichFromNotification(
                packageName = GPayNotificationParser.GPAY_PACKAGE,
                title = "Paid ₹250 to Blue Tokai",
                text = null,
                postedAtMs = baseTime,
            )
        ).isNull()
        assertThat(db.transactionDao().getById(existingId)!!.payeeName).isEqualTo("Existing Merchant")
    }

    private fun txn(
        upiRef: String,
        key: String,
        amountPaise: Long,
        at: Long,
        payeeName: String?,
    ) = TransactionEntity(
        upiRef = upiRef,
        dedupeKey = key,
        amountPaise = amountPaise,
        direction = Direction.DEBIT,
        payeeName = payeeName,
        payeeVpa = null,
        bankCode = "HDFCBK",
        accountLast4 = "1234",
        categoryId = null,
        occurredAt = at,
        source = Source.SMS,
        rawMessageId = null,
        note = null,
        createdAt = at,
        updatedAt = at,
    )
}
