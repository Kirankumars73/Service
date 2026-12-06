package com.kiran.upitracker.domain

import com.kiran.upitracker.data.db.dao.MerchantRuleDao
import com.kiran.upitracker.data.db.entity.MerchantRuleEntity
import com.kiran.upitracker.util.HashUtil
import javax.inject.Inject
import javax.inject.Singleton

interface Categorizer {
    suspend fun categoryFor(payeeName: String?, payeeVpa: String?): Long?
    suspend fun learn(payeeKey: String, categoryId: Long)
}

@Singleton
class DefaultCategorizer @Inject constructor(
    private val merchantRuleDao: MerchantRuleDao,
) : Categorizer {

    override suspend fun categoryFor(payeeName: String?, payeeVpa: String?): Long? {
        val normalizedKey = HashUtil.normalizePayeeKey(payeeName, payeeVpa)
        val rawLower = buildString {
            if (!payeeName.isNullOrBlank()) append(payeeName.lowercase()).append(' ')
            if (!payeeVpa.isNullOrBlank()) append(payeeVpa.substringBefore('@').lowercase())
        }.trim()
        if (normalizedKey.isEmpty() && rawLower.isEmpty()) return null

        val rules = merchantRuleDao.getAllOrdered()
        for (rule in rules) {
            val pattern = rule.pattern.lowercase()
            if (pattern.isNotEmpty() && (normalizedKey.contains(pattern) || rawLower.contains(pattern))) {
                return rule.categoryId
            }
        }
        return null
    }

    override suspend fun learn(payeeKey: String, categoryId: Long) {
        val cleaned = HashUtil.normalizePayeeKey(payeeKey, null)
            .ifBlank { payeeKey.trim().lowercase() }
        if (cleaned.isBlank()) return
        merchantRuleDao.upsert(
            MerchantRuleEntity(
                pattern = cleaned,
                categoryId = categoryId,
                priority = USER_RULE_PRIORITY,
                isUserRule = true,
            )
        )
    }

    companion object {
        const val USER_RULE_PRIORITY = 1_000
    }
}
