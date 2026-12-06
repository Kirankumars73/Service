package com.kiran.upitracker.ui.screens.activity;

import com.kiran.upitracker.data.repo.RawMessageRepository;
import com.kiran.upitracker.data.repo.TransactionRepository;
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
public final class ActivityViewModel_Factory implements Factory<ActivityViewModel> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<RawMessageRepository> rawMessageRepositoryProvider;

  private ActivityViewModel_Factory(Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<RawMessageRepository> rawMessageRepositoryProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.rawMessageRepositoryProvider = rawMessageRepositoryProvider;
  }

  @Override
  public ActivityViewModel get() {
    return newInstance(transactionRepositoryProvider.get(), rawMessageRepositoryProvider.get());
  }

  public static ActivityViewModel_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<RawMessageRepository> rawMessageRepositoryProvider) {
    return new ActivityViewModel_Factory(transactionRepositoryProvider, rawMessageRepositoryProvider);
  }

  public static ActivityViewModel newInstance(TransactionRepository transactionRepository,
      RawMessageRepository rawMessageRepository) {
    return new ActivityViewModel(transactionRepository, rawMessageRepository);
  }
}
