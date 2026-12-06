package com.kiran.upitracker.domain;

import com.kiran.upitracker.data.db.dao.TransactionDao;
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
public final class DefaultDuplicateResolver_Factory implements Factory<DefaultDuplicateResolver> {
  private final Provider<TransactionDao> transactionDaoProvider;

  private DefaultDuplicateResolver_Factory(Provider<TransactionDao> transactionDaoProvider) {
    this.transactionDaoProvider = transactionDaoProvider;
  }

  @Override
  public DefaultDuplicateResolver get() {
    return newInstance(transactionDaoProvider.get());
  }

  public static DefaultDuplicateResolver_Factory create(
      Provider<TransactionDao> transactionDaoProvider) {
    return new DefaultDuplicateResolver_Factory(transactionDaoProvider);
  }

  public static DefaultDuplicateResolver newInstance(TransactionDao transactionDao) {
    return new DefaultDuplicateResolver(transactionDao);
  }
}
