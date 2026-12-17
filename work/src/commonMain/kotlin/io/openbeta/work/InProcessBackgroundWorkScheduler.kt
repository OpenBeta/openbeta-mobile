package io.openbeta.work

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

internal class InProcessBackgroundWorkScheduler(
  private val workerProvider: (String) -> BackgroundWorker,
  private val taskProvider: BackgroundWorkTaskProvider,
  coroutineContext: CoroutineContext,
) : BackgroundWorkScheduler {

  private val coroutineScope = CoroutineScope(SupervisorJob() + coroutineContext)
  private val works = MutableStateFlow(emptyMap<String, Work>())

  override fun enqueue(request: BackgroundWorkRequest) {
    val running = Work(
      workerName = request.workerName,
      state = BackgroundWorkState.Running,
    )
    val previous = works.getAndUpdate { current ->
      if (current[request.id]?.state == BackgroundWorkState.Running) current else current + (request.id to running)
    }
    if (previous[request.id]?.state != BackgroundWorkState.Running) {
      coroutineScope.launch { run(request) }
    }
  }

  override fun workStates(workerName: String) = works
    .map { current ->
      current
        .filterValues { work -> work.workerName == workerName }
        .mapValues { (_, work) -> work.state }
    }
    .distinctUntilChanged()

  private suspend fun run(request: BackgroundWorkRequest) {
    val job = currentCoroutineContext().job
    val task = taskProvider.begin(
      workId = request.id,
      title = request.title,
      onExpiration = { job.cancel() },
    )
    var succeeded = false
    try {
      succeeded = workerProvider(request.workerName).doWork(
        input = request.input,
        progress = task::updateProgress,
      )
    } finally {
      task.end(success = succeeded)
      works.update { current ->
        current + (
          request.id to Work(
            workerName = request.workerName,
            state = if (succeeded) BackgroundWorkState.Succeeded else BackgroundWorkState.Failed,
          )
        )
      }
    }
  }

  private data class Work(
    val workerName: String,
    val state: BackgroundWorkState,
  )
}
