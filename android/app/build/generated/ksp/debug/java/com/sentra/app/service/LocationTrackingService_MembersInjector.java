package com.sentra.app.service;

import com.sentra.app.data.repository.DeviceRepository;
import com.sentra.app.data.repository.LocationRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class LocationTrackingService_MembersInjector implements MembersInjector<LocationTrackingService> {
  private final Provider<DeviceRepository> deviceRepositoryProvider;

  private final Provider<LocationRepository> locationRepositoryProvider;

  public LocationTrackingService_MembersInjector(
      Provider<DeviceRepository> deviceRepositoryProvider,
      Provider<LocationRepository> locationRepositoryProvider) {
    this.deviceRepositoryProvider = deviceRepositoryProvider;
    this.locationRepositoryProvider = locationRepositoryProvider;
  }

  public static MembersInjector<LocationTrackingService> create(
      Provider<DeviceRepository> deviceRepositoryProvider,
      Provider<LocationRepository> locationRepositoryProvider) {
    return new LocationTrackingService_MembersInjector(deviceRepositoryProvider, locationRepositoryProvider);
  }

  @Override
  public void injectMembers(LocationTrackingService instance) {
    injectDeviceRepository(instance, deviceRepositoryProvider.get());
    injectLocationRepository(instance, locationRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.sentra.app.service.LocationTrackingService.deviceRepository")
  public static void injectDeviceRepository(LocationTrackingService instance,
      DeviceRepository deviceRepository) {
    instance.deviceRepository = deviceRepository;
  }

  @InjectedFieldSignature("com.sentra.app.service.LocationTrackingService.locationRepository")
  public static void injectLocationRepository(LocationTrackingService instance,
      LocationRepository locationRepository) {
    instance.locationRepository = locationRepository;
  }
}
