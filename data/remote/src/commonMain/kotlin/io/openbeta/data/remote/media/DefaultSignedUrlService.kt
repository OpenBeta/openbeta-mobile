package io.openbeta.data.remote.media

import io.ktor.utils.io.ByteReadChannel
import io.openbeta.util.common.id.SafeRandomString
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.map
import io.openbeta.util.network.safeApiCall

internal class DefaultSignedUrlService(
  private val signedUrlApi: SignedUrlApi,
) : SignedUrlService {

  private val logger = log

  override suspend fun getSignedUrl() = safeApiCall(
    logger = logger,
    name = "Get Signed URL",
  ) {
    val fileName = SafeRandomString.generate() + ".jpg"
    signedUrlApi.getSignedUrl(fileName)
  }.map { it.url }

  override suspend fun uploadFile(
    signedUrl: String,
    body: ByteReadChannel,
  ) = safeApiCall(
    logger = log,
    name = "Upload File",
  ) {
    signedUrlApi.uploadFile(
      signedUrl = signedUrl,
      body = body,
    )
  }
}
