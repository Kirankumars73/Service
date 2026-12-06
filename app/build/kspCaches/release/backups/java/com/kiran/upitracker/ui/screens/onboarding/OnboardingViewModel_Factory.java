package com.kiran.upitracker.ui.screens.onboarding;

import com.kiran.upitracker.data.repo.MetadataRepository;
import com.kiran.upitracker.data.settings.SettingsStore;
import com.kiran.upitracker.ingestion.BackfillScheduler;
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
public final class OnboardingViewModel_Factory implements Factory<OnboardingViewModel> {
  private final Provider<MetadataRepository> metadataRepositoryProvider;

  private final Provider<SettingsStore> settingsStoreProvider;

  private final Provider<BackfillScheduler> backfillSchedulerProvider;

  private OnboardingViewModel_Factory(Provider<MetadataRepository> metadataRepositoryProvider,
      Provider<SettingsStore> settingsStoreProvider,
      Provider<BackfillScheduler> backfillSchedulerProvider) {
    this.metadataRepositoryProvider = metadataRepositoryProvider;
    this.settingsStoreProvider = settingsStoreProvider;
    this.backfillSchedulerProvider = backfillSchedulerProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(metadataRepositoryProvider.get(), settingsStoreProvider.get(), backfillSchedulerProvider.get());
  }

  public static OnboardingViewModel_Factory create(
      Provider<MetadataRepository> metadataRepositoryProvider,
      Provider<SettingsStore> settingsStoreProvider,
      Provider<BackfillScheduler> backfillSchedulerProvider) {
    return new OnboardingViewModel_Factory(metadataRepositoryProvider, settingsStoreProvider, backfillSchedulerProvider);
  }

  public static OnboardingViewModel newInstance(MetadataRepository metadataRepository,
      SettingsStore settingsStore, BackfillScheduler backfillScheduler) {
    return new OnboardingViewModel(metadataRepository, settingsStore, backfillScheduler);
  }
}
