package io.openbeta.work

import platform.Foundation.NSLock
import platform.UIKit.UIApplication
import platform.UIKit.UIBackgroundTaskIdentifier
import platform.UIKit.UIBackgroundTaskInvalid

/**
 * [BackgroundWorkTaskProvider] that asks [UIApplication] for a short time to finish work in the background.
 */
class UIApplicationBackgroundWorkTaskProvider : BackgroundWorkTaskProvider {

  override fun begin(
    workId: String,
    title: String,
    onExpiration: () -> Unit,
  ): BackgroundWorkTask {
    val task = UIApplicationBackgroundWorkTask()
    task.begin(
      workId = workId,
      onExpiration = onExpiration,
    )
    return task
  }
}

private class UIApplicationBackgroundWorkTask : BackgroundWorkTask {

  private val application = UIApplication.sharedApplication
  private val lock = NSLock()
  private var identifier: UIBackgroundTaskIdentifier = UIBackgroundTaskInvalid
  private var ended = false

  fun begin(
    workId: String,
    onExpiration: () -> Unit,
  ) {
    val identifier = application.beginBackgroundTaskWithName(
      taskName = workId,
      expirationHandler = {
        onExpiration()
        end(success = false)
      },
    )
    val alreadyEnded = withLock {
      this.identifier = identifier
      ended
    }
    if (alreadyEnded) {
      application.endBackgroundTask(identifier)
    }
  }

  override fun updateProgress(
    completed: Long,
    total: Long,
  ) = Unit

  override fun end(success: Boolean) {
    val identifier = withLock {
      val identifier = if (ended) UIBackgroundTaskInvalid else identifier
      ended = true
      identifier
    }
    if (identifier != UIBackgroundTaskInvalid) {
      application.endBackgroundTask(identifier)
    }
  }

  private fun <T> withLock(action: () -> T): T {
    lock.lock()
    try {
      return action()
    } finally {
      lock.unlock()
    }
  }
}
