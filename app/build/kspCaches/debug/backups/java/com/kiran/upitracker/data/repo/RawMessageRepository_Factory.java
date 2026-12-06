package com.kiran.upitracker.data.repo;

import com.kiran.upitracker.data.db.AppDatabase;
import com.kiran.upitracker.data.db.dao.RawMessageDao;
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
public final class RawMessageRepository_Factory implements Factory<RawMessageRepository> {
  private final Provider<AppDatabase> dbProvider;

  private final Provider<RawMessageDao> rawMessageDaoProvider;

  private final Provider<TransactionDao> transactionDaoProvider;

  private final Provider<Categorizer> categorizerProvider;

  private RawMessageRepository_Factory(Provider<AppDatabase> dbProvider,
      Provider<RawMessageDao> rawMessageDaoProvider,
      Provider<TransactionDao> transactionDaoProvider, Provider<Categorizer> categorizerProvider) {
    this.dbProvider = dbProvider;
    this.rawMessageDaoProvider = rawMessageDaoProvider;
    this.transactionDaoProvider = transactionDaoProvider;
    this.categorizerProvider = categorizerProvider;
  }

  @Override
  public RawMessageRepository get() {
    return newInstance(dbProvider.get(), rawMessageDaoProvider.get(), transactionDaoProvider.get(), categorizerProvider.get());
  }

  public static RawMessageRepository_Factory create(Provider<AppDatabase> dbProvider,
      Provider<RawMessageDao> rawMessageDaoProvider,
      Provider<TransactionDao> transactionDaoProvider, Provider<Categorizer> categorizerProvider) {
    return new RawMessageRepository_Factory(dbProvider, rawMessageDaoProvider, transactionDaoProvider, categorizerProvider);
  }

  public static RawMessageRepository newInstance(AppDatabase db, RawMessageDao rawMessageDao,
      TransactionDao transactionDao, Categorizer categorizer) {
    return new RawMessageRepository(db, rawMessageDao, transactionDao, categorizer);
  }
}
