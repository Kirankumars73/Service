package com.kiran.upitracker.domain.usecase;

import com.kiran.upitracker.data.repo.MetadataRepository;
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
public final class GetCategoryBreakdownUseCase_Factory implements Factory<GetCategoryBreakdownUseCase> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<MetadataRepository> metadataRepositoryProvider;

  private GetCategoryBreakdownUseCase_Factory(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<MetadataRepository> metadataRepositoryProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.metadataRepositoryProvider = metadataRepositoryProvider;
  }

  @Override
  public GetCategoryBreakdownUseCase get() {
    return newInstance(transactionRepositoryProvider.get(), metadataRepositoryProvider.get());
  }

  public static GetCategoryBreakdownUseCase_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<MetadataRepository> metadataRepositoryProvider) {
    return new GetCategoryBreakdownUseCase_Factory(transactionRepositoryProvider, metadataRepositoryProvider);
  }

  public static GetCategoryBreakdownUseCase newInstance(TransactionRepository transactionRepository,
      MetadataRepository metadataRepository) {
    return new GetCategoryBreakdownUseCase(transactionRepository, metadataRepository);
  }
}
