package io.openbeta.data.remote.media

import io.ktor.utils.io.ByteReadChannel
import io.openbeta.util.common.id.SafeRandomString
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.toApiError

internal class DefaultSignedUrlService(
  private val signedUrlApi: SignedUrlApi,
) : SignedUrlService {

  private val logger = log

  @Suppress("detekt:TooGenericExceptionCaught", "detekt:SuspendFunSwallowedCancellation")
  override suspend fun getSignedUrl() = try {
    val fileName = SafeRandomString.generate() + ".jpg"
    val response = signedUrlApi.getSignedUrl(fileName)
    Result.success(response)
  } catch (e: Exception) {
    val error = e.toApiError()
    logger.e(e) { "Error getting signed URL: $error" }

    Result.failure(error)
  }

  @Suppress("detekt:TooGenericExceptionCaught", "detekt:SuspendFunSwallowedCancellation")
  override suspend fun uploadFile(
    signedUrl: String,
    body: ByteReadChannel,
  ) = try {
    signedUrlApi.uploadFile(
      signedUrl = signedUrl,
      body = body,
    )
    Result.success(Unit)
  } catch (e: Exception) {
    val error = e.toApiError()
    logger.e(e) { "Error uploading file: $error" }

    Result.failure(error)
  }
}
