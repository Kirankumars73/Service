package com.kiran.upitracker.ingestion;

import android.content.Context;
import androidx.work.WorkerParameters;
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
public final class IngestWorker_Factory {
  private final Provider<SmsIngestionService> ingestionProvider;

  private final Provider<PaymentTagNotifier> paymentTagNotifierProvider;

  private IngestWorker_Factory(Provider<SmsIngestionService> ingestionProvider,
      Provider<PaymentTagNotifier> paymentTagNotifierProvider) {
    this.ingestionProvider = ingestionProvider;
    this.paymentTagNotifierProvider = paymentTagNotifierProvider;
  }

  public IngestWorker get(Context appContext, WorkerParameters workerParams) {
    return newInstance(appContext, workerParams, ingestionProvider.get(), paymentTagNotifierProvider.get());
  }

  public static IngestWorker_Factory create(Provider<SmsIngestionService> ingestionProvider,
      Provider<PaymentTagNotifier> paymentTagNotifierProvider) {
    return new IngestWorker_Factory(ingestionProvider, paymentTagNotifierProvider);
  }

  public static IngestWorker newInstance(Context appContext, WorkerParameters workerParams,
      SmsIngestionService ingestion, PaymentTagNotifier paymentTagNotifier) {
    return new IngestWorker(appContext, workerParams, ingestion, paymentTagNotifier);
  }
}
