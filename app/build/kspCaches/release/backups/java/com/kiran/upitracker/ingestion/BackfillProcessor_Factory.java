package com.kiran.upitracker.ingestion;

import com.kiran.upitracker.data.settings.SettingsStore;
import com.kiran.upitracker.parsing.BankSenderFilter;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class BackfillProcessor_Factory implements Factory<BackfillProcessor> {
  private final Provider<SmsInboxReader> smsInboxReaderProvider;

  private final Provider<BankSenderFilter> bankSenderFilterProvider;

  private final Provider<SmsIngestionService> ingestionServiceProvider;

  private final Provider<SettingsStore> settingsStoreProvider;

  private BackfillProcessor_Factory(Provider<SmsInboxReader> smsInboxReaderProvider,
      Provider<BankSenderFilter> bankSenderFilterProvider,
      Provider<SmsIngestionService> ingestionServiceProvider,
      Provider<SettingsStore> settingsStoreProvider) {
    this.smsInboxReaderProvider = smsInboxReaderProvider;
    this.bankSenderFilterProvider = bankSenderFilterProvider;
    this.ingestionServiceProvider = ingestionServiceProvider;
    this.settingsStoreProvider = settingsStoreProvider;
  }

  @Override
  public BackfillProcessor get() {
    return newInstance(smsInboxReaderProvider.get(), bankSenderFilterProvider.get(), ingestionServiceProvider.get(), settingsStoreProvider.get());
  }

  public static BackfillProcessor_Factory create(Provider<SmsInboxReader> smsInboxReaderProvider,
      Provider<BankSenderFilter> bankSenderFilterProvider,
      Provider<SmsIngestionService> ingestionServiceProvider,
      Provider<SettingsStore> settingsStoreProvider) {
    return new BackfillProcessor_Factory(smsInboxReaderProvider, bankSenderFilterProvider, ingestionServiceProvider, settingsStoreProvider);
  }

  public static BackfillProcessor newInstance(SmsInboxReader smsInboxReader,
      BankSenderFilter bankSenderFilter, SmsIngestionService ingestionService,
      SettingsStore settingsStore) {
    return new BackfillProcessor(smsInboxReader, bankSenderFilter, ingestionService, settingsStore);
  }
}
