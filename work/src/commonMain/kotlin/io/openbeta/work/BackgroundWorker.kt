package io.openbeta.work

/**
 * Work that keeps running while the app is in the background.
 */
fun interface BackgroundWorker {

  /**
   * Does the work described by [input].
   *
   * @param progress Receives the progress of the work.
   * @return true if the work succeeded.
   */
  suspend fun doWork(
    input: String,
    progress: BackgroundWorkProgress,
  ): Boolean
}
