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
public final class GetTopPayeesUseCase_Factory implements Factory<GetTopPayeesUseCase> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private GetTopPayeesUseCase_Factory(
      Provider<TransactionRepository> transactionRepositoryProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
  }

  @Override
  public GetTopPayeesUseCase get() {
    return newInstance(transactionRepositoryProvider.get());
  }

  public static GetTopPayeesUseCase_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider) {
    return new GetTopPayeesUseCase_Factory(transactionRepositoryProvider);
  }

  public static GetTopPayeesUseCase newInstance(TransactionRepository transactionRepository) {
    return new GetTopPayeesUseCase(transactionRepository);
  }
}
