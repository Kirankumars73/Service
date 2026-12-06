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
public final class AxisBankParser_Factory implements Factory<AxisBankParser> {
  @Override
  public AxisBankParser get() {
    return newInstance();
  }

  public static AxisBankParser_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static AxisBankParser newInstance() {
    return new AxisBankParser();
  }

  private static final class InstanceHolder {
    static final AxisBankParser_Factory INSTANCE = new AxisBankParser_Factory();
  }
}
