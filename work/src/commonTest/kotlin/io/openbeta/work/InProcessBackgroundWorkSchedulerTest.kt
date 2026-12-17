package io.openbeta.work

import app.cash.turbine.test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class InProcessBackgroundWorkSchedulerTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val taskProvider = FakeBackgroundWorkTaskProvider()
  private val worker = FakeBackgroundWorker()
  private val otherWorker = FakeBackgroundWorker()
  private val scheduler = InProcessBackgroundWorkScheduler(
    workerProvider = { workerName -> if (workerName == WORKER_NAME) worker else otherWorker },
    taskProvider = taskProvider,
    coroutineContext = testDispatcher,
  )

  @Test
  fun enqueueRunsWorkerWithInput() = runTest(testDispatcher) {
    scheduler.enqueue(request)

    assertEquals(
      listOf(INPUT),
      worker.inputs,
    )
  }

  @Test
  fun enqueueBeginsTaskWithIdAndTitle() = runTest(testDispatcher) {
    scheduler.enqueue(request)

    assertEquals(
      listOf(WORK_ID to TITLE),
      taskProvider.tasks.map { task -> task.workId to task.title },
    )
  }

  @Test
  fun workStatesEmitsRunningThenSucceeded() = runTest(testDispatcher) {
    scheduler.workStates(WORKER_NAME).test {
      assertEquals(emptyMap(), awaitItem())

      scheduler.enqueue(request)
      assertEquals(mapOf(WORK_ID to BackgroundWorkState.Running), awaitItem())

      worker.result.complete(true)
      assertEquals(mapOf(WORK_ID to BackgroundWorkState.Succeeded), awaitItem())
    }
  }

  @Test
  fun workStatesEmitsFailedWhenWorkerFails() = runTest(testDispatcher) {
    scheduler.workStates(WORKER_NAME).test {
      assertEquals(emptyMap(), awaitItem())

      scheduler.enqueue(request)
      assertEquals(mapOf(WORK_ID to BackgroundWorkState.Running), awaitItem())

      worker.result.complete(false)
      assertEquals(mapOf(WORK_ID to BackgroundWorkState.Failed), awaitItem())
    }
  }

  @Test
  fun workStatesOnlyContainsWorkOfWorker() = runTest(testDispatcher) {
    scheduler.workStates(WORKER_NAME).test {
      assertEquals(emptyMap(), awaitItem())

      scheduler.enqueue(
        request.copy(
          id = OTHER_WORK_ID,
          workerName = OTHER_WORKER_NAME,
        ),
      )
      expectNoEvents()
    }
  }

  @Test
  fun taskEndsWithWorkerResult() = runTest(testDispatcher) {
    scheduler.enqueue(request)

    worker.result.complete(true)

    assertEquals(
      listOf(true),
      taskProvider.tasks.map { task -> task.success },
    )
  }

  @Test
  fun workerProgressUpdatesTask() = runTest(testDispatcher) {
    scheduler.enqueue(request)

    worker.progress?.update(
      completed = 1,
      total = 2,
    )

    assertEquals(
      listOf(1L to 2L),
      taskProvider.tasks.single().progress,
    )
  }

  @Test
  fun enqueueWhileRunningDoesNotRunWorkerAgain() = runTest(testDispatcher) {
    scheduler.enqueue(request)

    scheduler.enqueue(request)

    assertEquals(
      listOf(INPUT),
      worker.inputs,
    )
  }

  @Test
  fun enqueueAfterFinishedRunsWorkerAgain() = runTest(testDispatcher) {
    scheduler.enqueue(request)
    worker.result.complete(true)

    scheduler.enqueue(request)

    assertEquals(
      listOf(
        INPUT,
        INPUT,
      ),
      worker.inputs,
    )
  }

  @Test
  fun expirationCancelsWork() = runTest(testDispatcher) {
    scheduler.workStates(WORKER_NAME).test {
      assertEquals(emptyMap(), awaitItem())

      scheduler.enqueue(request)
      assertEquals(mapOf(WORK_ID to BackgroundWorkState.Running), awaitItem())

      taskProvider.tasks.single().onExpiration()
      assertEquals(mapOf(WORK_ID to BackgroundWorkState.Failed), awaitItem())
      assertEquals(
        listOf(false),
        taskProvider.tasks.map { task -> task.success },
      )
    }
  }

  private class FakeBackgroundWorker : BackgroundWorker {

    val inputs = mutableListOf<String>()
    var result = CompletableDeferred<Boolean>()
    var progress: BackgroundWorkProgress? = null

    override suspend fun doWork(
      input: String,
      progress: BackgroundWorkProgress,
    ): Boolean {
      inputs += input
      this.progress = progress
      return result.await()
    }
  }

  private class FakeBackgroundWorkTaskProvider : BackgroundWorkTaskProvider {

    val tasks = mutableListOf<FakeBackgroundWorkTask>()

    override fun begin(
      workId: String,
      title: String,
      onExpiration: () -> Unit,
    ) = FakeBackgroundWorkTask(
      workId = workId,
      title = title,
      onExpiration = onExpiration,
    ).also { task -> tasks += task }
  }

  private class FakeBackgroundWorkTask(
    val workId: String,
    val title: String,
    val onExpiration: () -> Unit,
  ) : BackgroundWorkTask {

    val progress = mutableListOf<Pair<Long, Long>>()
    var success: Boolean? = null

    override fun updateProgress(
      completed: Long,
      total: Long,
    ) {
      progress += completed to total
    }

    override fun end(success: Boolean) {
      this.success = success
    }
  }
}

private const val WORK_ID = "work-id"
private const val OTHER_WORK_ID = "other-work-id"
private const val WORKER_NAME = "worker"
private const val OTHER_WORKER_NAME = "other-worker"
private const val TITLE = "title"
private const val INPUT = "input"

private val request = BackgroundWorkRequest(
  id = WORK_ID,
  workerName = WORKER_NAME,
  title = TITLE,
  input = INPUT,
)
