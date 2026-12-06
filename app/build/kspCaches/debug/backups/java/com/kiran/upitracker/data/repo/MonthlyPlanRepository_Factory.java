package com.kiran.upitracker.data.repo;

import com.kiran.upitracker.data.db.AppDatabase;
import com.kiran.upitracker.data.db.dao.MonthlyPlanDao;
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
public final class MonthlyPlanRepository_Factory implements Factory<MonthlyPlanRepository> {
  private final Provider<AppDatabase> dbProvider;

  private final Provider<MonthlyPlanDao> monthlyPlanDaoProvider;

  private MonthlyPlanRepository_Factory(Provider<AppDatabase> dbProvider,
      Provider<MonthlyPlanDao> monthlyPlanDaoProvider) {
    this.dbProvider = dbProvider;
    this.monthlyPlanDaoProvider = monthlyPlanDaoProvider;
  }

  @Override
  public MonthlyPlanRepository get() {
    return newInstance(dbProvider.get(), monthlyPlanDaoProvider.get());
  }

  public static MonthlyPlanRepository_Factory create(Provider<AppDatabase> dbProvider,
      Provider<MonthlyPlanDao> monthlyPlanDaoProvider) {
    return new MonthlyPlanRepository_Factory(dbProvider, monthlyPlanDaoProvider);
  }

  public static MonthlyPlanRepository newInstance(AppDatabase db, MonthlyPlanDao monthlyPlanDao) {
    return new MonthlyPlanRepository(db, monthlyPlanDao);
  }
}
