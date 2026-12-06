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
public final class IciciBankParser_Factory implements Factory<IciciBankParser> {
  @Override
  public IciciBankParser get() {
    return newInstance();
  }

  public static IciciBankParser_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static IciciBankParser newInstance() {
    return new IciciBankParser();
  }

  private static final class InstanceHolder {
    static final IciciBankParser_Factory INSTANCE = new IciciBankParser_Factory();
  }
}
