package io.openbeta.data.remote.media

import io.ktor.utils.io.ByteReadChannel
import io.openbeta.util.common.result.ErrorOr

interface SignedUrlService {

  suspend fun getSignedUrl(): ErrorOr<SignedUrlResponse>

  suspend fun uploadFile(
    signedUrl: String,
    body: ByteReadChannel,
  ): ErrorOr<Unit>
}
