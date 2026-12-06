package com.kiran.upitracker.ingestion;

import androidx.hilt.work.WorkerAssistedFactory;
import androidx.work.ListenableWorker;
import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.codegen.OriginatingElement;
import dagger.hilt.components.SingletonComponent;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import javax.annotation.processing.Generated;

@Generated("androidx.hilt.AndroidXHiltProcessor")
@Module
@InstallIn(SingletonComponent.class)
@OriginatingElement(
    topLevelClass = InboxBackfillWorker.class
)
public interface InboxBackfillWorker_HiltModule {
  @Binds
  @IntoMap
  @StringKey("com.kiran.upitracker.ingestion.InboxBackfillWorker")
  WorkerAssistedFactory<? extends ListenableWorker> bind(
      InboxBackfillWorker_AssistedFactory factory);
}
