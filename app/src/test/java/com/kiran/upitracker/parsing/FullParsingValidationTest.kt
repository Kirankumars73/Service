package com.kiran.upitracker.parsing

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.MessageKind
import com.kiran.upitracker.domain.model.Money
import com.kiran.upitracker.parsing.banks.AxisBankParser
import com.kiran.upitracker.parsing.banks.HdfcBankParser
import com.kiran.upitracker.parsing.banks.IciciBankParser
import com.kiran.upitracker.parsing.banks.KotakBankParser
import com.kiran.upitracker.parsing.banks.SbiBankParser
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDateTime
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
class FullParsingValidationTest {

    private lateinit var db: AppDatabase
    private val classifier = DefaultMessageClassifier()
    private val hdfc = HdfcBankParser()
    private val sbi = SbiBankParser()
    private val icici = IciciBankParser()
    private val axis = AxisBankParser()
    private val kotak = KotakBankParser()
    private val generic = GenericUpiParser()
    private val registry = DefaultParserRegistry(setOf(hdfc, sbi, icici, axis, kotak), generic)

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
    fun allowlistBankSenderFilter_resolvesAndRefreshesFromDao() = runBlocking {
        val filter = AllowlistBankSenderFilter(db.bankSenderDao())
        assertThat(filter.resolveBankCode("VM-HDFCBK-S")).isEqualTo("HDFCBK")
        assertThat(filter.resolveBankCode("AX-SBIUPI")).isEqualTo("SBIUPI")
        assertThat(filter.resolveBankCode("AD-123456-S")).isNull()

        db.bankSenderDao().setEnabled("HDFCBK", false)
        filter.refresh()
        assertThat(filter.resolveBankCode("VM-HDFCBK-S")).isNull()

        db.bankSenderDao().enableAll()
        filter.refresh()
        assertThat(filter.resolveBankCode("VM-HDFCBK-S")).isEqualTo("HDFCBK")
    }

    @Test
    fun messageClassifier_coversAllKeywordsAndBlankInput() {
        assertThat(classifier.classify("")).isEqualTo(MessageKind.Other)
        assertThat(classifier.classify("   \n\t ")).isEqualTo(MessageKind.Other)

        // Mandate variants
        assertThat(classifier.classify("Standing instruction for UPI Rs 500 executed")).isEqualTo(MessageKind.Mandate)
        assertThat(classifier.classify("Auto-debit of Rs 299 via UPI scheduled")).isEqualTo(MessageKind.Mandate)
        assertThat(classifier.classify("E-mandate Rs 999 debited via UPI")).isEqualTo(MessageKind.Mandate)

        // Failed variants
        assertThat(classifier.classify("UPI txn of Rs 150 declined due to PIN")).isEqualTo(MessageKind.Failed)
        assertThat(classifier.classify("Your UPI payment of Rs 400 was unsuccessful")).isEqualTo(MessageKind.Failed)
        assertThat(classifier.classify("Rs 200 reversed to A/c via UPI")).isEqualTo(MessageKind.Failed)

        // Request variants
        assertThat(classifier.classify("friend@upi has requested Rs 500 via UPI")).isEqualTo(MessageKind.Request)
        assertThat(classifier.classify("Payment request of Rs 200 from shop@upi")).isEqualTo(MessageKind.Request)

        // Debit & Credit phrasing variants
        assertThat(classifier.classify("Paid Rs 180.00 to Cafe via UPI Ref 111122223333")).isEqualTo(MessageKind.UpiDebit)
        assertThat(classifier.classify("Transferred INR 500 via UPI to mom@okaxis")).isEqualTo(MessageKind.UpiDebit)
        assertThat(classifier.classify("Received ₹750.00 via UPI from friend@okicici")).isEqualTo(MessageKind.UpiCredit)
        assertThat(classifier.classify("One-time password for login is 884422")).isEqualTo(MessageKind.Otp)
    }

    @Test
    fun fieldExtractors_coversPayeeNameAllPatternsAndOccurredAtFormats() {
        val zone = ZoneId.of("Asia/Kolkata")
        val fallback = 1_700_000_000_000L

        // Date/time extraction across all supported formats
        val d1 = "INR 340.00 debited on 05-12-26 14:35:10 Info-UPI/P2M/678901234567/Zomato"
        val expected1 = LocalDateTime.of(2026, 12, 5, 14, 35, 10).atZone(zone).toInstant().toEpochMilli()
        assertThat(FieldExtractors.extractOccurredAt(d1, fallback, zone)).isEqualTo(expected1)

        val d2 = "Paid Rs 100 on 05/12/2026 at 09:15 via UPI"
        val expected2 = LocalDateTime.of(2026, 12, 5, 9, 15, 0).atZone(zone).toInstant().toEpochMilli()
        assertThat(FieldExtractors.extractOccurredAt(d2, fallback, zone)).isEqualTo(expected2)

        // Invalid date falls back cleanly without throwing
        assertThat(FieldExtractors.extractOccurredAt("Paid on 99-99-99 25:99", fallback, zone)).isEqualTo(fallback)
        assertThat(FieldExtractors.extractOccurredAt("No timestamp here", fallback, zone)).isEqualTo(fallback)

        // RRN / UTR / Txn Ref extraction
        assertThat(FieldExtractors.extractUpiRef("Paid Rs 50 via UPI RRN 123456789012")).isEqualTo("123456789012")
        assertThat(FieldExtractors.extractUpiRef("Paid Rs 50 via UPI UTR-998877665544")).isEqualTo("998877665544")
        assertThat(FieldExtractors.extractUpiRef("Paid Rs 50 via UPI Txn Ref: 112233445566")).isEqualTo("112233445566")

        // Payee name extraction patterns + VPA fallback + rejection of masked A/c
        assertThat(FieldExtractors.extractPayeeName("Paid Rs 100 to VPA zomato@icici (Zomato India) via UPI", "zomato@icici"))
            .isEqualTo("Zomato India")
        assertThat(FieldExtractors.extractPayeeName("Paid Rs 100 to Blue Tokai on 05-12-26", null))
            .isEqualTo("Blue Tokai")
        assertThat(FieldExtractors.extractPayeeName("Rs 100 credited from Rahul Sharma via UPI", null))
            .isEqualTo("Rahul Sharma")
        assertThat(FieldExtractors.extractPayeeName("Rs 100 debited to VPA shop123@upi", "shop123@upi"))
            .isEqualTo("shop123")
    }

    @Test
    fun bankParsersAndRegistry_coverCreditsMultilineSpecialCharsAndZeroRejection() {
        val now = 1_733_400_000_000L

        // HDFC multiline WITHOUT "HDFC" on From line must pick To line, not "A/C *1234"
        val hdfcNoBrandFrom = "Sent Rs.250.00\nFrom A/C *1234\nTo Joe's Cafe & Co.\nOn 05/12/26\nRef 111122223333"
        val hdfcParsed = hdfc.parse(hdfcNoBrandFrom, now, Direction.DEBIT)!!
        assertThat(hdfcParsed.payeeName).isEqualTo("Joe's Cafe & Co.")
        assertThat(hdfcParsed.amount).isEqualTo(Money(25_000L))
        assertThat(hdfcParsed.upiRef).isEqualTo("111122223333")

        // HDFC credit multiline picks From line
        val hdfcCredit = "Received Rs.500.00\nFrom Alice\nTo A/C *1234\nRef 222233334444"
        val hdfcCreditParsed = hdfc.parse(hdfcCredit, now, Direction.CREDIT)!!
        assertThat(hdfcCreditParsed.direction).isEqualTo(Direction.CREDIT)
        assertThat(hdfcCreditParsed.payeeName).isEqualTo("Alice")

        // SBI credit & missing ref
        val sbiBody = "Dear UPI user A/C X4321 credited by 750.50 on date 05Dec26 trf from Employer."
        val sbiParsed = sbi.parse(sbiBody, now, Direction.CREDIT)!!
        assertThat(sbiParsed.amount).isEqualTo(Money(75_050L))
        assertThat(sbiParsed.payeeName).isEqualTo("Employer")
        assertThat(sbiParsed.upiRef).isNull()

        // ICICI with VPA fallback & zero amount rejection
        val iciciCredit = "ICICI Bank Acct XX9012 credited with Rs 300.00 from friend@okaxis. UPI:333344445555"
        val iciciParsed = icici.parse(iciciCredit, now, Direction.CREDIT)!!
        assertThat(iciciParsed.payeeVpa).isEqualTo("friend@okaxis")
        assertThat(iciciParsed.upiRef).isEqualTo("333344445555")
        assertThat(icici.parse("ICICI Bank Acct XX9012 debited for Rs 0.00", now, Direction.DEBIT)).isNull()

        // Axis P2A format & Kotak credit
        val axisP2a = "INR 99.00 credited to A/c no. XX7788 Info-UPI/P2A/444455556666/Rohan Kumar."
        val axisParsed = axis.parse(axisP2a, now, Direction.CREDIT)!!
        assertThat(axisParsed.upiRef).isEqualTo("444455556666")
        assertThat(axisParsed.payeeName).isEqualTo("Rohan Kumar")

        val kotakBody = "Received Rs.150.00 in Kotak Bank AC X3344 from friend@ybl via UPI. UPI Ref 555566667777."
        val kotakParsed = kotak.parse(kotakBody, now, Direction.CREDIT)!!
        assertThat(kotakParsed.payeeVpa).isEqualTo("friend@ybl")
        assertThat(kotakParsed.payeeName).isEqualTo("friend")

        // Registry returns null for non-payment kinds, and uses generic fallback for unknown bank code
        assertThat(registry.parse("HDFCBK", "123456 is your OTP", now, MessageKind.Otp)).isNull()
        assertThat(registry.parse("FEDBNK", "Rs 400.00 debited via UPI to tea@upi Ref 666677778888", now, MessageKind.UpiDebit))
            .isNotNull()
        assertThat(generic.parse("Rs 0.00 debited via UPI", now, Direction.DEBIT)).isNull()
    }
}
