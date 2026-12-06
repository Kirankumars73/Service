package com.kiran.upitracker.ingestion

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.kiran.upitracker.R
import com.kiran.upitracker.app.MainActivity
import com.kiran.upitracker.data.db.dao.TransactionDao
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.Money
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentTagNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transactionDao: TransactionDao,
) {
    suspend fun notifyIfDebitSaved(transactionId: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val txn = transactionDao.getById(transactionId) ?: return
        if (txn.direction != Direction.DEBIT) return

        ensureChannel()

        val payee = txn.payeeName?.takeIf { it.isNotBlank() }
            ?: txn.payeeVpa?.takeIf { it.isNotBlank() }
            ?: txn.bankCode
        val amountFormatted = Money(txn.amountPaise).formatSmart()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_TAG_TRANSACTION_ID, transactionId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            transactionId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Spent $amountFormatted · $payee")
            .setContentText("Tap to tag category (Groceries, Enjoyment, etc.)")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(transactionId.toInt(), notification)
        }
    }

    private fun ensureChannel() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Payment Tagging",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Prompts to tag newly captured UPI payments"
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "upi_payment_tag"
    }
}
