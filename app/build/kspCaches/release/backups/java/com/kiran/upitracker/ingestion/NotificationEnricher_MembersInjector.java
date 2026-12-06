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
public final class NotificationEnricher_MembersInjector implements MembersInjector<NotificationEnricher> {
  private final Provider<NotificationEnrichmentProcessor> processorProvider;

  private NotificationEnricher_MembersInjector(
      Provider<NotificationEnrichmentProcessor> processorProvider) {
    this.processorProvider = processorProvider;
  }

  @Override
  public void injectMembers(NotificationEnricher instance) {
    injectProcessor(instance, processorProvider.get());
  }

  public static MembersInjector<NotificationEnricher> create(
      Provider<NotificationEnrichmentProcessor> processorProvider) {
    return new NotificationEnricher_MembersInjector(processorProvider);
  }

  @InjectedFieldSignature("com.kiran.upitracker.ingestion.NotificationEnricher.processor")
  public static void injectProcessor(NotificationEnricher instance,
      NotificationEnrichmentProcessor processor) {
    instance.processor = processor;
  }
}
