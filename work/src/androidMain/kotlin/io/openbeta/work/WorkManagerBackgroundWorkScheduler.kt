package io.openbeta.work

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.flow.map

internal class WorkManagerBackgroundWorkScheduler(
  private val workManager: WorkManager,
) : BackgroundWorkScheduler {

  override fun enqueue(request: BackgroundWorkRequest) {
    workManager.enqueueUniqueWork(
      uniqueWorkName = request.id,
      existingWorkPolicy = ExistingWorkPolicy.KEEP,
      request = OneTimeWorkRequestBuilder<DelegatingWorker>()
        .setInputData(
          workDataOf(
            WORKER_NAME_KEY to request.workerName,
            INPUT_KEY to request.input,
          ),
        )
        .addTag(request.workerName)
        .addTag(WORK_ID_TAG_PREFIX + request.id)
        .build(),
    )
  }

  override fun workStates(workerName: String) = workManager
    .getWorkInfosByTagFlow(workerName)
    .map { workInfos ->
      workInfos
        .groupBy { workInfo -> workInfo.workId }
        .mapValues { (_, attempts) ->
          val latest = attempts.firstOrNull { workInfo -> !workInfo.state.isFinished } ?: attempts.first()
          latest.state.toBackgroundWorkState()
        }
    }
}

private val WorkInfo.workId
  get() = tags
    .first { tag -> tag.startsWith(WORK_ID_TAG_PREFIX) }
    .removePrefix(WORK_ID_TAG_PREFIX)

private fun WorkInfo.State.toBackgroundWorkState() = when (this) {
  WorkInfo.State.ENQUEUED,
  WorkInfo.State.BLOCKED,
  -> BackgroundWorkState.Pending

  WorkInfo.State.RUNNING -> BackgroundWorkState.Running

  WorkInfo.State.SUCCEEDED -> BackgroundWorkState.Succeeded

  WorkInfo.State.FAILED,
  WorkInfo.State.CANCELLED,
  -> BackgroundWorkState.Failed
}
