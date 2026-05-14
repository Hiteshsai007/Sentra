package com.sentra.app.ui.viewmodel;

import android.content.Context;
import com.sentra.app.data.local.dao.EventDao;
import com.sentra.app.data.repository.DeviceRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<DeviceRepository> deviceRepositoryProvider;

  private final Provider<EventDao> eventDaoProvider;

  private final Provider<Context> contextProvider;

  public HomeViewModel_Factory(Provider<DeviceRepository> deviceRepositoryProvider,
      Provider<EventDao> eventDaoProvider, Provider<Context> contextProvider) {
    this.deviceRepositoryProvider = deviceRepositoryProvider;
    this.eventDaoProvider = eventDaoProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(deviceRepositoryProvider.get(), eventDaoProvider.get(), contextProvider.get());
  }

  public static HomeViewModel_Factory create(Provider<DeviceRepository> deviceRepositoryProvider,
      Provider<EventDao> eventDaoProvider, Provider<Context> contextProvider) {
    return new HomeViewModel_Factory(deviceRepositoryProvider, eventDaoProvider, contextProvider);
  }

  public static HomeViewModel newInstance(DeviceRepository deviceRepository, EventDao eventDao,
      Context context) {
    return new HomeViewModel(deviceRepository, eventDao, context);
  }
}
