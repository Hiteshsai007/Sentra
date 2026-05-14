package com.sentra.app.ui.viewmodel;

import com.sentra.app.api.SentraApiService;
import com.sentra.app.data.repository.DeviceRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class ContactsViewModel_Factory implements Factory<ContactsViewModel> {
  private final Provider<SentraApiService> apiProvider;

  private final Provider<DeviceRepository> deviceRepositoryProvider;

  public ContactsViewModel_Factory(Provider<SentraApiService> apiProvider,
      Provider<DeviceRepository> deviceRepositoryProvider) {
    this.apiProvider = apiProvider;
    this.deviceRepositoryProvider = deviceRepositoryProvider;
  }

  @Override
  public ContactsViewModel get() {
    return newInstance(apiProvider.get(), deviceRepositoryProvider.get());
  }

  public static ContactsViewModel_Factory create(Provider<SentraApiService> apiProvider,
      Provider<DeviceRepository> deviceRepositoryProvider) {
    return new ContactsViewModel_Factory(apiProvider, deviceRepositoryProvider);
  }

  public static ContactsViewModel newInstance(SentraApiService api,
      DeviceRepository deviceRepository) {
    return new ContactsViewModel(api, deviceRepository);
  }
}
