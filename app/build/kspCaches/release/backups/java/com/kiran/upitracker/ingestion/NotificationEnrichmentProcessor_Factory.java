package com.kiran.upitracker.ingestion;

import com.kiran.upitracker.data.db.dao.TransactionDao;
import com.kiran.upitracker.domain.Categorizer;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class NotificationEnrichmentProcessor_Factory implements Factory<NotificationEnrichmentProcessor> {
  private final Provider<TransactionDao> transactionDaoProvider;

  private final Provider<Categorizer> categorizerProvider;

  private NotificationEnrichmentProcessor_Factory(Provider<TransactionDao> transactionDaoProvider,
      Provider<Categorizer> categorizerProvider) {
    this.transactionDaoProvider = transactionDaoProvider;
    this.categorizerProvider = categorizerProvider;
  }

  @Override
  public NotificationEnrichmentProcessor get() {
    return newInstance(transactionDaoProvider.get(), categorizerProvider.get());
  }

  public static NotificationEnrichmentProcessor_Factory create(
      Provider<TransactionDao> transactionDaoProvider, Provider<Categorizer> categorizerProvider) {
    return new NotificationEnrichmentProcessor_Factory(transactionDaoProvider, categorizerProvider);
  }

  public static NotificationEnrichmentProcessor newInstance(TransactionDao transactionDao,
      Categorizer categorizer) {
    return new NotificationEnrichmentProcessor(transactionDao, categorizer);
  }
}
