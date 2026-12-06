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
public final class InboxBackfillWorker_AssistedFactory_Impl implements InboxBackfillWorker_AssistedFactory {
  private final InboxBackfillWorker_Factory delegateFactory;

  InboxBackfillWorker_AssistedFactory_Impl(InboxBackfillWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public InboxBackfillWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<InboxBackfillWorker_AssistedFactory> create(
      InboxBackfillWorker_Factory delegateFactory) {
    return InstanceFactory.create(new InboxBackfillWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<InboxBackfillWorker_AssistedFactory> createFactoryProvider(
      InboxBackfillWorker_Factory delegateFactory) {
    return InstanceFactory.create(new InboxBackfillWorker_AssistedFactory_Impl(delegateFactory));
  }
}
