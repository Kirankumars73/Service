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
public final class GenericUpiParser_Factory implements Factory<GenericUpiParser> {
  @Override
  public GenericUpiParser get() {
    return newInstance();
  }

  public static GenericUpiParser_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static GenericUpiParser newInstance() {
    return new GenericUpiParser();
  }

  private static final class InstanceHolder {
    static final GenericUpiParser_Factory INSTANCE = new GenericUpiParser_Factory();
  }
}
