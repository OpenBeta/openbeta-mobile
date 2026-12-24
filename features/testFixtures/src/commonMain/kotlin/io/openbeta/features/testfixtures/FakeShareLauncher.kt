package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr

/**
 * [ShareLauncher] that records shared content.
 */
class FakeShareLauncher : ShareLauncher {

  /**
   * Content that was shared, oldest first.
   */
  val sharedContent = mutableListOf<String>()

  /**
   * Error returned instead of sharing while set.
   */
  var error: Error? = null

  override fun launchShareMenu(content: String): ErrorOr<Unit> {
    error?.let { return Err(it) }
    sharedContent += content
    return Ok(Unit)
  }
}
