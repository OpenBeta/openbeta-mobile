package io.openbeta.util.file

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.io.RawSource

internal class IosImageMeasurer : ImageMeasurer {

  @OptIn(ExperimentalForeignApi::class)
  override fun readImageSize(source: RawSource) = TODO("unimplemented")
}
