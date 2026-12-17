package io.openbeta.work

/**
 * Task that keeps the app running while background work runs.
 */
interface BackgroundWorkTask {

  /**
   * Updates the progress shown to the user to [completed] out of [total] units of work.
   */
  fun updateProgress(
    completed: Long,
    total: Long,
  )

  /**
   * Ends the task.
   *
   * @param success True if the work succeeded.
   */
  fun end(success: Boolean)
}
