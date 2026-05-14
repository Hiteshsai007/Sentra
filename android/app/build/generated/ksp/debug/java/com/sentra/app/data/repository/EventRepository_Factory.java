package com.sentra.app.data.repository;

import com.sentra.app.api.SentraApiService;
import com.sentra.app.data.local.dao.EventDao;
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
public final class EventRepository_Factory implements Factory<EventRepository> {
  private final Provider<SentraApiService> apiProvider;

  private final Provider<EventDao> eventDaoProvider;

  public EventRepository_Factory(Provider<SentraApiService> apiProvider,
      Provider<EventDao> eventDaoProvider) {
    this.apiProvider = apiProvider;
    this.eventDaoProvider = eventDaoProvider;
  }

  @Override
  public EventRepository get() {
    return newInstance(apiProvider.get(), eventDaoProvider.get());
  }

  public static EventRepository_Factory create(Provider<SentraApiService> apiProvider,
      Provider<EventDao> eventDaoProvider) {
    return new EventRepository_Factory(apiProvider, eventDaoProvider);
  }

  public static EventRepository newInstance(SentraApiService api, EventDao eventDao) {
    return new EventRepository(api, eventDao);
  }
}
