package io.openbeta.data.remote.media

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.ktor.utils.io.ByteReadChannel
import io.openbeta.util.common.id.SafeRandomString
import io.openbeta.util.common.log.log
import io.openbeta.util.network.toApiError

internal class DefaultSignedUrlService(
  private val signedUrlApi: SignedUrlApi,
) : SignedUrlService {

  private val logger = log

  @Suppress("detekt:TooGenericExceptionCaught", "detekt:SuspendFunSwallowedCancellation")
  override suspend fun getSignedUrl() = try {
    val fileName = SafeRandomString.generate() + ".jpg"
    val response = signedUrlApi.getSignedUrl(fileName)
    Ok(response)
  } catch (e: Exception) {
    val error = e.toApiError()
    logger.e(e) { "Error getting signed URL: $error" }

    Err(error)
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
    Ok(Unit)
  } catch (e: Exception) {
    val error = e.toApiError()
    logger.e(e) { "Error uploading file: $error" }

    Err(error)
  }
}
