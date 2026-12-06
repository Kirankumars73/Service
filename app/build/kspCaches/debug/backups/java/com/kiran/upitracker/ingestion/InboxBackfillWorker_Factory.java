package com.kiran.upitracker.ingestion;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.kiran.upitracker.data.settings.SettingsStore;
import dagger.internal.DaggerGenerated;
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
public final class InboxBackfillWorker_Factory {
  private final Provider<BackfillProcessor> processorProvider;

  private final Provider<SettingsStore> settingsStoreProvider;

  private InboxBackfillWorker_Factory(Provider<BackfillProcessor> processorProvider,
      Provider<SettingsStore> settingsStoreProvider) {
    this.processorProvider = processorProvider;
    this.settingsStoreProvider = settingsStoreProvider;
  }

  public InboxBackfillWorker get(Context appContext, WorkerParameters workerParams) {
    return newInstance(appContext, workerParams, processorProvider.get(), settingsStoreProvider.get());
  }

  public static InboxBackfillWorker_Factory create(Provider<BackfillProcessor> processorProvider,
      Provider<SettingsStore> settingsStoreProvider) {
    return new InboxBackfillWorker_Factory(processorProvider, settingsStoreProvider);
  }

  public static InboxBackfillWorker newInstance(Context appContext, WorkerParameters workerParams,
      BackfillProcessor processor, SettingsStore settingsStore) {
    return new InboxBackfillWorker(appContext, workerParams, processor, settingsStore);
  }
}
