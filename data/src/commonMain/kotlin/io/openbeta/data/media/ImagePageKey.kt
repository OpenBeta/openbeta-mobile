package io.openbeta.data.media

/**
 * Key for loading a page of images.
 *
 * @property after Cursor of the last image of the previous page, or null to load from the first image.
 * @property imageCount Minimum number of images to load, so that a refresh loads all images that were already loaded.
 */
data class ImagePageKey(
  val after: String? = null,
  val imageCount: Int = 0,
)
