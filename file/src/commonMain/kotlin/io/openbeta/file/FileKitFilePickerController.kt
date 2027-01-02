package io.openbeta.file

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.source
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class FileKitFilePickerController(
  private val coroutineContext: CoroutineContext,
) : FilePickerController {

  @Suppress("detekt:MissingUseCall") // The caller closes the image
  override suspend fun pickImage() = FileKit.openFilePicker(
    type = FileKitType.Image,
  )?.let { file ->
    withContext(coroutineContext) { file.source() }
  }
}
