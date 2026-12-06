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
public final class HdfcBankParser_Factory implements Factory<HdfcBankParser> {
  @Override
  public HdfcBankParser get() {
    return newInstance();
  }

  public static HdfcBankParser_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static HdfcBankParser newInstance() {
    return new HdfcBankParser();
  }

  private static final class InstanceHolder {
    static final HdfcBankParser_Factory INSTANCE = new HdfcBankParser_Factory();
  }
}
