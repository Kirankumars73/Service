package com.kiran.upitracker.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kiran.upitracker.data.db.dao.BankSenderDao
import com.kiran.upitracker.data.db.dao.CategoryDao
import com.kiran.upitracker.data.db.dao.MerchantRuleDao
import com.kiran.upitracker.data.db.dao.MonthlyPlanDao
import com.kiran.upitracker.data.db.dao.RawMessageDao
import com.kiran.upitracker.data.db.dao.TransactionDao
import com.kiran.upitracker.data.db.entity.BankSenderEntity
import com.kiran.upitracker.data.db.entity.CategoryEntity
import com.kiran.upitracker.data.db.entity.MerchantRuleEntity
import com.kiran.upitracker.data.db.entity.MonthlyAllocationEntity
import com.kiran.upitracker.data.db.entity.MonthlyBudgetEntity
import com.kiran.upitracker.data.db.entity.RawMessageEntity
import com.kiran.upitracker.data.db.entity.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        RawMessageEntity::class,
        CategoryEntity::class,
        MerchantRuleEntity::class,
        BankSenderEntity::class,
        MonthlyBudgetEntity::class,
        MonthlyAllocationEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(DbConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun rawMessageDao(): RawMessageDao
    abstract fun categoryDao(): CategoryDao
    abstract fun merchantRuleDao(): MerchantRuleDao
    abstract fun bankSenderDao(): BankSenderDao
    abstract fun monthlyPlanDao(): MonthlyPlanDao

    companion object {
        const val DB_NAME = "upi_tracker.db"

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `monthly_budgets` (
                        `monthKey` TEXT NOT NULL,
                        `initialPaise` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`monthKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `monthly_allocations` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `monthKey` TEXT NOT NULL,
                        `categoryId` INTEGER NOT NULL,
                        `allocatedPaise` INTEGER NOT NULL,
                        FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_monthly_allocations_monthKey_categoryId` ON `monthly_allocations` (`monthKey`, `categoryId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_monthly_allocations_categoryId` ON `monthly_allocations` (`categoryId`)"
                )
            }
        }

        fun seedCallback(): Callback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                SeedData.seedDatabase(db)
            }
        }
    }
}
