package com.kiran.upitracker.domain.usecase;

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
public final class GetTodaySummaryUseCase_Factory implements Factory<GetTodaySummaryUseCase> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<RawMessageRepository> rawMessageRepositoryProvider;

  private GetTodaySummaryUseCase_Factory(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<RawMessageRepository> rawMessageRepositoryProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.rawMessageRepositoryProvider = rawMessageRepositoryProvider;
  }

  @Override
  public GetTodaySummaryUseCase get() {
    return newInstance(transactionRepositoryProvider.get(), rawMessageRepositoryProvider.get());
  }

  public static GetTodaySummaryUseCase_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<RawMessageRepository> rawMessageRepositoryProvider) {
    return new GetTodaySummaryUseCase_Factory(transactionRepositoryProvider, rawMessageRepositoryProvider);
  }

  public static GetTodaySummaryUseCase newInstance(TransactionRepository transactionRepository,
      RawMessageRepository rawMessageRepository) {
    return new GetTodaySummaryUseCase(transactionRepository, rawMessageRepository);
  }
}
