package io.openbeta.data.remote.media

import io.ktor.utils.io.ByteReadChannel
import io.openbeta.util.common.result.Result

interface SignedUrlService {

  suspend fun getSignedUrl(): Result<SignedUrlResponse>

  suspend fun uploadFile(
    signedUrl: String,
    body: ByteReadChannel,
  ): Result<Unit>
}
