package com.sentra.app.service;

import com.sentra.app.api.SentraApiService;
import com.sentra.app.data.repository.DeviceRepository;
import com.sentra.app.data.repository.EventRepository;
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
public final class TriggerService_MembersInjector implements MembersInjector<TriggerService> {
  private final Provider<DeviceRepository> deviceRepositoryProvider;

  private final Provider<EventRepository> eventRepositoryProvider;

  private final Provider<SentraApiService> apiProvider;

  public TriggerService_MembersInjector(Provider<DeviceRepository> deviceRepositoryProvider,
      Provider<EventRepository> eventRepositoryProvider, Provider<SentraApiService> apiProvider) {
    this.deviceRepositoryProvider = deviceRepositoryProvider;
    this.eventRepositoryProvider = eventRepositoryProvider;
    this.apiProvider = apiProvider;
  }

  public static MembersInjector<TriggerService> create(
      Provider<DeviceRepository> deviceRepositoryProvider,
      Provider<EventRepository> eventRepositoryProvider, Provider<SentraApiService> apiProvider) {
    return new TriggerService_MembersInjector(deviceRepositoryProvider, eventRepositoryProvider, apiProvider);
  }

  @Override
  public void injectMembers(TriggerService instance) {
    injectDeviceRepository(instance, deviceRepositoryProvider.get());
    injectEventRepository(instance, eventRepositoryProvider.get());
    injectApi(instance, apiProvider.get());
  }

  @InjectedFieldSignature("com.sentra.app.service.TriggerService.deviceRepository")
  public static void injectDeviceRepository(TriggerService instance,
      DeviceRepository deviceRepository) {
    instance.deviceRepository = deviceRepository;
  }

  @InjectedFieldSignature("com.sentra.app.service.TriggerService.eventRepository")
  public static void injectEventRepository(TriggerService instance,
      EventRepository eventRepository) {
    instance.eventRepository = eventRepository;
  }

  @InjectedFieldSignature("com.sentra.app.service.TriggerService.api")
  public static void injectApi(TriggerService instance, SentraApiService api) {
    instance.api = api;
  }
}
