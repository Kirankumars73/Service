package com.kiran.upitracker.app;

import com.kiran.upitracker.data.settings.SettingsStore;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<SettingsStore> settingsStoreProvider;

  private MainActivity_MembersInjector(Provider<SettingsStore> settingsStoreProvider) {
    this.settingsStoreProvider = settingsStoreProvider;
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectSettingsStore(instance, settingsStoreProvider.get());
  }

  public static MembersInjector<MainActivity> create(
      Provider<SettingsStore> settingsStoreProvider) {
    return new MainActivity_MembersInjector(settingsStoreProvider);
  }

  @InjectedFieldSignature("com.kiran.upitracker.app.MainActivity.settingsStore")
  public static void injectSettingsStore(MainActivity instance, SettingsStore settingsStore) {
    instance.settingsStore = settingsStore;
  }
}
