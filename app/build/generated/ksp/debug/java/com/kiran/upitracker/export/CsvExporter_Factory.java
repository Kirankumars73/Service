package com.kiran.upitracker.export;

import android.content.Context;
import com.kiran.upitracker.data.repo.MetadataRepository;
import com.kiran.upitracker.data.repo.TransactionRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class CsvExporter_Factory implements Factory<CsvExporter> {
  private final Provider<Context> contextProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<MetadataRepository> metadataRepositoryProvider;

  private CsvExporter_Factory(Provider<Context> contextProvider,
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<MetadataRepository> metadataRepositoryProvider) {
    this.contextProvider = contextProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.metadataRepositoryProvider = metadataRepositoryProvider;
  }

  @Override
  public CsvExporter get() {
    return newInstance(contextProvider.get(), transactionRepositoryProvider.get(), metadataRepositoryProvider.get());
  }

  public static CsvExporter_Factory create(Provider<Context> contextProvider,
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<MetadataRepository> metadataRepositoryProvider) {
    return new CsvExporter_Factory(contextProvider, transactionRepositoryProvider, metadataRepositoryProvider);
  }

  public static CsvExporter newInstance(Context context,
      TransactionRepository transactionRepository, MetadataRepository metadataRepository) {
    return new CsvExporter(context, transactionRepository, metadataRepository);
  }
}
