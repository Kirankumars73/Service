package com.kiran.upitracker.ui.screens.detail;

import com.kiran.upitracker.data.repo.MetadataRepository;
import com.kiran.upitracker.data.repo.TransactionRepository;
import com.kiran.upitracker.domain.Categorizer;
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
public final class TransactionDetailViewModel_Factory implements Factory<TransactionDetailViewModel> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<MetadataRepository> metadataRepositoryProvider;

  private final Provider<Categorizer> categorizerProvider;

  private TransactionDetailViewModel_Factory(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<MetadataRepository> metadataRepositoryProvider,
      Provider<Categorizer> categorizerProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.metadataRepositoryProvider = metadataRepositoryProvider;
    this.categorizerProvider = categorizerProvider;
  }

  @Override
  public TransactionDetailViewModel get() {
    return newInstance(transactionRepositoryProvider.get(), metadataRepositoryProvider.get(), categorizerProvider.get());
  }

  public static TransactionDetailViewModel_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<MetadataRepository> metadataRepositoryProvider,
      Provider<Categorizer> categorizerProvider) {
    return new TransactionDetailViewModel_Factory(transactionRepositoryProvider, metadataRepositoryProvider, categorizerProvider);
  }

  public static TransactionDetailViewModel newInstance(TransactionRepository transactionRepository,
      MetadataRepository metadataRepository, Categorizer categorizer) {
    return new TransactionDetailViewModel(transactionRepository, metadataRepository, categorizer);
  }
}
