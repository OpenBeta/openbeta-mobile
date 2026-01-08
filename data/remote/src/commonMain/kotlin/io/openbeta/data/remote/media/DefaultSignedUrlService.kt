package io.openbeta.data.remote.media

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
}
