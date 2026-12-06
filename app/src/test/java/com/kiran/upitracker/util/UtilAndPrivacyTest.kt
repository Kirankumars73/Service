package com.kiran.upitracker.util

import com.google.common.truth.Truth.assertThat
import com.kiran.upitracker.data.db.DbConverters
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.RawStatus
import com.kiran.upitracker.domain.model.Source
import org.junit.Test

class UtilAndPrivacyTest {

    @Test
    fun hashUtil_normalizesBodyHashesAndKeysConsistently() {
        // NFKC normalizes fullwidth characters & collapses whitespace
        val normalized = HashUtil.normalizeBody("  Ｒｓ．\u00A0 250.00   debited\n\tfrom  A/c  ")
        assertThat(normalized).isEqualTo("Rs. 250.00 debited from A/c")

        // bodyHash normalizes sender casing & trimming
        val h1 = HashUtil.bodyHash("  vm-hdfcbk-s ", 1_700_000_000_000L, normalized)
        val h2 = HashUtil.bodyHash("VM-HDFCBK-S", 1_700_000_000_000L, normalized)
        assertThat(h1).isEqualTo(h2)
        assertThat(h1).hasLength(64)

        // Known SHA-256 vector for "abc"
        assertThat(HashUtil.sha256("abc"))
            .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad")

        // normalizePayeeKey strips domain, digits, punctuation
        assertThat(HashUtil.normalizePayeeKey("Swiggy-42!", "swiggy42@icici")).isEqualTo("swiggy")
        assertThat(HashUtil.normalizePayeeKey(null, "chai.point99@okaxis")).isEqualTo("chai point")
        assertThat(HashUtil.normalizePayeeKey(null, null)).isEmpty()

        // computeDedupeKey distinguishes different upiRefs in same minute, while matching null upiRefs
        val nullRef1 = HashUtil.computeDedupeKey("HDFCBK", "1234", 25_000L, 60_000L, "Swiggy", null, null)
        val nullRef2 = HashUtil.computeDedupeKey("hdfcbk", "1234", 25_000L, 65_000L, "Swiggy 2", null, null)
        assertThat(nullRef1).isEqualTo(nullRef2)

        val refA = HashUtil.computeDedupeKey("HDFCBK", "1234", 25_000L, 60_000L, "Swiggy", null, "111111111111")
        val refB = HashUtil.computeDedupeKey("HDFCBK", "1234", 25_000L, 60_000L, "Swiggy", null, "222222222222")
        assertThat(refA).isNotEqualTo(refB)
    }

    @Test
    fun safeLogger_redactsAllDigits() {
        val redacted = SafeLogger.redact("Rs 250.50 debited from A/c XX1234 Ref 987654321098")
        assertThat(redacted).isEqualTo("Rs XXX.XX debited from A/c XXXXXX Ref XXXXXXXXXXXX")
        assertThat(redacted).doesNotContainMatch("\\d")
    }

    @Test
    fun dbConverters_roundTripAllEnumValues() {
        val converters = DbConverters()
        Direction.entries.forEach { dir ->
            assertThat(converters.toDirection(converters.fromDirection(dir))).isEqualTo(dir)
        }
        Source.entries.forEach { src ->
            assertThat(converters.toSource(converters.fromSource(src))).isEqualTo(src)
        }
        RawStatus.entries.forEach { status ->
            assertThat(converters.toRawStatus(converters.fromRawStatus(status))).isEqualTo(status)
        }
    }
}
