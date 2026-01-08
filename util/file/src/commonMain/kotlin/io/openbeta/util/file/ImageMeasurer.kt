package io.openbeta.util.file

import io.openbeta.util.common.result.Result
import kotlinx.io.RawSource

/**
 * Represents the dimensions of an image.
 *
 * @param width width of the image in pixels.
 * @param height height of the image in pixels.
 */
data class ImageSize(
  val width: Int,
  val height: Int,
)

/**
 * Measures image dimensions from disk without loading the image into memory.
 */
interface ImageMeasurer {

  /**
   * @param source The raw image data source to read from.
   * @return A [Result] containing the [ImageSize]..
   */
  fun readImageSize(source: RawSource): Result<ImageSize>
}
