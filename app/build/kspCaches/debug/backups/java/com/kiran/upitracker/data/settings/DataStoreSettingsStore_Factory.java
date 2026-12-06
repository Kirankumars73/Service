package com.kiran.upitracker.data.settings;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class DataStoreSettingsStore_Factory implements Factory<DataStoreSettingsStore> {
  private final Provider<Context> contextProvider;

  private DataStoreSettingsStore_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public DataStoreSettingsStore get() {
    return newInstance(contextProvider.get());
  }

  public static DataStoreSettingsStore_Factory create(Provider<Context> contextProvider) {
    return new DataStoreSettingsStore_Factory(contextProvider);
  }

  public static DataStoreSettingsStore newInstance(Context context) {
    return new DataStoreSettingsStore(context);
  }
}
