package com.kiran.upitracker.util

import java.security.MessageDigest
import java.text.Normalizer

object HashUtil {
    private val MULTI_SPACE = Regex("\\s+")

    fun normalizeBody(body: String): String {
        val nfkc = Normalizer.normalize(body, Normalizer.Form.NFKC)
        return nfkc.trim().replace(MULTI_SPACE, " ")
    }

    fun bodyHash(sender: String, receivedAt: Long, normalizedBody: String): String =
        sha256("${sender.trim().uppercase()}|$receivedAt|$normalizedBody")

    fun normalizePayeeKey(payeeName: String?, payeeVpa: String?): String {
        val raw = when {
            !payeeName.isNullOrBlank() -> payeeName
            !payeeVpa.isNullOrBlank() -> payeeVpa.substringBefore('@')
            else -> ""
        }
        return raw
            .lowercase()
            .substringBefore('@')
            .replace(Regex("[0-9]"), "")
            .replace(Regex("[^a-z\\s]"), " ")
            .replace(MULTI_SPACE, " ")
            .trim()
    }

    fun computeDedupeKey(
        bankCode: String,
        accountLast4: String?,
        amountPaise: Long,
        occurredAt: Long,
        payeeName: String?,
        payeeVpa: String?,
        upiRef: String? = null,
    ): String {
        val minuteBucket = occurredAt / 60_000L
        val payeeKey = normalizePayeeKey(payeeName, payeeVpa)
        val refSuffix = upiRef?.trim()?.takeIf { it.isNotEmpty() }?.let { "|REF|$it" }.orEmpty()
        return sha256("${bankCode.uppercase()}|${accountLast4.orEmpty()}|$amountPaise|$minuteBucket|$payeeKey$refSuffix")
    }

    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
