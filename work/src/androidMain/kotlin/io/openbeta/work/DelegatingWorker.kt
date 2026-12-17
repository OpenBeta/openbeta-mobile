package io.openbeta.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.qualifier.named

internal class DelegatingWorker(
  context: Context,
  parameters: WorkerParameters,
) : CoroutineWorker(
    context,
    parameters,
  ),
  KoinComponent {

  override suspend fun doWork(): Result {
    val workerName = requireNotNull(inputData.getString(WORKER_NAME_KEY))
    val succeeded = get<BackgroundWorker>(named(workerName)).doWork(
      input = requireNotNull(inputData.getString(INPUT_KEY)),
      progress = { _, _ -> },
    )
    return if (succeeded) Result.success() else Result.failure()
  }
}
