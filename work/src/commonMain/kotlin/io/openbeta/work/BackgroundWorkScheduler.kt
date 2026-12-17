package io.openbeta.work

import kotlinx.coroutines.flow.Flow

/**
 * Schedules work that keeps running while the app is in the background.
 */
interface BackgroundWorkScheduler {

  /**
   * Runs [request] unless work with the same id is already pending or running.
   */
  fun enqueue(request: BackgroundWorkRequest)

  /**
   * @return Flow of the states of the work done by the [BackgroundWorker] named [workerName], by work id.
   */
  fun workStates(workerName: String): Flow<Map<String, BackgroundWorkState>>
}
