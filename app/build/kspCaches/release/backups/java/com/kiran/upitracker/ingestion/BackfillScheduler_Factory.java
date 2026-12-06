package com.kiran.upitracker.ingestion;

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
public final class BackfillScheduler_Factory implements Factory<BackfillScheduler> {
  private final Provider<Context> contextProvider;

  private BackfillScheduler_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public BackfillScheduler get() {
    return newInstance(contextProvider.get());
  }

  public static BackfillScheduler_Factory create(Provider<Context> contextProvider) {
    return new BackfillScheduler_Factory(contextProvider);
  }

  public static BackfillScheduler newInstance(Context context) {
    return new BackfillScheduler(context);
  }
}
