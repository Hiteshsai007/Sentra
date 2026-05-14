package com.sentra.app.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.sentra.app.data.repository.DeviceRepository;
import com.sentra.app.data.repository.EventRepository;
import dagger.internal.DaggerGenerated;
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
public final class UploadRetryWorker_Factory {
  private final Provider<EventRepository> eventRepositoryProvider;

  private final Provider<DeviceRepository> deviceRepositoryProvider;

  public UploadRetryWorker_Factory(Provider<EventRepository> eventRepositoryProvider,
      Provider<DeviceRepository> deviceRepositoryProvider) {
    this.eventRepositoryProvider = eventRepositoryProvider;
    this.deviceRepositoryProvider = deviceRepositoryProvider;
  }

  public UploadRetryWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, eventRepositoryProvider.get(), deviceRepositoryProvider.get());
  }

  public static UploadRetryWorker_Factory create(Provider<EventRepository> eventRepositoryProvider,
      Provider<DeviceRepository> deviceRepositoryProvider) {
    return new UploadRetryWorker_Factory(eventRepositoryProvider, deviceRepositoryProvider);
  }

  public static UploadRetryWorker newInstance(Context context, WorkerParameters params,
      EventRepository eventRepository, DeviceRepository deviceRepository) {
    return new UploadRetryWorker(context, params, eventRepository, deviceRepository);
  }
}
