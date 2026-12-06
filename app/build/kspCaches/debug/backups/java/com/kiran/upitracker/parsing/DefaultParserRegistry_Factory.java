package com.kiran.upitracker.parsing;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import java.util.Set;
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
public final class DefaultParserRegistry_Factory implements Factory<DefaultParserRegistry> {
  private final Provider<Set<BankParser>> bankParsersProvider;

  private final Provider<GenericUpiParser> genericUpiParserProvider;

  private DefaultParserRegistry_Factory(Provider<Set<BankParser>> bankParsersProvider,
      Provider<GenericUpiParser> genericUpiParserProvider) {
    this.bankParsersProvider = bankParsersProvider;
    this.genericUpiParserProvider = genericUpiParserProvider;
  }

  @Override
  public DefaultParserRegistry get() {
    return newInstance(bankParsersProvider.get(), genericUpiParserProvider.get());
  }

  public static DefaultParserRegistry_Factory create(Provider<Set<BankParser>> bankParsersProvider,
      Provider<GenericUpiParser> genericUpiParserProvider) {
    return new DefaultParserRegistry_Factory(bankParsersProvider, genericUpiParserProvider);
  }

  public static DefaultParserRegistry newInstance(Set<BankParser> bankParsers,
      GenericUpiParser genericUpiParser) {
    return new DefaultParserRegistry(bankParsers, genericUpiParser);
  }
}
