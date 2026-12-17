package io.openbeta.work

/**
 * Request to run a [BackgroundWorker].
 *
 * @property id Id of the work. Only one work with the same id runs at a time.
 * @property workerName Name of the [BackgroundWorker] that does the work, registered in Koin as its qualifier.
 * @property title Title describing the work to the user.
 * @property input Input passed to [BackgroundWorker.doWork].
 */
data class BackgroundWorkRequest(
  val id: String,
  val workerName: String,
  val title: String,
  val input: String,
)
