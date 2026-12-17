package io.openbeta.work.di

import androidx.work.WorkManager
import io.openbeta.work.BackgroundWorkScheduler
import io.openbeta.work.WorkManagerBackgroundWorkScheduler
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual val workModule = module {

  single<WorkManager> {
    WorkManager.getInstance(androidContext())
  }

  single<BackgroundWorkScheduler> {
    WorkManagerBackgroundWorkScheduler(
      workManager = get<WorkManager>(),
    )
  }
}
