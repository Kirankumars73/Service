package com.kiran.upitracker.ingestion;

import android.content.Context;
import com.kiran.upitracker.data.db.dao.TransactionDao;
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
public final class PaymentTagNotifier_Factory implements Factory<PaymentTagNotifier> {
  private final Provider<Context> contextProvider;

  private final Provider<TransactionDao> transactionDaoProvider;

  private PaymentTagNotifier_Factory(Provider<Context> contextProvider,
      Provider<TransactionDao> transactionDaoProvider) {
    this.contextProvider = contextProvider;
    this.transactionDaoProvider = transactionDaoProvider;
  }

  @Override
  public PaymentTagNotifier get() {
    return newInstance(contextProvider.get(), transactionDaoProvider.get());
  }

  public static PaymentTagNotifier_Factory create(Provider<Context> contextProvider,
      Provider<TransactionDao> transactionDaoProvider) {
    return new PaymentTagNotifier_Factory(contextProvider, transactionDaoProvider);
  }

  public static PaymentTagNotifier newInstance(Context context, TransactionDao transactionDao) {
    return new PaymentTagNotifier(context, transactionDao);
  }
}
