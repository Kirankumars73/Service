package com.kiran.upitracker.parsing;

import com.kiran.upitracker.data.db.dao.BankSenderDao;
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
public final class AllowlistBankSenderFilter_Factory implements Factory<AllowlistBankSenderFilter> {
  private final Provider<BankSenderDao> bankSenderDaoProvider;

  private AllowlistBankSenderFilter_Factory(Provider<BankSenderDao> bankSenderDaoProvider) {
    this.bankSenderDaoProvider = bankSenderDaoProvider;
  }

  @Override
  public AllowlistBankSenderFilter get() {
    return newInstance(bankSenderDaoProvider.get());
  }

  public static AllowlistBankSenderFilter_Factory create(
      Provider<BankSenderDao> bankSenderDaoProvider) {
    return new AllowlistBankSenderFilter_Factory(bankSenderDaoProvider);
  }

  public static AllowlistBankSenderFilter newInstance(BankSenderDao bankSenderDao) {
    return new AllowlistBankSenderFilter(bankSenderDao);
  }
}
