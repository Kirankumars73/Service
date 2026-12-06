package com.kiran.upitracker.domain

import com.kiran.upitracker.data.db.dao.TransactionDao
import com.kiran.upitracker.domain.model.ParsedTxn
import com.kiran.upitracker.util.HashUtil
import javax.inject.Inject
import javax.inject.Singleton

interface DuplicateResolver {
    suspend fun isDuplicate(txn: ParsedTxn, bankCode: String): Boolean
}

@Singleton
class DefaultDuplicateResolver @Inject constructor(
    private val transactionDao: TransactionDao,
) : DuplicateResolver {

    override suspend fun isDuplicate(txn: ParsedTxn, bankCode: String): Boolean {
        if (!txn.upiRef.isNullOrBlank()) {
            return transactionDao.existsByUpiRef(txn.upiRef)
        }
        val dedupeKey = HashUtil.computeDedupeKey(
            bankCode = bankCode,
            accountLast4 = txn.accountLast4,
            amountPaise = txn.amount.paise,
            occurredAt = txn.occurredAt,
            payeeName = txn.payeeName,
            payeeVpa = txn.payeeVpa,
            upiRef = null,
        )
        return transactionDao.existsByDedupeKey(dedupeKey)
    }
}
