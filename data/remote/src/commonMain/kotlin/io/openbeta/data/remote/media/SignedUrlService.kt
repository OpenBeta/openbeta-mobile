package io.openbeta.data.remote.media

import io.ktor.utils.io.ByteReadChannel
import io.openbeta.util.common.result.ErrorOr

/**
 * Service for uploading images using signed urls.
 */
interface SignedUrlService {

  /**
   * Gets a signed url that a new image can be uploaded to.
   *
   * @return an [ErrorOr] with the signed url.
   */
  suspend fun getSignedUrl(): ErrorOr<SignedUrlResponse>

  /**
   * Uploads [body] to [signedUrl].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun uploadFile(
    signedUrl: String,
    body: ByteReadChannel,
  ): ErrorOr<Unit>
}
