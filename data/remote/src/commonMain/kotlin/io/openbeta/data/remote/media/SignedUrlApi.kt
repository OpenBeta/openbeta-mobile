package io.openbeta.data.remote.media

import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Query
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

internal interface SignedUrlApi {

  @GET("/api/user/get-signed-url")
  suspend fun getSignedUrl(
    @Query("filename") fileName: String,
  ): SignedUrlResponse
}

@Serializable
internal data class SignedUrlResponse(
  @SerialName("url") val url: String,
  @SerialName("fullFilename") val fullFileName: String,
)
