package com.sentra.app.ui.viewmodel;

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
public final class OnboardingViewModel_Factory implements Factory<OnboardingViewModel> {
  private final Provider<DeviceRepository> deviceRepositoryProvider;

  public OnboardingViewModel_Factory(Provider<DeviceRepository> deviceRepositoryProvider) {
    this.deviceRepositoryProvider = deviceRepositoryProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(deviceRepositoryProvider.get());
  }

  public static OnboardingViewModel_Factory create(
      Provider<DeviceRepository> deviceRepositoryProvider) {
    return new OnboardingViewModel_Factory(deviceRepositoryProvider);
  }

  public static OnboardingViewModel newInstance(DeviceRepository deviceRepository) {
    return new OnboardingViewModel(deviceRepository);
  }
}
