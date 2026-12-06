package com.kiran.upitracker.app;

import com.kiran.upitracker.data.db.AppDatabase;
import com.kiran.upitracker.data.db.dao.MerchantRuleDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideMerchantRuleDaoFactory implements Factory<MerchantRuleDao> {
  private final Provider<AppDatabase> dbProvider;

  private DatabaseModule_ProvideMerchantRuleDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public MerchantRuleDao get() {
    return provideMerchantRuleDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideMerchantRuleDaoFactory create(
      Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvideMerchantRuleDaoFactory(dbProvider);
  }

  public static MerchantRuleDao provideMerchantRuleDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideMerchantRuleDao(db));
  }
}
