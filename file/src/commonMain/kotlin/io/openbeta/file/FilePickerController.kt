package io.openbeta.file

import kotlinx.io.RawSource

interface FilePickerController {

  /**
   * Opens the file picker dialog for images.
   * @returns the [RawSource] when an image is selected or null if the user cancels.
   */
  suspend fun pickImage(): RawSource?
}
