package com.kiran.upitracker.parsing;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class DefaultMessageClassifier_Factory implements Factory<DefaultMessageClassifier> {
  @Override
  public DefaultMessageClassifier get() {
    return newInstance();
  }

  public static DefaultMessageClassifier_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static DefaultMessageClassifier newInstance() {
    return new DefaultMessageClassifier();
  }

  private static final class InstanceHolder {
    static final DefaultMessageClassifier_Factory INSTANCE = new DefaultMessageClassifier_Factory();
  }
}
