package com.kiran.upitracker.ui.screens.settings;

import com.kiran.upitracker.data.repo.MetadataRepository;
import com.kiran.upitracker.data.settings.SettingsStore;
import com.kiran.upitracker.export.CsvExporter;
import com.kiran.upitracker.ingestion.BackfillScheduler;
import com.kiran.upitracker.ingestion.IngestionLogStore;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<SettingsStore> settingsStoreProvider;

  private final Provider<MetadataRepository> metadataRepositoryProvider;

  private final Provider<BackfillScheduler> backfillSchedulerProvider;

  private final Provider<CsvExporter> csvExporterProvider;

  private final Provider<IngestionLogStore> ingestionLogStoreProvider;

  private SettingsViewModel_Factory(Provider<SettingsStore> settingsStoreProvider,
      Provider<MetadataRepository> metadataRepositoryProvider,
      Provider<BackfillScheduler> backfillSchedulerProvider,
      Provider<CsvExporter> csvExporterProvider,
      Provider<IngestionLogStore> ingestionLogStoreProvider) {
    this.settingsStoreProvider = settingsStoreProvider;
    this.metadataRepositoryProvider = metadataRepositoryProvider;
    this.backfillSchedulerProvider = backfillSchedulerProvider;
    this.csvExporterProvider = csvExporterProvider;
    this.ingestionLogStoreProvider = ingestionLogStoreProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(settingsStoreProvider.get(), metadataRepositoryProvider.get(), backfillSchedulerProvider.get(), csvExporterProvider.get(), ingestionLogStoreProvider.get());
  }

  public static SettingsViewModel_Factory create(Provider<SettingsStore> settingsStoreProvider,
      Provider<MetadataRepository> metadataRepositoryProvider,
      Provider<BackfillScheduler> backfillSchedulerProvider,
      Provider<CsvExporter> csvExporterProvider,
      Provider<IngestionLogStore> ingestionLogStoreProvider) {
    return new SettingsViewModel_Factory(settingsStoreProvider, metadataRepositoryProvider, backfillSchedulerProvider, csvExporterProvider, ingestionLogStoreProvider);
  }

  public static SettingsViewModel newInstance(SettingsStore settingsStore,
      MetadataRepository metadataRepository, BackfillScheduler backfillScheduler,
      CsvExporter csvExporter, IngestionLogStore ingestionLogStore) {
    return new SettingsViewModel(settingsStore, metadataRepository, backfillScheduler, csvExporter, ingestionLogStore);
  }
}
