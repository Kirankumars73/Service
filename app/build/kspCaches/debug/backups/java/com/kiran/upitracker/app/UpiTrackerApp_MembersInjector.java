package com.kiran.upitracker.app;

import androidx.hilt.work.HiltWorkerFactory;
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
public final class UpiTrackerApp_MembersInjector implements MembersInjector<UpiTrackerApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  private UpiTrackerApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  @Override
  public void injectMembers(UpiTrackerApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  public static MembersInjector<UpiTrackerApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new UpiTrackerApp_MembersInjector(workerFactoryProvider);
  }

  @InjectedFieldSignature("com.kiran.upitracker.app.UpiTrackerApp.workerFactory")
  public static void injectWorkerFactory(UpiTrackerApp instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
