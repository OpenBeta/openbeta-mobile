package io.openbeta.features.addimage

import io.openbeta.file.FilePickerController
import kotlinx.io.RawSource

/**
 * Picks an image and holds it until the add image screen takes it. [AddImageNavKey] can't contain the image because nav
 * keys are serialized.
 */
internal class AddImagePicker(
  private val filePickerController: FilePickerController,
) {

  private var pickedImage: RawSource? = null

  /**
   * Opens the image picker.
   * @return whether an image was picked.
   */
  @Suppress("detekt:MissingUseCall")
  suspend fun pickImage(): Boolean {
    // The caller of takePickedImage closes the image.
    pickedImage = filePickerController.pickImage()
    return pickedImage != null
  }

  /**
   * Returns the picked image and stops holding it, or returns null if there is none.
   */
  fun takePickedImage(): RawSource? = pickedImage.also { pickedImage = null }
}
