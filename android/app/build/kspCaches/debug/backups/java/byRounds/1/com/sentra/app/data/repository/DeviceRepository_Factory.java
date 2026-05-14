package com.sentra.app.data.repository;

import androidx.datastore.core.DataStore;
import androidx.datastore.preferences.core.Preferences;
import com.sentra.app.api.SentraApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "deprecation"
})
public final class DeviceRepository_Factory implements Factory<DeviceRepository> {
  private final Provider<SentraApiService> apiProvider;

  private final Provider<DataStore<Preferences>> dataStoreProvider;

  public DeviceRepository_Factory(Provider<SentraApiService> apiProvider,
      Provider<DataStore<Preferences>> dataStoreProvider) {
    this.apiProvider = apiProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public DeviceRepository get() {
    return newInstance(apiProvider.get(), dataStoreProvider.get());
  }

  public static DeviceRepository_Factory create(Provider<SentraApiService> apiProvider,
      Provider<DataStore<Preferences>> dataStoreProvider) {
    return new DeviceRepository_Factory(apiProvider, dataStoreProvider);
  }

  public static DeviceRepository newInstance(SentraApiService api,
      DataStore<Preferences> dataStore) {
    return new DeviceRepository(api, dataStore);
  }
}
