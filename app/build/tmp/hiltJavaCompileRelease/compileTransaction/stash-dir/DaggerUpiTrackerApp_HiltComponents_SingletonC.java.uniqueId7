package com.kiran.upitracker.app;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.hilt.work.HiltWorkerFactory;
import androidx.hilt.work.WorkerAssistedFactory;
import androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.work.ListenableWorker;
import androidx.work.WorkerParameters;
import com.kiran.upitracker.data.db.AppDatabase;
import com.kiran.upitracker.data.db.dao.BankSenderDao;
import com.kiran.upitracker.data.db.dao.CategoryDao;
import com.kiran.upitracker.data.db.dao.MerchantRuleDao;
import com.kiran.upitracker.data.db.dao.MonthlyPlanDao;
import com.kiran.upitracker.data.db.dao.RawMessageDao;
import com.kiran.upitracker.data.db.dao.TransactionDao;
import com.kiran.upitracker.data.repo.MetadataRepository;
import com.kiran.upitracker.data.repo.MonthlyPlanRepository;
import com.kiran.upitracker.data.repo.RawMessageRepository;
import com.kiran.upitracker.data.repo.TransactionRepository;
import com.kiran.upitracker.data.settings.DataStoreSettingsStore;
import com.kiran.upitracker.domain.DefaultCategorizer;
import com.kiran.upitracker.domain.DefaultDuplicateResolver;
import com.kiran.upitracker.domain.usecase.GetCategoryBreakdownUseCase;
import com.kiran.upitracker.domain.usecase.GetDailySeriesUseCase;
import com.kiran.upitracker.domain.usecase.GetMonthlyBudgetOverviewUseCase;
import com.kiran.upitracker.domain.usecase.GetReviewQueueUseCase;
import com.kiran.upitracker.domain.usecase.GetTodaySummaryUseCase;
import com.kiran.upitracker.domain.usecase.GetTopPayeesUseCase;
import com.kiran.upitracker.domain.usecase.ResolveReviewItemUseCase;
import com.kiran.upitracker.export.CsvExporter;
import com.kiran.upitracker.ingestion.BackfillProcessor;
import com.kiran.upitracker.ingestion.BackfillScheduler;
import com.kiran.upitracker.ingestion.ContentResolverSmsInboxReader;
import com.kiran.upitracker.ingestion.DefaultSmsIngestionService;
import com.kiran.upitracker.ingestion.InboxBackfillWorker;
import com.kiran.upitracker.ingestion.InboxBackfillWorker_AssistedFactory;
import com.kiran.upitracker.ingestion.IngestWorker;
import com.kiran.upitracker.ingestion.IngestWorker_AssistedFactory;
import com.kiran.upitracker.ingestion.IngestionLogStore;
import com.kiran.upitracker.ingestion.NotificationEnricher;
import com.kiran.upitracker.ingestion.NotificationEnricher_MembersInjector;
import com.kiran.upitracker.ingestion.NotificationEnrichmentProcessor;
import com.kiran.upitracker.ingestion.PaymentTagNotifier;
import com.kiran.upitracker.ingestion.SmsReceiver;
import com.kiran.upitracker.ingestion.SmsReceiver_MembersInjector;
import com.kiran.upitracker.ingestion.WorkManagerIngestScheduler;
import com.kiran.upitracker.parsing.AllowlistBankSenderFilter;
import com.kiran.upitracker.parsing.BankParser;
import com.kiran.upitracker.parsing.DefaultMessageClassifier;
import com.kiran.upitracker.parsing.DefaultParserRegistry;
import com.kiran.upitracker.parsing.GenericUpiParser;
import com.kiran.upitracker.parsing.banks.AxisBankParser;
import com.kiran.upitracker.parsing.banks.HdfcBankParser;
import com.kiran.upitracker.parsing.banks.IciciBankParser;
import com.kiran.upitracker.parsing.banks.KotakBankParser;
import com.kiran.upitracker.parsing.banks.SbiBankParser;
import com.kiran.upitracker.ui.screens.activity.ActivityViewModel;
import com.kiran.upitracker.ui.screens.activity.ActivityViewModel_HiltModules;
import com.kiran.upitracker.ui.screens.activity.ActivityViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.kiran.upitracker.ui.screens.activity.ActivityViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.kiran.upitracker.ui.screens.detail.TransactionDetailViewModel;
import com.kiran.upitracker.ui.screens.detail.TransactionDetailViewModel_HiltModules;
import com.kiran.upitracker.ui.screens.detail.TransactionDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.kiran.upitracker.ui.screens.detail.TransactionDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.kiran.upitracker.ui.screens.insights.InsightsViewModel;
import com.kiran.upitracker.ui.screens.insights.InsightsViewModel_HiltModules;
import com.kiran.upitracker.ui.screens.insights.InsightsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.kiran.upitracker.ui.screens.insights.InsightsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.kiran.upitracker.ui.screens.onboarding.OnboardingViewModel;
import com.kiran.upitracker.ui.screens.onboarding.OnboardingViewModel_HiltModules;
import com.kiran.upitracker.ui.screens.onboarding.OnboardingViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.kiran.upitracker.ui.screens.onboarding.OnboardingViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.kiran.upitracker.ui.screens.review.ReviewQueueViewModel;
import com.kiran.upitracker.ui.screens.review.ReviewQueueViewModel_HiltModules;
import com.kiran.upitracker.ui.screens.review.ReviewQueueViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.kiran.upitracker.ui.screens.review.ReviewQueueViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.kiran.upitracker.ui.screens.settings.SettingsViewModel;
import com.kiran.upitracker.ui.screens.settings.SettingsViewModel_HiltModules;
import com.kiran.upitracker.ui.screens.settings.SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.kiran.upitracker.ui.screens.settings.SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.kiran.upitracker.ui.screens.today.TodayViewModel;
import com.kiran.upitracker.ui.screens.today.TodayViewModel_HiltModules;
import com.kiran.upitracker.ui.screens.today.TodayViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.kiran.upitracker.ui.screens.today.TodayViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.SetBuilder;
import dagger.internal.SingleCheck;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerUpiTrackerApp_HiltComponents_SingletonC {
  private DaggerUpiTrackerApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public UpiTrackerApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new ComponentImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements UpiTrackerApp_HiltComponents.ActivityRetainedC.Builder {
    private final ComponentImpl componentImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(ComponentImpl componentImpl) {
      this.componentImpl = componentImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public UpiTrackerApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(componentImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements UpiTrackerApp_HiltComponents.ActivityC.Builder {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(ComponentImpl componentImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public UpiTrackerApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(componentImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements UpiTrackerApp_HiltComponents.FragmentC.Builder {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(ComponentImpl componentImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public UpiTrackerApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(componentImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements UpiTrackerApp_HiltComponents.ViewWithFragmentC.Builder {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(ComponentImpl componentImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public UpiTrackerApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(componentImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements UpiTrackerApp_HiltComponents.ViewC.Builder {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public UpiTrackerApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(componentImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements UpiTrackerApp_HiltComponents.ViewModelC.Builder {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(ComponentImpl componentImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public UpiTrackerApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(componentImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements UpiTrackerApp_HiltComponents.ServiceC.Builder {
    private final ComponentImpl componentImpl;

    private Service service;

    private ServiceCBuilder(ComponentImpl componentImpl) {
      this.componentImpl = componentImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public UpiTrackerApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(componentImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends UpiTrackerApp_HiltComponents.ViewWithFragmentC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    ViewWithFragmentCImpl(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, FragmentCImpl fragmentCImpl, View viewParam) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends UpiTrackerApp_HiltComponents.FragmentC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    FragmentCImpl(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, Fragment fragmentParam) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(componentImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends UpiTrackerApp_HiltComponents.ViewC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    ViewCImpl(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends UpiTrackerApp_HiltComponents.ActivityC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    ActivityCImpl(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        Activity activityParam) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    Map keySetMapOfClassOfObjectAndBooleanBuilder() {
      MapBuilder mapBuilder = MapBuilder.<String, Boolean>newMapBuilder(7);
      mapBuilder.put(ActivityViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ActivityViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(InsightsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, InsightsViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(OnboardingViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, OnboardingViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(ReviewQueueViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ReviewQueueViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SettingsViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(TodayViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, TodayViewModel_HiltModules.KeyModule.provide());
      mapBuilder.put(TransactionDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, TransactionDetailViewModel_HiltModules.KeyModule.provide());
      return mapBuilder.build();
    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
      injectMainActivity2(mainActivity);
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(componentImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(keySetMapOfClassOfObjectAndBooleanBuilder());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(componentImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(componentImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(componentImpl, activityRetainedCImpl, activityCImpl);
    }

    private MainActivity injectMainActivity2(MainActivity instance) {
      MainActivity_MembersInjector.injectSettingsStore(instance, componentImpl.dataStoreSettingsStoreProvider.get());
      return instance;
    }
  }

  private static final class ViewModelCImpl extends UpiTrackerApp_HiltComponents.ViewModelC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    Provider<ActivityViewModel> activityViewModelProvider;

    Provider<InsightsViewModel> insightsViewModelProvider;

    Provider<OnboardingViewModel> onboardingViewModelProvider;

    Provider<ReviewQueueViewModel> reviewQueueViewModelProvider;

    Provider<SettingsViewModel> settingsViewModelProvider;

    Provider<TodayViewModel> todayViewModelProvider;

    Provider<TransactionDetailViewModel> transactionDetailViewModelProvider;

    ViewModelCImpl(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        SavedStateHandle savedStateHandleParam, ViewModelLifecycle viewModelLifecycleParam) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    GetDailySeriesUseCase getDailySeriesUseCase() {
      return new GetDailySeriesUseCase(componentImpl.transactionRepositoryProvider.get());
    }

    GetCategoryBreakdownUseCase getCategoryBreakdownUseCase() {
      return new GetCategoryBreakdownUseCase(componentImpl.transactionRepositoryProvider.get(), componentImpl.metadataRepositoryProvider.get());
    }

    GetTopPayeesUseCase getTopPayeesUseCase() {
      return new GetTopPayeesUseCase(componentImpl.transactionRepositoryProvider.get());
    }

    GetReviewQueueUseCase getReviewQueueUseCase() {
      return new GetReviewQueueUseCase(componentImpl.rawMessageRepositoryProvider.get());
    }

    ResolveReviewItemUseCase resolveReviewItemUseCase() {
      return new ResolveReviewItemUseCase(componentImpl.rawMessageRepositoryProvider.get());
    }

    GetTodaySummaryUseCase getTodaySummaryUseCase() {
      return new GetTodaySummaryUseCase(componentImpl.transactionRepositoryProvider.get(), componentImpl.rawMessageRepositoryProvider.get());
    }

    GetMonthlyBudgetOverviewUseCase getMonthlyBudgetOverviewUseCase() {
      return new GetMonthlyBudgetOverviewUseCase(componentImpl.monthlyPlanRepositoryProvider.get(), componentImpl.transactionRepositoryProvider.get());
    }

    Map hiltViewModelMapMapOfClassOfObjectAndProviderOfViewModelBuilder() {
      MapBuilder mapBuilder = MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(7);
      mapBuilder.put(ActivityViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (activityViewModelProvider)));
      mapBuilder.put(InsightsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (insightsViewModelProvider)));
      mapBuilder.put(OnboardingViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (onboardingViewModelProvider)));
      mapBuilder.put(ReviewQueueViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (reviewQueueViewModelProvider)));
      mapBuilder.put(SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (settingsViewModelProvider)));
      mapBuilder.put(TodayViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (todayViewModelProvider)));
      mapBuilder.put(TransactionDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (transactionDetailViewModelProvider)));
      return mapBuilder.build();
    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.activityViewModelProvider = new SwitchingProvider<>(componentImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.insightsViewModelProvider = new SwitchingProvider<>(componentImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.onboardingViewModelProvider = new SwitchingProvider<>(componentImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.reviewQueueViewModelProvider = new SwitchingProvider<>(componentImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.settingsViewModelProvider = new SwitchingProvider<>(componentImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.todayViewModelProvider = new SwitchingProvider<>(componentImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.transactionDetailViewModelProvider = new SwitchingProvider<>(componentImpl, activityRetainedCImpl, viewModelCImpl, 6);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(hiltViewModelMapMapOfClassOfObjectAndProviderOfViewModelBuilder());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final ComponentImpl componentImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.componentImpl = componentImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.kiran.upitracker.ui.screens.activity.ActivityViewModel
          return (T) new ActivityViewModel(componentImpl.transactionRepositoryProvider.get(), componentImpl.rawMessageRepositoryProvider.get());

          case 1: // com.kiran.upitracker.ui.screens.insights.InsightsViewModel
          return (T) new InsightsViewModel(componentImpl.transactionRepositoryProvider.get(), viewModelCImpl.getDailySeriesUseCase(), viewModelCImpl.getCategoryBreakdownUseCase(), viewModelCImpl.getTopPayeesUseCase());

          case 2: // com.kiran.upitracker.ui.screens.onboarding.OnboardingViewModel
          return (T) new OnboardingViewModel(componentImpl.metadataRepositoryProvider.get(), componentImpl.dataStoreSettingsStoreProvider.get(), componentImpl.backfillSchedulerProvider.get());

          case 3: // com.kiran.upitracker.ui.screens.review.ReviewQueueViewModel
          return (T) new ReviewQueueViewModel(viewModelCImpl.getReviewQueueUseCase(), componentImpl.metadataRepositoryProvider.get(), viewModelCImpl.resolveReviewItemUseCase());

          case 4: // com.kiran.upitracker.ui.screens.settings.SettingsViewModel
          return (T) new SettingsViewModel(componentImpl.dataStoreSettingsStoreProvider.get(), componentImpl.metadataRepositoryProvider.get(), componentImpl.backfillSchedulerProvider.get(), componentImpl.csvExporterProvider.get(), componentImpl.ingestionLogStoreProvider.get());

          case 5: // com.kiran.upitracker.ui.screens.today.TodayViewModel
          return (T) new TodayViewModel(viewModelCImpl.getTodaySummaryUseCase(), viewModelCImpl.getMonthlyBudgetOverviewUseCase(), componentImpl.monthlyPlanRepositoryProvider.get(), componentImpl.metadataRepositoryProvider.get(), componentImpl.transactionRepositoryProvider.get());

          case 6: // com.kiran.upitracker.ui.screens.detail.TransactionDetailViewModel
          return (T) new TransactionDetailViewModel(componentImpl.transactionRepositoryProvider.get(), componentImpl.metadataRepositoryProvider.get(), componentImpl.defaultCategorizerProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends UpiTrackerApp_HiltComponents.ActivityRetainedC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    ActivityRetainedCImpl(ComponentImpl componentImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.componentImpl = componentImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(componentImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(componentImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final ComponentImpl componentImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.componentImpl = componentImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends UpiTrackerApp_HiltComponents.ServiceC {
    private final ComponentImpl componentImpl;

    private final ServiceCImpl serviceCImpl = this;

    ServiceCImpl(ComponentImpl componentImpl, Service serviceParam) {
      this.componentImpl = componentImpl;


    }

    @Override
    public void injectNotificationEnricher(NotificationEnricher notificationEnricher) {
      injectNotificationEnricher2(notificationEnricher);
    }

    private NotificationEnricher injectNotificationEnricher2(NotificationEnricher instance) {
      NotificationEnricher_MembersInjector.injectProcessor(instance, componentImpl.notificationEnrichmentProcessorProvider.get());
      return instance;
    }
  }

  private static final class ComponentImpl extends UpiTrackerApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final ComponentImpl componentImpl = this;

    Provider<ContentResolverSmsInboxReader> contentResolverSmsInboxReaderProvider;

    Provider<AppDatabase> provideDatabaseProvider;

    Provider<AllowlistBankSenderFilter> allowlistBankSenderFilterProvider;

    Provider<DefaultMessageClassifier> defaultMessageClassifierProvider;

    Provider<HdfcBankParser> hdfcBankParserProvider;

    Provider<SbiBankParser> sbiBankParserProvider;

    Provider<IciciBankParser> iciciBankParserProvider;

    Provider<AxisBankParser> axisBankParserProvider;

    Provider<KotakBankParser> kotakBankParserProvider;

    Provider<GenericUpiParser> genericUpiParserProvider;

    Provider<DefaultParserRegistry> defaultParserRegistryProvider;

    Provider<DefaultDuplicateResolver> defaultDuplicateResolverProvider;

    Provider<DefaultCategorizer> defaultCategorizerProvider;

    Provider<DataStoreSettingsStore> dataStoreSettingsStoreProvider;

    Provider<IngestionLogStore> ingestionLogStoreProvider;

    Provider<DefaultSmsIngestionService> defaultSmsIngestionServiceProvider;

    Provider<InboxBackfillWorker_AssistedFactory> inboxBackfillWorker_AssistedFactoryProvider;

    Provider<PaymentTagNotifier> paymentTagNotifierProvider;

    Provider<IngestWorker_AssistedFactory> ingestWorker_AssistedFactoryProvider;

    Provider<WorkManagerIngestScheduler> workManagerIngestSchedulerProvider;

    Provider<TransactionRepository> transactionRepositoryProvider;

    Provider<RawMessageRepository> rawMessageRepositoryProvider;

    Provider<MetadataRepository> metadataRepositoryProvider;

    Provider<BackfillScheduler> backfillSchedulerProvider;

    Provider<CsvExporter> csvExporterProvider;

    Provider<MonthlyPlanRepository> monthlyPlanRepositoryProvider;

    Provider<NotificationEnrichmentProcessor> notificationEnrichmentProcessorProvider;

    ComponentImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);
      initialize2(applicationContextModuleParam);

    }

    BankSenderDao bankSenderDao() {
      return DatabaseModule_ProvideBankSenderDaoFactory.provideBankSenderDao(provideDatabaseProvider.get());
    }

    TransactionDao transactionDao() {
      return DatabaseModule_ProvideTransactionDaoFactory.provideTransactionDao(provideDatabaseProvider.get());
    }

    RawMessageDao rawMessageDao() {
      return DatabaseModule_ProvideRawMessageDaoFactory.provideRawMessageDao(provideDatabaseProvider.get());
    }

    Set setOfBankParserBuilder() {
      SetBuilder setBuilder = SetBuilder.<BankParser>newSetBuilder(5);
      setBuilder.add(hdfcBankParserProvider.get());
      setBuilder.add(sbiBankParserProvider.get());
      setBuilder.add(iciciBankParserProvider.get());
      setBuilder.add(axisBankParserProvider.get());
      setBuilder.add(kotakBankParserProvider.get());
      return setBuilder.build();
    }

    Set<BankParser> setOfBankParser() {
      return setOfBankParserBuilder();
    }

    MerchantRuleDao merchantRuleDao() {
      return DatabaseModule_ProvideMerchantRuleDaoFactory.provideMerchantRuleDao(provideDatabaseProvider.get());
    }

    BackfillProcessor backfillProcessor() {
      return new BackfillProcessor(contentResolverSmsInboxReaderProvider.get(), allowlistBankSenderFilterProvider.get(), defaultSmsIngestionServiceProvider.get(), dataStoreSettingsStoreProvider.get());
    }

    Map mapOfStringAndProviderOfWorkerAssistedFactoryOfListenableWorkerBuilder() {
      MapBuilder mapBuilder = MapBuilder.<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>>newMapBuilder(2);
      mapBuilder.put("com.kiran.upitracker.ingestion.InboxBackfillWorker", ((Provider) (inboxBackfillWorker_AssistedFactoryProvider)));
      mapBuilder.put("com.kiran.upitracker.ingestion.IngestWorker", ((Provider) (ingestWorker_AssistedFactoryProvider)));
      return mapBuilder.build();
    }

    Map<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>> mapOfStringAndProviderOfWorkerAssistedFactoryOfListenableWorker(
        ) {
      return mapOfStringAndProviderOfWorkerAssistedFactoryOfListenableWorkerBuilder();
    }

    HiltWorkerFactory hiltWorkerFactory() {
      return WorkerFactoryModule_ProvideFactoryFactory.provideFactory(mapOfStringAndProviderOfWorkerAssistedFactoryOfListenableWorker());
    }

    CategoryDao categoryDao() {
      return DatabaseModule_ProvideCategoryDaoFactory.provideCategoryDao(provideDatabaseProvider.get());
    }

    MonthlyPlanDao monthlyPlanDao() {
      return DatabaseModule_ProvideMonthlyPlanDaoFactory.provideMonthlyPlanDao(provideDatabaseProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.contentResolverSmsInboxReaderProvider = DoubleCheck.provider(new SwitchingProvider<ContentResolverSmsInboxReader>(componentImpl, 1));
      this.provideDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<AppDatabase>(componentImpl, 3));
      this.allowlistBankSenderFilterProvider = DoubleCheck.provider(new SwitchingProvider<AllowlistBankSenderFilter>(componentImpl, 2));
      this.defaultMessageClassifierProvider = DoubleCheck.provider(new SwitchingProvider<DefaultMessageClassifier>(componentImpl, 5));
      this.hdfcBankParserProvider = DoubleCheck.provider(new SwitchingProvider<HdfcBankParser>(componentImpl, 7));
      this.sbiBankParserProvider = DoubleCheck.provider(new SwitchingProvider<SbiBankParser>(componentImpl, 8));
      this.iciciBankParserProvider = DoubleCheck.provider(new SwitchingProvider<IciciBankParser>(componentImpl, 9));
      this.axisBankParserProvider = DoubleCheck.provider(new SwitchingProvider<AxisBankParser>(componentImpl, 10));
      this.kotakBankParserProvider = DoubleCheck.provider(new SwitchingProvider<KotakBankParser>(componentImpl, 11));
      this.genericUpiParserProvider = DoubleCheck.provider(new SwitchingProvider<GenericUpiParser>(componentImpl, 12));
      this.defaultParserRegistryProvider = DoubleCheck.provider(new SwitchingProvider<DefaultParserRegistry>(componentImpl, 6));
      this.defaultDuplicateResolverProvider = DoubleCheck.provider(new SwitchingProvider<DefaultDuplicateResolver>(componentImpl, 13));
      this.defaultCategorizerProvider = DoubleCheck.provider(new SwitchingProvider<DefaultCategorizer>(componentImpl, 14));
      this.dataStoreSettingsStoreProvider = DoubleCheck.provider(new SwitchingProvider<DataStoreSettingsStore>(componentImpl, 15));
      this.ingestionLogStoreProvider = DoubleCheck.provider(new SwitchingProvider<IngestionLogStore>(componentImpl, 16));
      this.defaultSmsIngestionServiceProvider = DoubleCheck.provider(new SwitchingProvider<DefaultSmsIngestionService>(componentImpl, 4));
      this.inboxBackfillWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<InboxBackfillWorker_AssistedFactory>(componentImpl, 0));
      this.paymentTagNotifierProvider = DoubleCheck.provider(new SwitchingProvider<PaymentTagNotifier>(componentImpl, 18));
      this.ingestWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<IngestWorker_AssistedFactory>(componentImpl, 17));
      this.workManagerIngestSchedulerProvider = DoubleCheck.provider(new SwitchingProvider<WorkManagerIngestScheduler>(componentImpl, 19));
      this.transactionRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<TransactionRepository>(componentImpl, 20));
      this.rawMessageRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<RawMessageRepository>(componentImpl, 21));
      this.metadataRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<MetadataRepository>(componentImpl, 22));
      this.backfillSchedulerProvider = DoubleCheck.provider(new SwitchingProvider<BackfillScheduler>(componentImpl, 23));
      this.csvExporterProvider = DoubleCheck.provider(new SwitchingProvider<CsvExporter>(componentImpl, 24));
    }

    @SuppressWarnings("unchecked")
    private void initialize2(final ApplicationContextModule applicationContextModuleParam) {
      this.monthlyPlanRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<MonthlyPlanRepository>(componentImpl, 25));
      this.notificationEnrichmentProcessorProvider = DoubleCheck.provider(new SwitchingProvider<NotificationEnrichmentProcessor>(componentImpl, 26));
    }

    @Override
    public void injectUpiTrackerApp(UpiTrackerApp upiTrackerApp) {
      injectUpiTrackerApp2(upiTrackerApp);
    }

    @Override
    public void injectSmsReceiver(SmsReceiver smsReceiver) {
      injectSmsReceiver2(smsReceiver);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(componentImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(componentImpl);
    }

    private UpiTrackerApp injectUpiTrackerApp2(UpiTrackerApp instance) {
      UpiTrackerApp_MembersInjector.injectWorkerFactory(instance, hiltWorkerFactory());
      return instance;
    }

    private SmsReceiver injectSmsReceiver2(SmsReceiver instance2) {
      SmsReceiver_MembersInjector.injectIngestion(instance2, defaultSmsIngestionServiceProvider.get());
      SmsReceiver_MembersInjector.injectWorkScheduler(instance2, workManagerIngestSchedulerProvider.get());
      SmsReceiver_MembersInjector.injectPaymentTagNotifier(instance2, paymentTagNotifierProvider.get());
      return instance2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final ComponentImpl componentImpl;

      private final int id;

      SwitchingProvider(ComponentImpl componentImpl, int id) {
        this.componentImpl = componentImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.kiran.upitracker.ingestion.InboxBackfillWorker_AssistedFactory
          return (T) new InboxBackfillWorker_AssistedFactory() {
            @Override
            public InboxBackfillWorker create(Context appContext, WorkerParameters workerParams) {
              return new InboxBackfillWorker(appContext, workerParams, componentImpl.backfillProcessor(), componentImpl.dataStoreSettingsStoreProvider.get());
            }
          };

          case 1: // com.kiran.upitracker.ingestion.ContentResolverSmsInboxReader
          return (T) new ContentResolverSmsInboxReader(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule));

          case 2: // com.kiran.upitracker.parsing.AllowlistBankSenderFilter
          return (T) new AllowlistBankSenderFilter(componentImpl.bankSenderDao());

          case 3: // com.kiran.upitracker.data.db.AppDatabase
          return (T) DatabaseModule_ProvideDatabaseFactory.provideDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule));

          case 4: // com.kiran.upitracker.ingestion.DefaultSmsIngestionService
          return (T) new DefaultSmsIngestionService(componentImpl.provideDatabaseProvider.get(), componentImpl.transactionDao(), componentImpl.rawMessageDao(), componentImpl.allowlistBankSenderFilterProvider.get(), componentImpl.defaultMessageClassifierProvider.get(), componentImpl.defaultParserRegistryProvider.get(), componentImpl.defaultDuplicateResolverProvider.get(), componentImpl.defaultCategorizerProvider.get(), componentImpl.dataStoreSettingsStoreProvider.get(), componentImpl.ingestionLogStoreProvider.get());

          case 5: // com.kiran.upitracker.parsing.DefaultMessageClassifier
          return (T) new DefaultMessageClassifier();

          case 6: // com.kiran.upitracker.parsing.DefaultParserRegistry
          return (T) new DefaultParserRegistry(componentImpl.setOfBankParser(), componentImpl.genericUpiParserProvider.get());

          case 7: // com.kiran.upitracker.parsing.banks.HdfcBankParser
          return (T) new HdfcBankParser();

          case 8: // com.kiran.upitracker.parsing.banks.SbiBankParser
          return (T) new SbiBankParser();

          case 9: // com.kiran.upitracker.parsing.banks.IciciBankParser
          return (T) new IciciBankParser();

          case 10: // com.kiran.upitracker.parsing.banks.AxisBankParser
          return (T) new AxisBankParser();

          case 11: // com.kiran.upitracker.parsing.banks.KotakBankParser
          return (T) new KotakBankParser();

          case 12: // com.kiran.upitracker.parsing.GenericUpiParser
          return (T) new GenericUpiParser();

          case 13: // com.kiran.upitracker.domain.DefaultDuplicateResolver
          return (T) new DefaultDuplicateResolver(componentImpl.transactionDao());

          case 14: // com.kiran.upitracker.domain.DefaultCategorizer
          return (T) new DefaultCategorizer(componentImpl.merchantRuleDao());

          case 15: // com.kiran.upitracker.data.settings.DataStoreSettingsStore
          return (T) new DataStoreSettingsStore(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule));

          case 16: // com.kiran.upitracker.ingestion.IngestionLogStore
          return (T) new IngestionLogStore();

          case 17: // com.kiran.upitracker.ingestion.IngestWorker_AssistedFactory
          return (T) new IngestWorker_AssistedFactory() {
            @Override
            public IngestWorker create(Context appContext2, WorkerParameters workerParams2) {
              return new IngestWorker(appContext2, workerParams2, componentImpl.defaultSmsIngestionServiceProvider.get(), componentImpl.paymentTagNotifierProvider.get());
            }
          };

          case 18: // com.kiran.upitracker.ingestion.PaymentTagNotifier
          return (T) new PaymentTagNotifier(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule), componentImpl.transactionDao());

          case 19: // com.kiran.upitracker.ingestion.WorkManagerIngestScheduler
          return (T) new WorkManagerIngestScheduler(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule));

          case 20: // com.kiran.upitracker.data.repo.TransactionRepository
          return (T) new TransactionRepository(componentImpl.transactionDao());

          case 21: // com.kiran.upitracker.data.repo.RawMessageRepository
          return (T) new RawMessageRepository(componentImpl.provideDatabaseProvider.get(), componentImpl.rawMessageDao(), componentImpl.transactionDao(), componentImpl.defaultCategorizerProvider.get());

          case 22: // com.kiran.upitracker.data.repo.MetadataRepository
          return (T) new MetadataRepository(componentImpl.provideDatabaseProvider.get(), componentImpl.categoryDao(), componentImpl.merchantRuleDao(), componentImpl.bankSenderDao(), componentImpl.transactionDao(), componentImpl.rawMessageDao(), componentImpl.dataStoreSettingsStoreProvider.get(), componentImpl.monthlyPlanDao());

          case 23: // com.kiran.upitracker.ingestion.BackfillScheduler
          return (T) new BackfillScheduler(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule));

          case 24: // com.kiran.upitracker.export.CsvExporter
          return (T) new CsvExporter(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule), componentImpl.transactionRepositoryProvider.get(), componentImpl.metadataRepositoryProvider.get());

          case 25: // com.kiran.upitracker.data.repo.MonthlyPlanRepository
          return (T) new MonthlyPlanRepository(componentImpl.provideDatabaseProvider.get(), componentImpl.monthlyPlanDao());

          case 26: // com.kiran.upitracker.ingestion.NotificationEnrichmentProcessor
          return (T) new NotificationEnrichmentProcessor(componentImpl.transactionDao(), componentImpl.defaultCategorizerProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
