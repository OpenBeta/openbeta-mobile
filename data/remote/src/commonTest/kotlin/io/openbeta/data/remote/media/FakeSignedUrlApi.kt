package io.openbeta.data.remote.media

import io.ktor.utils.io.ByteReadChannel

internal class FakeSignedUrlApi : SignedUrlApi {

  val requestedFileNames = mutableListOf<String>()
  val uploadedUrls = mutableListOf<String>()
  var error: Throwable? = null

  override suspend fun getSignedUrl(fileName: String): SignedUrlResponse {
    requestedFileNames += fileName
    error?.let { throw it }
    return SignedUrlResponse(
      url = "https://storage.example.com/$fileName",
      fullFileName = "u/$fileName",
    )
  }

  override suspend fun uploadFile(
    signedUrl: String,
    contentType: String,
    contentLength: Long?,
    body: ByteReadChannel,
  ) {
    error?.let { throw it }
    uploadedUrls += signedUrl
  }
}
