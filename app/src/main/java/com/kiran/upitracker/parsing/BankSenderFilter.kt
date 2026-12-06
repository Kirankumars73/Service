package com.kiran.upitracker.parsing

import com.kiran.upitracker.data.db.dao.BankSenderDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

interface BankSenderFilter {
    fun bankCodeOf(sender: String): String?

    suspend fun resolveBankCode(sender: String): String? = bankCodeOf(sender)

    suspend fun refresh() = Unit
}

class StaticBankSenderFilter(
    private val enabledCodesProvider: () -> Set<String>,
) : BankSenderFilter {

    constructor(enabledCodes: Set<String>) : this({ enabledCodes })

    override fun bankCodeOf(sender: String): String? {
        val trimmed = sender.trim()
        if (trimmed.isEmpty() || trimmed.length > 32) return null
        if (trimmed.startsWith("+") || trimmed.all { it.isDigit() }) return null

        val upper = trimmed.uppercase()
        val parts = upper.split("-")
        val header = when (parts.size) {
            1 -> parts[0]
            2, 3 -> parts[1]
            else -> return null
        }

        if (!HEADER_REGEX.matches(header)) return null
        if (header.all { it.isDigit() }) return null

        return header.takeIf { it in enabledCodesProvider() }
    }

    companion object {
        private val HEADER_REGEX = Regex("^[A-Z0-9]{3,12}$")
    }
}

@Singleton
class AllowlistBankSenderFilter @Inject constructor(
    private val bankSenderDao: BankSenderDao,
) : BankSenderFilter {

    private val enabledCodes = AtomicReference<Set<String>?>(null)
    private val refreshMutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        bankSenderDao.observeEnabledCodes()
            .onEach { codes -> enabledCodes.set(codes.toSet()) }
            .launchIn(scope)
    }

    override fun bankCodeOf(sender: String): String? {
        val current = enabledCodes.get() ?: return null
        return StaticBankSenderFilter(current).bankCodeOf(sender)
    }

    override suspend fun resolveBankCode(sender: String): String? {
        if (enabledCodes.get() == null) {
            refresh()
        }
        return bankCodeOf(sender)
    }

    override suspend fun refresh() {
        refreshMutex.withLock {
            enabledCodes.set(bankSenderDao.getEnabledCodes().toSet())
        }
    }
}
