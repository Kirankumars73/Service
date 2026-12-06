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
public final class ResolveReviewItemUseCase_Factory implements Factory<ResolveReviewItemUseCase> {
  private final Provider<RawMessageRepository> rawMessageRepositoryProvider;

  private ResolveReviewItemUseCase_Factory(
      Provider<RawMessageRepository> rawMessageRepositoryProvider) {
    this.rawMessageRepositoryProvider = rawMessageRepositoryProvider;
  }

  @Override
  public ResolveReviewItemUseCase get() {
    return newInstance(rawMessageRepositoryProvider.get());
  }

  public static ResolveReviewItemUseCase_Factory create(
      Provider<RawMessageRepository> rawMessageRepositoryProvider) {
    return new ResolveReviewItemUseCase_Factory(rawMessageRepositoryProvider);
  }

  public static ResolveReviewItemUseCase newInstance(RawMessageRepository rawMessageRepository) {
    return new ResolveReviewItemUseCase(rawMessageRepository);
  }
}
