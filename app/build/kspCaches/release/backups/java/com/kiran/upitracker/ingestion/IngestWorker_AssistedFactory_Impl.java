package com.kiran.upitracker.ingestion;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class IngestWorker_AssistedFactory_Impl implements IngestWorker_AssistedFactory {
  private final IngestWorker_Factory delegateFactory;

  IngestWorker_AssistedFactory_Impl(IngestWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public IngestWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<IngestWorker_AssistedFactory> create(
      IngestWorker_Factory delegateFactory) {
    return InstanceFactory.create(new IngestWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<IngestWorker_AssistedFactory> createFactoryProvider(
      IngestWorker_Factory delegateFactory) {
    return InstanceFactory.create(new IngestWorker_AssistedFactory_Impl(delegateFactory));
  }
}
