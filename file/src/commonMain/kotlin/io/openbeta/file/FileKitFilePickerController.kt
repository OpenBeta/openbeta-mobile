package io.openbeta.file

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.source

internal class FileKitFilePickerController : FilePickerController {

  override suspend fun pickImage() = FileKit.openFilePicker(
    type = FileKitType.Image,
  )?.source()
}
