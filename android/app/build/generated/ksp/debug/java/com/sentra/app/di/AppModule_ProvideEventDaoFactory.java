package com.sentra.app.di;

import com.sentra.app.data.local.SentraDatabase;
import com.sentra.app.data.local.dao.EventDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideEventDaoFactory implements Factory<EventDao> {
  private final Provider<SentraDatabase> databaseProvider;

  public AppModule_ProvideEventDaoFactory(Provider<SentraDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public EventDao get() {
    return provideEventDao(databaseProvider.get());
  }

  public static AppModule_ProvideEventDaoFactory create(Provider<SentraDatabase> databaseProvider) {
    return new AppModule_ProvideEventDaoFactory(databaseProvider);
  }

  public static EventDao provideEventDao(SentraDatabase database) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideEventDao(database));
  }
}
