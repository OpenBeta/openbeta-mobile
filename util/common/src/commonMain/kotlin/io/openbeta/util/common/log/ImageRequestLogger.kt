package io.openbeta.util.common.log

import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult

/**
 * [ImageRequest.Listener] that logs the progress of loading the image at [url].
 */
class ImageRequestLogger(
  private val url: String,
) : ImageRequest.Listener {

  override fun onCancel(request: ImageRequest): Unit = log.d { "Cancelled loading image $url" }

  override fun onError(
    request: ImageRequest,
    result: ErrorResult,
  ): Unit = log.e(result.throwable) { "Error loading image $url" }

  override fun onStart(request: ImageRequest): Unit = log.d { "Loading image $url" }

  override fun onSuccess(
    request: ImageRequest,
    result: SuccessResult,
  ): Unit = log.d { "Done loading image $url" }
}
