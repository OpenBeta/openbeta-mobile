package io.openbeta.util.common.log

import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult

class ImageRequestLogger(
  private val url: String,
) : ImageRequest.Listener {

  override fun onCancel(request: ImageRequest) = log.d { "Cancelled loading image $url" }

  override fun onError(
    request: ImageRequest,
    result: ErrorResult,
  ) = log.e(result.throwable) { "Error loading image $url" }

  override fun onStart(request: ImageRequest) = log.d { "Loading image $url" }

  override fun onSuccess(
    request: ImageRequest,
    result: SuccessResult,
  ) = log.d { "Done loading image $url" }
}
