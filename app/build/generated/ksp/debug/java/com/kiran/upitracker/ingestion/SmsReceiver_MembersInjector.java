package com.kiran.upitracker.ingestion;

import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class SmsReceiver_MembersInjector implements MembersInjector<SmsReceiver> {
  private final Provider<SmsIngestionService> ingestionProvider;

  private final Provider<IngestWorkScheduler> workSchedulerProvider;

  private final Provider<PaymentTagNotifier> paymentTagNotifierProvider;

  private SmsReceiver_MembersInjector(Provider<SmsIngestionService> ingestionProvider,
      Provider<IngestWorkScheduler> workSchedulerProvider,
      Provider<PaymentTagNotifier> paymentTagNotifierProvider) {
    this.ingestionProvider = ingestionProvider;
    this.workSchedulerProvider = workSchedulerProvider;
    this.paymentTagNotifierProvider = paymentTagNotifierProvider;
  }

  @Override
  public void injectMembers(SmsReceiver instance) {
    injectIngestion(instance, ingestionProvider.get());
    injectWorkScheduler(instance, workSchedulerProvider.get());
    injectPaymentTagNotifier(instance, paymentTagNotifierProvider.get());
  }

  public static MembersInjector<SmsReceiver> create(Provider<SmsIngestionService> ingestionProvider,
      Provider<IngestWorkScheduler> workSchedulerProvider,
      Provider<PaymentTagNotifier> paymentTagNotifierProvider) {
    return new SmsReceiver_MembersInjector(ingestionProvider, workSchedulerProvider, paymentTagNotifierProvider);
  }

  @InjectedFieldSignature("com.kiran.upitracker.ingestion.SmsReceiver.ingestion")
  public static void injectIngestion(SmsReceiver instance, SmsIngestionService ingestion) {
    instance.ingestion = ingestion;
  }

  @InjectedFieldSignature("com.kiran.upitracker.ingestion.SmsReceiver.workScheduler")
  public static void injectWorkScheduler(SmsReceiver instance, IngestWorkScheduler workScheduler) {
    instance.workScheduler = workScheduler;
  }

  @InjectedFieldSignature("com.kiran.upitracker.ingestion.SmsReceiver.paymentTagNotifier")
  public static void injectPaymentTagNotifier(SmsReceiver instance,
      PaymentTagNotifier paymentTagNotifier) {
    instance.paymentTagNotifier = paymentTagNotifier;
  }
}
