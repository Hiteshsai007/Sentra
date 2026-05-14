package com.sentra.app.data.repository;

import android.content.Context;
import com.sentra.app.api.SentraApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class LocationRepository_Factory implements Factory<LocationRepository> {
  private final Provider<SentraApiService> apiProvider;

  private final Provider<Context> contextProvider;

  public LocationRepository_Factory(Provider<SentraApiService> apiProvider,
      Provider<Context> contextProvider) {
    this.apiProvider = apiProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public LocationRepository get() {
    return newInstance(apiProvider.get(), contextProvider.get());
  }

  public static LocationRepository_Factory create(Provider<SentraApiService> apiProvider,
      Provider<Context> contextProvider) {
    return new LocationRepository_Factory(apiProvider, contextProvider);
  }

  public static LocationRepository newInstance(SentraApiService api, Context context) {
    return new LocationRepository(api, context);
  }
}
