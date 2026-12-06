package com.kiran.upitracker.app

import android.content.Context
import androidx.room.Room
import com.kiran.upitracker.data.db.AppDatabase
import com.kiran.upitracker.data.db.dao.BankSenderDao
import com.kiran.upitracker.data.db.dao.CategoryDao
import com.kiran.upitracker.data.db.dao.MerchantRuleDao
import com.kiran.upitracker.data.db.dao.MonthlyPlanDao
import com.kiran.upitracker.data.db.dao.RawMessageDao
import com.kiran.upitracker.data.db.dao.TransactionDao
import com.kiran.upitracker.data.settings.DataStoreSettingsStore
import com.kiran.upitracker.data.settings.SettingsStore
import com.kiran.upitracker.domain.Categorizer
import com.kiran.upitracker.domain.DefaultCategorizer
import com.kiran.upitracker.domain.DefaultDuplicateResolver
import com.kiran.upitracker.domain.DuplicateResolver
import com.kiran.upitracker.ingestion.ContentResolverSmsInboxReader
import com.kiran.upitracker.ingestion.DefaultSmsIngestionService
import com.kiran.upitracker.ingestion.IngestWorkScheduler
import com.kiran.upitracker.ingestion.SmsInboxReader
import com.kiran.upitracker.ingestion.SmsIngestionService
import com.kiran.upitracker.ingestion.WorkManagerIngestScheduler
import com.kiran.upitracker.parsing.AllowlistBankSenderFilter
import com.kiran.upitracker.parsing.BankParser
import com.kiran.upitracker.parsing.BankSenderFilter
import com.kiran.upitracker.parsing.DefaultMessageClassifier
import com.kiran.upitracker.parsing.DefaultParserRegistry
import com.kiran.upitracker.parsing.MessageClassifier
import com.kiran.upitracker.parsing.ParserRegistry
import com.kiran.upitracker.parsing.banks.AxisBankParser
import com.kiran.upitracker.parsing.banks.HdfcBankParser
import com.kiran.upitracker.parsing.banks.IciciBankParser
import com.kiran.upitracker.parsing.banks.KotakBankParser
import com.kiran.upitracker.parsing.banks.SbiBankParser
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DB_NAME)
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .addCallback(AppDatabase.seedCallback())
            .build()
    }

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideRawMessageDao(db: AppDatabase): RawMessageDao = db.rawMessageDao()

    @Provides
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideMerchantRuleDao(db: AppDatabase): MerchantRuleDao = db.merchantRuleDao()

    @Provides
    fun provideBankSenderDao(db: AppDatabase): BankSenderDao = db.bankSenderDao()

    @Provides
    fun provideMonthlyPlanDao(db: AppDatabase): MonthlyPlanDao = db.monthlyPlanDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindingsModule {

    @Binds
    abstract fun bindSettingsStore(impl: DataStoreSettingsStore): SettingsStore

    @Binds
    abstract fun bindBankSenderFilter(impl: AllowlistBankSenderFilter): BankSenderFilter

    @Binds
    abstract fun bindMessageClassifier(impl: DefaultMessageClassifier): MessageClassifier

    @Binds
    abstract fun bindParserRegistry(impl: DefaultParserRegistry): ParserRegistry

    @Binds
    abstract fun bindDuplicateResolver(impl: DefaultDuplicateResolver): DuplicateResolver

    @Binds
    abstract fun bindCategorizer(impl: DefaultCategorizer): Categorizer

    @Binds
    abstract fun bindSmsIngestionService(impl: DefaultSmsIngestionService): SmsIngestionService

    @Binds
    abstract fun bindIngestWorkScheduler(impl: WorkManagerIngestScheduler): IngestWorkScheduler

    @Binds
    abstract fun bindSmsInboxReader(impl: ContentResolverSmsInboxReader): SmsInboxReader

    @Binds
    @IntoSet
    abstract fun bindHdfcParser(impl: HdfcBankParser): BankParser

    @Binds
    @IntoSet
    abstract fun bindSbiParser(impl: SbiBankParser): BankParser

    @Binds
    @IntoSet
    abstract fun bindIciciParser(impl: IciciBankParser): BankParser

    @Binds
    @IntoSet
    abstract fun bindAxisParser(impl: AxisBankParser): BankParser

    @Binds
    @IntoSet
    abstract fun bindKotakParser(impl: KotakBankParser): BankParser
}
