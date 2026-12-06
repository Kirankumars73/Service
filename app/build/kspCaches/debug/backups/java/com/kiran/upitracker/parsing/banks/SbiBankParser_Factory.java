package com.kiran.upitracker.parsing.banks;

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
public final class SbiBankParser_Factory implements Factory<SbiBankParser> {
  @Override
  public SbiBankParser get() {
    return newInstance();
  }

  public static SbiBankParser_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static SbiBankParser newInstance() {
    return new SbiBankParser();
  }

  private static final class InstanceHolder {
    static final SbiBankParser_Factory INSTANCE = new SbiBankParser_Factory();
  }
}
