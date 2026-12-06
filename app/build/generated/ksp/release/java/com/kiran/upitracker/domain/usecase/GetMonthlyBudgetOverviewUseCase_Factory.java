package com.kiran.upitracker.domain.usecase;

import com.kiran.upitracker.data.repo.MonthlyPlanRepository;
import com.kiran.upitracker.data.repo.TransactionRepository;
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
public final class GetMonthlyBudgetOverviewUseCase_Factory implements Factory<GetMonthlyBudgetOverviewUseCase> {
  private final Provider<MonthlyPlanRepository> monthlyPlanRepositoryProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private GetMonthlyBudgetOverviewUseCase_Factory(
      Provider<MonthlyPlanRepository> monthlyPlanRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    this.monthlyPlanRepositoryProvider = monthlyPlanRepositoryProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
  }

  @Override
  public GetMonthlyBudgetOverviewUseCase get() {
    return newInstance(monthlyPlanRepositoryProvider.get(), transactionRepositoryProvider.get());
  }

  public static GetMonthlyBudgetOverviewUseCase_Factory create(
      Provider<MonthlyPlanRepository> monthlyPlanRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    return new GetMonthlyBudgetOverviewUseCase_Factory(monthlyPlanRepositoryProvider, transactionRepositoryProvider);
  }

  public static GetMonthlyBudgetOverviewUseCase newInstance(
      MonthlyPlanRepository monthlyPlanRepository, TransactionRepository transactionRepository) {
    return new GetMonthlyBudgetOverviewUseCase(monthlyPlanRepository, transactionRepository);
  }
}
