package com.kiran.upitracker.ui.screens.review;

import com.kiran.upitracker.data.repo.MetadataRepository;
import com.kiran.upitracker.domain.usecase.GetReviewQueueUseCase;
import com.kiran.upitracker.domain.usecase.ResolveReviewItemUseCase;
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
public final class ReviewQueueViewModel_Factory implements Factory<ReviewQueueViewModel> {
  private final Provider<GetReviewQueueUseCase> getReviewQueueProvider;

  private final Provider<MetadataRepository> metadataRepositoryProvider;

  private final Provider<ResolveReviewItemUseCase> resolveReviewItemProvider;

  private ReviewQueueViewModel_Factory(Provider<GetReviewQueueUseCase> getReviewQueueProvider,
      Provider<MetadataRepository> metadataRepositoryProvider,
      Provider<ResolveReviewItemUseCase> resolveReviewItemProvider) {
    this.getReviewQueueProvider = getReviewQueueProvider;
    this.metadataRepositoryProvider = metadataRepositoryProvider;
    this.resolveReviewItemProvider = resolveReviewItemProvider;
  }

  @Override
  public ReviewQueueViewModel get() {
    return newInstance(getReviewQueueProvider.get(), metadataRepositoryProvider.get(), resolveReviewItemProvider.get());
  }

  public static ReviewQueueViewModel_Factory create(
      Provider<GetReviewQueueUseCase> getReviewQueueProvider,
      Provider<MetadataRepository> metadataRepositoryProvider,
      Provider<ResolveReviewItemUseCase> resolveReviewItemProvider) {
    return new ReviewQueueViewModel_Factory(getReviewQueueProvider, metadataRepositoryProvider, resolveReviewItemProvider);
  }

  public static ReviewQueueViewModel newInstance(GetReviewQueueUseCase getReviewQueue,
      MetadataRepository metadataRepository, ResolveReviewItemUseCase resolveReviewItem) {
    return new ReviewQueueViewModel(getReviewQueue, metadataRepository, resolveReviewItem);
  }
}
