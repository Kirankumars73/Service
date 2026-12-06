package com.kiran.upitracker.domain.usecase;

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
public final class GetDailySeriesUseCase_Factory implements Factory<GetDailySeriesUseCase> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private GetDailySeriesUseCase_Factory(
      Provider<TransactionRepository> transactionRepositoryProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
  }

  @Override
  public GetDailySeriesUseCase get() {
    return newInstance(transactionRepositoryProvider.get());
  }

  public static GetDailySeriesUseCase_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider) {
    return new GetDailySeriesUseCase_Factory(transactionRepositoryProvider);
  }

  public static GetDailySeriesUseCase newInstance(TransactionRepository transactionRepository) {
    return new GetDailySeriesUseCase(transactionRepository);
  }
}
