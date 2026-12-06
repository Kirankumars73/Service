package com.kiran.upitracker.export

import android.content.Context
import android.net.Uri
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity
import com.kiran.upitracker.data.repo.MetadataRepository
import com.kiran.upitracker.data.repo.TransactionRepository
import com.kiran.upitracker.domain.model.Money
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.BufferedWriter
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CsvExporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val metadataRepository: MetadataRepository,
) {
    suspend fun exportToUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val transactions = transactionRepository.getAllSnapshot()
            val categories = metadataRepository.observeCategories().first().associateBy { it.id }
            context.contentResolver.openOutputStream(uri)?.use { out ->
                writeCsv(out, transactions, categories)
            } ?: error("Unable to open output stream")
        }
    }

    fun writeCsv(
        outputStream: OutputStream,
        transactions: List<TransactionEntity>,
        categories: Map<Long, CategoryEntity>,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Int {
        // UTF-8 BOM ensures Excel / spreadsheets recognize ₹ and Unicode cleanly
        outputStream.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
        BufferedWriter(OutputStreamWriter(outputStream, StandardCharsets.UTF_8)).use { writer ->
            writer.write("Date,Time,Direction,AmountINR,DisplayAmount,Payee,VPA,Category,Bank,AccountLast4,UPIRef,Note")
            writer.newLine()

            val dateFmt = DateTimeFormatter.ISO_LOCAL_DATE.withZone(zoneId)
            val timeFmt = DateTimeFormatter.ISO_LOCAL_TIME.withZone(zoneId)

            for (txn in transactions) {
                val instant = Instant.ofEpochMilli(txn.occurredAt)
                val money = Money(txn.amountPaise)
                val categoryName = txn.categoryId?.let { categories[it]?.name } ?: "Other"
                val fields = listOf(
                    dateFmt.format(instant),
                    timeFmt.format(instant).substringBefore('.'),
                    txn.direction.name,
                    money.formatCsvDecimal(),
                    money.format(showPaise = true),
                    txn.payeeName.orEmpty(),
                    txn.payeeVpa.orEmpty(),
                    categoryName,
                    txn.bankCode,
                    txn.accountLast4.orEmpty(),
                    txn.upiRef.orEmpty(),
                    txn.note.orEmpty(),
                )
                writer.write(fields.joinToString(",") { escapeCsv(it) })
                writer.newLine()
            }
            writer.flush()
        }
        return transactions.size
    }

    companion object {
        fun escapeCsv(value: String): String {
            val needsQuotes = value.contains(',') ||
                value.contains('"') ||
                value.contains('\n') ||
                value.contains('\r')
            return if (!needsQuotes) {
                value
            } else {
                "\"${value.replace("\"", "\"\"")}\""
            }
        }
    }
}
