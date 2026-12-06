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
public final class KotakBankParser_Factory implements Factory<KotakBankParser> {
  @Override
  public KotakBankParser get() {
    return newInstance();
  }

  public static KotakBankParser_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static KotakBankParser newInstance() {
    return new KotakBankParser();
  }

  private static final class InstanceHolder {
    static final KotakBankParser_Factory INSTANCE = new KotakBankParser_Factory();
  }
}
