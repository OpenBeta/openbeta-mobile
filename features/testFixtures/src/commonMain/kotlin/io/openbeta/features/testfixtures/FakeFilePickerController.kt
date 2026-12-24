package io.openbeta.features.testfixtures

import io.openbeta.file.FilePickerController
import kotlinx.io.RawSource

/**
 * [FilePickerController] that picks [image], or cancels while it is null.
 */
class FakeFilePickerController : FilePickerController {

  /**
   * Image the user picks.
   */
  var image: RawSource? = null

  override suspend fun pickImage(): RawSource? = image
}
