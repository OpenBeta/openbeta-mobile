package io.openbeta.work

/**
 * Receives the progress of a [BackgroundWorker].
 */
fun interface BackgroundWorkProgress {

  /**
   * Updates the progress to [completed] out of [total] units of work.
   */
  fun update(
    completed: Long,
    total: Long,
  )
}
