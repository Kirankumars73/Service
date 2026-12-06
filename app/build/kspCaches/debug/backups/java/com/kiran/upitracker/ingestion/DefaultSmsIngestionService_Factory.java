package com.kiran.upitracker.ingestion;

import com.kiran.upitracker.data.db.AppDatabase;
import com.kiran.upitracker.data.db.dao.RawMessageDao;
import com.kiran.upitracker.data.db.dao.TransactionDao;
import com.kiran.upitracker.data.settings.SettingsStore;
import com.kiran.upitracker.domain.Categorizer;
import com.kiran.upitracker.domain.DuplicateResolver;
import com.kiran.upitracker.parsing.BankSenderFilter;
import com.kiran.upitracker.parsing.MessageClassifier;
import com.kiran.upitracker.parsing.ParserRegistry;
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
public final class DefaultSmsIngestionService_Factory implements Factory<DefaultSmsIngestionService> {
  private final Provider<AppDatabase> dbProvider;

  private final Provider<TransactionDao> transactionDaoProvider;

  private final Provider<RawMessageDao> rawMessageDaoProvider;

  private final Provider<BankSenderFilter> bankSenderFilterProvider;

  private final Provider<MessageClassifier> messageClassifierProvider;

  private final Provider<ParserRegistry> parserRegistryProvider;

  private final Provider<DuplicateResolver> duplicateResolverProvider;

  private final Provider<Categorizer> categorizerProvider;

  private final Provider<SettingsStore> settingsStoreProvider;

  private final Provider<IngestionLogStore> ingestionLogStoreProvider;

  private DefaultSmsIngestionService_Factory(Provider<AppDatabase> dbProvider,
      Provider<TransactionDao> transactionDaoProvider,
      Provider<RawMessageDao> rawMessageDaoProvider,
      Provider<BankSenderFilter> bankSenderFilterProvider,
      Provider<MessageClassifier> messageClassifierProvider,
      Provider<ParserRegistry> parserRegistryProvider,
      Provider<DuplicateResolver> duplicateResolverProvider,
      Provider<Categorizer> categorizerProvider, Provider<SettingsStore> settingsStoreProvider,
      Provider<IngestionLogStore> ingestionLogStoreProvider) {
    this.dbProvider = dbProvider;
    this.transactionDaoProvider = transactionDaoProvider;
    this.rawMessageDaoProvider = rawMessageDaoProvider;
    this.bankSenderFilterProvider = bankSenderFilterProvider;
    this.messageClassifierProvider = messageClassifierProvider;
    this.parserRegistryProvider = parserRegistryProvider;
    this.duplicateResolverProvider = duplicateResolverProvider;
    this.categorizerProvider = categorizerProvider;
    this.settingsStoreProvider = settingsStoreProvider;
    this.ingestionLogStoreProvider = ingestionLogStoreProvider;
  }

  @Override
  public DefaultSmsIngestionService get() {
    return newInstance(dbProvider.get(), transactionDaoProvider.get(), rawMessageDaoProvider.get(), bankSenderFilterProvider.get(), messageClassifierProvider.get(), parserRegistryProvider.get(), duplicateResolverProvider.get(), categorizerProvider.get(), settingsStoreProvider.get(), ingestionLogStoreProvider.get());
  }

  public static DefaultSmsIngestionService_Factory create(Provider<AppDatabase> dbProvider,
      Provider<TransactionDao> transactionDaoProvider,
      Provider<RawMessageDao> rawMessageDaoProvider,
      Provider<BankSenderFilter> bankSenderFilterProvider,
      Provider<MessageClassifier> messageClassifierProvider,
      Provider<ParserRegistry> parserRegistryProvider,
      Provider<DuplicateResolver> duplicateResolverProvider,
      Provider<Categorizer> categorizerProvider, Provider<SettingsStore> settingsStoreProvider,
      Provider<IngestionLogStore> ingestionLogStoreProvider) {
    return new DefaultSmsIngestionService_Factory(dbProvider, transactionDaoProvider, rawMessageDaoProvider, bankSenderFilterProvider, messageClassifierProvider, parserRegistryProvider, duplicateResolverProvider, categorizerProvider, settingsStoreProvider, ingestionLogStoreProvider);
  }

  public static DefaultSmsIngestionService newInstance(AppDatabase db,
      TransactionDao transactionDao, RawMessageDao rawMessageDao, BankSenderFilter bankSenderFilter,
      MessageClassifier messageClassifier, ParserRegistry parserRegistry,
      DuplicateResolver duplicateResolver, Categorizer categorizer, SettingsStore settingsStore,
      IngestionLogStore ingestionLogStore) {
    return new DefaultSmsIngestionService(db, transactionDao, rawMessageDao, bankSenderFilter, messageClassifier, parserRegistry, duplicateResolver, categorizer, settingsStore, ingestionLogStore);
  }
}
