package io.openbeta.data.media

import io.ktor.utils.io.ByteReadChannel
import io.openbeta.data.remote.media.SignedUrlService
import io.openbeta.util.common.result.flatMap
import kotlinx.coroutines.withContext
import kotlinx.io.RawSource
import kotlinx.io.buffered
import kotlin.coroutines.CoroutineContext

internal class DefaultImageUploadService(
  private val signedUrlService: SignedUrlService,
  private val coroutineContext: CoroutineContext,
) : ImageUploadService {

  override suspend fun uploadImage(source: RawSource) = withContext(coroutineContext) {
    signedUrlService.getSignedUrl()
      .flatMap { signedUrl ->
        uploadFile(
          signedUrl = signedUrl,
          source = source,
        )
      }
  }

  private suspend fun uploadFile(
    signedUrl: String,
    source: RawSource,
  ) = source.buffered().use { bufferedSource ->
    val channel = ByteReadChannel(bufferedSource)

    signedUrlService.uploadFile(
      signedUrl = signedUrl,
      body = channel,
    )
  }
}
