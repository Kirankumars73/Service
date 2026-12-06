package com.kiran.upitracker.domain.usecase;

import com.kiran.upitracker.data.repo.RawMessageRepository;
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
public final class GetReviewQueueUseCase_Factory implements Factory<GetReviewQueueUseCase> {
  private final Provider<RawMessageRepository> rawMessageRepositoryProvider;

  private GetReviewQueueUseCase_Factory(
      Provider<RawMessageRepository> rawMessageRepositoryProvider) {
    this.rawMessageRepositoryProvider = rawMessageRepositoryProvider;
  }

  @Override
  public GetReviewQueueUseCase get() {
    return newInstance(rawMessageRepositoryProvider.get());
  }

  public static GetReviewQueueUseCase_Factory create(
      Provider<RawMessageRepository> rawMessageRepositoryProvider) {
    return new GetReviewQueueUseCase_Factory(rawMessageRepositoryProvider);
  }

  public static GetReviewQueueUseCase newInstance(RawMessageRepository rawMessageRepository) {
    return new GetReviewQueueUseCase(rawMessageRepository);
  }
}
