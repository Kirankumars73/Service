package com.kiran.upitracker.app;

import com.kiran.upitracker.data.db.AppDatabase;
import com.kiran.upitracker.data.db.dao.MonthlyPlanDao;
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
public final class DatabaseModule_ProvideMonthlyPlanDaoFactory implements Factory<MonthlyPlanDao> {
  private final Provider<AppDatabase> dbProvider;

  private DatabaseModule_ProvideMonthlyPlanDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public MonthlyPlanDao get() {
    return provideMonthlyPlanDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideMonthlyPlanDaoFactory create(
      Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvideMonthlyPlanDaoFactory(dbProvider);
  }

  public static MonthlyPlanDao provideMonthlyPlanDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideMonthlyPlanDao(db));
  }
}
