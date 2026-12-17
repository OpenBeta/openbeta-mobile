package io.openbeta.work.di

import io.openbeta.util.coroutines.di.DefaultContext
import io.openbeta.work.BackgroundWorkScheduler
import io.openbeta.work.BackgroundWorkTaskProvider
import io.openbeta.work.BackgroundWorker
import io.openbeta.work.InProcessBackgroundWorkScheduler
import org.koin.core.qualifier.named
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

actual val workModule = module {

  single<BackgroundWorkScheduler> {
    InProcessBackgroundWorkScheduler(
      workerProvider = { workerName -> get<BackgroundWorker>(named(workerName)) },
      taskProvider = get<BackgroundWorkTaskProvider>(),
      coroutineContext = get<CoroutineContext>(DefaultContext),
    )
  }
}
