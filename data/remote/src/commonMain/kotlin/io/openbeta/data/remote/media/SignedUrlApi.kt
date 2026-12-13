package io.openbeta.data.remote.media

import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Header
import de.jensklingenberg.ktorfit.http.PUT
import de.jensklingenberg.ktorfit.http.Query
import de.jensklingenberg.ktorfit.http.Url
import io.ktor.http.ContentType
import io.ktor.utils.io.ByteReadChannel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

internal interface SignedUrlApi {

  @GET("/api/user/get-signed-url")
  suspend fun getSignedUrl(
    @Query("filename") fileName: String,
  ): SignedUrlResponse

  @PUT
  suspend fun uploadFile(
    @Url signedUrl: String,
    @Header("Content-Type")
    contentType: String = ContentType.Image.JPEG.toString(),
    @Header("Content-Length")
    contentLength: Long? = null,
    @Body body: ByteReadChannel,
  )
}

/**
 * Response containing a signed url that an image can be uploaded to.
 *
 * @property url Signed url to upload the image to.
 * @property fullFileName Path the image will be stored at once uploaded.
 */
@Serializable
data class SignedUrlResponse(
  @SerialName("url") val url: String,
  @SerialName("fullFilename") val fullFileName: String,
)
