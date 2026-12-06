package com.kiran.upitracker.ui.screens.today;

import com.kiran.upitracker.data.repo.MetadataRepository;
import com.kiran.upitracker.data.repo.MonthlyPlanRepository;
import com.kiran.upitracker.data.repo.TransactionRepository;
import com.kiran.upitracker.domain.usecase.GetMonthlyBudgetOverviewUseCase;
import com.kiran.upitracker.domain.usecase.GetTodaySummaryUseCase;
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
public final class TodayViewModel_Factory implements Factory<TodayViewModel> {
  private final Provider<GetTodaySummaryUseCase> getTodaySummaryProvider;

  private final Provider<GetMonthlyBudgetOverviewUseCase> getMonthlyBudgetOverviewProvider;

  private final Provider<MonthlyPlanRepository> monthlyPlanRepositoryProvider;

  private final Provider<MetadataRepository> metadataRepositoryProvider;

  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private TodayViewModel_Factory(Provider<GetTodaySummaryUseCase> getTodaySummaryProvider,
      Provider<GetMonthlyBudgetOverviewUseCase> getMonthlyBudgetOverviewProvider,
      Provider<MonthlyPlanRepository> monthlyPlanRepositoryProvider,
      Provider<MetadataRepository> metadataRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    this.getTodaySummaryProvider = getTodaySummaryProvider;
    this.getMonthlyBudgetOverviewProvider = getMonthlyBudgetOverviewProvider;
    this.monthlyPlanRepositoryProvider = monthlyPlanRepositoryProvider;
    this.metadataRepositoryProvider = metadataRepositoryProvider;
    this.transactionRepositoryProvider = transactionRepositoryProvider;
  }

  @Override
  public TodayViewModel get() {
    return newInstance(getTodaySummaryProvider.get(), getMonthlyBudgetOverviewProvider.get(), monthlyPlanRepositoryProvider.get(), metadataRepositoryProvider.get(), transactionRepositoryProvider.get());
  }

  public static TodayViewModel_Factory create(
      Provider<GetTodaySummaryUseCase> getTodaySummaryProvider,
      Provider<GetMonthlyBudgetOverviewUseCase> getMonthlyBudgetOverviewProvider,
      Provider<MonthlyPlanRepository> monthlyPlanRepositoryProvider,
      Provider<MetadataRepository> metadataRepositoryProvider,
      Provider<TransactionRepository> transactionRepositoryProvider) {
    return new TodayViewModel_Factory(getTodaySummaryProvider, getMonthlyBudgetOverviewProvider, monthlyPlanRepositoryProvider, metadataRepositoryProvider, transactionRepositoryProvider);
  }

  public static TodayViewModel newInstance(GetTodaySummaryUseCase getTodaySummary,
      GetMonthlyBudgetOverviewUseCase getMonthlyBudgetOverview,
      MonthlyPlanRepository monthlyPlanRepository, MetadataRepository metadataRepository,
      TransactionRepository transactionRepository) {
    return new TodayViewModel(getTodaySummary, getMonthlyBudgetOverview, monthlyPlanRepository, metadataRepository, transactionRepository);
  }
}
