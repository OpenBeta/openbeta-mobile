package io.openbeta.data.media

import io.openbeta.data.remote.media.SignedUrlService
import io.openbeta.util.common.result.map
import kotlinx.coroutines.withContext
import kotlinx.io.RawSource
import kotlin.coroutines.CoroutineContext

internal class DefaultImageUploadService(
  private val signedUrlService: SignedUrlService,
  private val coroutineContext: CoroutineContext,
) : ImageUploadService {

  override suspend fun uploadImage(source: RawSource) = withContext(coroutineContext) {
    signedUrlService.getSignedUrl().map { }

  }
}
