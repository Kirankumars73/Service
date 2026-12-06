package com.kiran.upitracker.domain;

import com.kiran.upitracker.data.db.dao.MerchantRuleDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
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
public final class DefaultCategorizer_Factory implements Factory<DefaultCategorizer> {
  private final Provider<MerchantRuleDao> merchantRuleDaoProvider;

  private DefaultCategorizer_Factory(Provider<MerchantRuleDao> merchantRuleDaoProvider) {
    this.merchantRuleDaoProvider = merchantRuleDaoProvider;
  }

  @Override
  public DefaultCategorizer get() {
    return newInstance(merchantRuleDaoProvider.get());
  }

  public static DefaultCategorizer_Factory create(
      Provider<MerchantRuleDao> merchantRuleDaoProvider) {
    return new DefaultCategorizer_Factory(merchantRuleDaoProvider);
  }

  public static DefaultCategorizer newInstance(MerchantRuleDao merchantRuleDao) {
    return new DefaultCategorizer(merchantRuleDao);
  }
}
