package com.kiran.upitracker.data.repo;

import com.kiran.upitracker.data.db.AppDatabase;
import com.kiran.upitracker.data.db.dao.BankSenderDao;
import com.kiran.upitracker.data.db.dao.CategoryDao;
import com.kiran.upitracker.data.db.dao.MerchantRuleDao;
import com.kiran.upitracker.data.db.dao.MonthlyPlanDao;
import com.kiran.upitracker.data.db.dao.RawMessageDao;
import com.kiran.upitracker.data.db.dao.TransactionDao;
import com.kiran.upitracker.data.settings.SettingsStore;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class MetadataRepository_Factory implements Factory<MetadataRepository> {
  private final Provider<AppDatabase> dbProvider;

  private final Provider<CategoryDao> categoryDaoProvider;

  private final Provider<MerchantRuleDao> merchantRuleDaoProvider;

  private final Provider<BankSenderDao> bankSenderDaoProvider;

  private final Provider<TransactionDao> transactionDaoProvider;

  private final Provider<RawMessageDao> rawMessageDaoProvider;

  private final Provider<SettingsStore> settingsStoreProvider;

  private final Provider<MonthlyPlanDao> monthlyPlanDaoProvider;

  private MetadataRepository_Factory(Provider<AppDatabase> dbProvider,
      Provider<CategoryDao> categoryDaoProvider, Provider<MerchantRuleDao> merchantRuleDaoProvider,
      Provider<BankSenderDao> bankSenderDaoProvider,
      Provider<TransactionDao> transactionDaoProvider,
      Provider<RawMessageDao> rawMessageDaoProvider, Provider<SettingsStore> settingsStoreProvider,
      Provider<MonthlyPlanDao> monthlyPlanDaoProvider) {
    this.dbProvider = dbProvider;
    this.categoryDaoProvider = categoryDaoProvider;
    this.merchantRuleDaoProvider = merchantRuleDaoProvider;
    this.bankSenderDaoProvider = bankSenderDaoProvider;
    this.transactionDaoProvider = transactionDaoProvider;
    this.rawMessageDaoProvider = rawMessageDaoProvider;
    this.settingsStoreProvider = settingsStoreProvider;
    this.monthlyPlanDaoProvider = monthlyPlanDaoProvider;
  }

  @Override
  public MetadataRepository get() {
    return newInstance(dbProvider.get(), categoryDaoProvider.get(), merchantRuleDaoProvider.get(), bankSenderDaoProvider.get(), transactionDaoProvider.get(), rawMessageDaoProvider.get(), settingsStoreProvider.get(), monthlyPlanDaoProvider.get());
  }

  public static MetadataRepository_Factory create(Provider<AppDatabase> dbProvider,
      Provider<CategoryDao> categoryDaoProvider, Provider<MerchantRuleDao> merchantRuleDaoProvider,
      Provider<BankSenderDao> bankSenderDaoProvider,
      Provider<TransactionDao> transactionDaoProvider,
      Provider<RawMessageDao> rawMessageDaoProvider, Provider<SettingsStore> settingsStoreProvider,
      Provider<MonthlyPlanDao> monthlyPlanDaoProvider) {
    return new MetadataRepository_Factory(dbProvider, categoryDaoProvider, merchantRuleDaoProvider, bankSenderDaoProvider, transactionDaoProvider, rawMessageDaoProvider, settingsStoreProvider, monthlyPlanDaoProvider);
  }

  public static MetadataRepository newInstance(AppDatabase db, CategoryDao categoryDao,
      MerchantRuleDao merchantRuleDao, BankSenderDao bankSenderDao, TransactionDao transactionDao,
      RawMessageDao rawMessageDao, SettingsStore settingsStore, MonthlyPlanDao monthlyPlanDao) {
    return new MetadataRepository(db, categoryDao, merchantRuleDao, bankSenderDao, transactionDao, rawMessageDao, settingsStore, monthlyPlanDao);
  }
}
