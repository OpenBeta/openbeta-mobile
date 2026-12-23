package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr

/**
 * [WebLauncher] that records the urls it opens.
 */
class FakeWebLauncher : WebLauncher {

  /**
   * Urls that were opened, oldest first.
   */
  val openedUrls = mutableListOf<String>()

  /**
   * Error returned instead of opening a url while set.
   */
  var error: Error? = null

  override fun openUrl(url: String): ErrorOr<Unit> {
    error?.let { return Err(it) }
    openedUrls += url
    return Ok(Unit)
  }
}
