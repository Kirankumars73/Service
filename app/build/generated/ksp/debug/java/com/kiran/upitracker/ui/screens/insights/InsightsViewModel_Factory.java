package com.kiran.upitracker.ui.screens.insights;

import com.kiran.upitracker.data.repo.TransactionRepository;
import com.kiran.upitracker.domain.usecase.GetCategoryBreakdownUseCase;
import com.kiran.upitracker.domain.usecase.GetDailySeriesUseCase;
import com.kiran.upitracker.domain.usecase.GetTopPayeesUseCase;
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
public final class InsightsViewModel_Factory implements Factory<InsightsViewModel> {
  private final Provider<TransactionRepository> transactionRepositoryProvider;

  private final Provider<GetDailySeriesUseCase> getDailySeriesProvider;

  private final Provider<GetCategoryBreakdownUseCase> getCategoryBreakdownProvider;

  private final Provider<GetTopPayeesUseCase> getTopPayeesProvider;

  private InsightsViewModel_Factory(Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<GetDailySeriesUseCase> getDailySeriesProvider,
      Provider<GetCategoryBreakdownUseCase> getCategoryBreakdownProvider,
      Provider<GetTopPayeesUseCase> getTopPayeesProvider) {
    this.transactionRepositoryProvider = transactionRepositoryProvider;
    this.getDailySeriesProvider = getDailySeriesProvider;
    this.getCategoryBreakdownProvider = getCategoryBreakdownProvider;
    this.getTopPayeesProvider = getTopPayeesProvider;
  }

  @Override
  public InsightsViewModel get() {
    return newInstance(transactionRepositoryProvider.get(), getDailySeriesProvider.get(), getCategoryBreakdownProvider.get(), getTopPayeesProvider.get());
  }

  public static InsightsViewModel_Factory create(
      Provider<TransactionRepository> transactionRepositoryProvider,
      Provider<GetDailySeriesUseCase> getDailySeriesProvider,
      Provider<GetCategoryBreakdownUseCase> getCategoryBreakdownProvider,
      Provider<GetTopPayeesUseCase> getTopPayeesProvider) {
    return new InsightsViewModel_Factory(transactionRepositoryProvider, getDailySeriesProvider, getCategoryBreakdownProvider, getTopPayeesProvider);
  }

  public static InsightsViewModel newInstance(TransactionRepository transactionRepository,
      GetDailySeriesUseCase getDailySeries, GetCategoryBreakdownUseCase getCategoryBreakdown,
      GetTopPayeesUseCase getTopPayees) {
    return new InsightsViewModel(transactionRepository, getDailySeries, getCategoryBreakdown, getTopPayees);
  }
}
