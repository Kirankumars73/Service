package com.kiran.upitracker.parsing

import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.MessageKind
import com.kiran.upitracker.parsing.banks.AxisBankParser
import com.kiran.upitracker.parsing.banks.HdfcBankParser
import com.kiran.upitracker.parsing.banks.IciciBankParser
import com.kiran.upitracker.parsing.banks.KotakBankParser
import com.kiran.upitracker.parsing.banks.SbiBankParser
import org.json.JSONObject
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BankParsersAndGenericTest {

    private val classifier = DefaultMessageClassifier()
    private val generic = GenericUpiParser()
    private val parsers: Set<BankParser> = setOf(
        HdfcBankParser(),
        SbiBankParser(),
        IciciBankParser(),
        AxisBankParser(),
        KotakBankParser(),
    )
    private val registry = DefaultParserRegistry(parsers, generic)

    private val fixturePaths = listOf(
        "HDFCBK" to "01",
        "HDFCBK" to "02",
        "SBIUPI" to "01",
        "ICICIB" to "01",
        "AXISBK" to "01",
        "KOTAKB" to "01",
    )

    @Test
    fun allBankFixtures_parseMatchingExpectedJson() {
        val receivedAt = 1_733_400_000_000L
        for ((bankCode, name) in fixturePaths) {
            val txt = loadResource("sms/$bankCode/$name.txt")
            val expectedJson = JSONObject(loadResource("sms/$bankCode/$name.expected.json"))

            val kind = classifier.classify(txt)
            assertThat(kind).isEqualTo(MessageKind.UpiDebit)

            val parsed = registry.parse(bankCode, txt, receivedAt, kind)
            assertThat(parsed).isNotNull()
            assertThat(parsed!!.amount.paise).isEqualTo(expectedJson.getLong("amountPaise"))
            assertThat(parsed.upiRef).isEqualTo(expectedJson.getString("upiRef"))
            assertThat(parsed.accountLast4).isEqualTo(expectedJson.getString("accountLast4"))
            assertThat(parsed.payeeName).isEqualTo(expectedJson.getString("payee"))
        }
    }

    @Test
    fun genericParser_neverReturnsWrongAmountAcrossFixtures() {
        val receivedAt = 1_733_400_000_000L
        for ((bankCode, name) in fixturePaths) {
            val txt = loadResource("sms/$bankCode/$name.txt")
            val expectedJson = JSONObject(loadResource("sms/$bankCode/$name.expected.json"))
            val parsed = generic.parse(txt, receivedAt, Direction.DEBIT)
            if (parsed != null) {
                assertThat(parsed.amount.paise).isEqualTo(expectedJson.getLong("amountPaise"))
            }
        }
    }

    @Test
    fun genericParser_returnsNullWhenAmountMissing() {
        val body = "Debited from A/c XX1234 via UPI to shop@upi. Ref 123456789012."
        assertThat(generic.parse(body, 1_733_400_000_000L, Direction.DEBIT)).isNull()
    }

    private fun loadResource(path: String): String {
        val stream = requireNotNull(javaClass.classLoader?.getResourceAsStream(path)) {
            "Missing fixture: $path"
        }
        return stream.bufferedReader().use { it.readText() }
    }
}
