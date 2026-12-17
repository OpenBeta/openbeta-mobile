package io.openbeta.work

/**
 * Asks the system to keep the app running while background work runs.
 */
interface BackgroundWorkTaskProvider {

  /**
   * Begins a task that keeps the app running while the work with the given [workId] runs.
   *
   * @param title Title describing the work to the user.
   * @param onExpiration Called when the system stops keeping the app running before the task ended.
   * @return the task to update and end while the work runs.
   */
  fun begin(
    workId: String,
    title: String,
    onExpiration: () -> Unit,
  ): BackgroundWorkTask
}
