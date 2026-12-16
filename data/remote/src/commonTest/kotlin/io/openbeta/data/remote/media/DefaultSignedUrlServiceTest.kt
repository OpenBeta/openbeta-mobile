package io.openbeta.data.remote.media

import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.ktor.utils.io.ByteReadChannel
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefaultSignedUrlServiceTest {

  private val signedUrlApi = FakeSignedUrlApi()
  private val service = DefaultSignedUrlService(signedUrlApi)

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun getSignedUrlRequestsRandomJpgFileName() = runTest {
    val result = service.getSignedUrl()

    val fileName = signedUrlApi.requestedFileNames.single()
    assertTrue(fileName.matches(Regex("[A-Za-z0-9]{10}\\.jpg")), fileName)
    assertEquals(
      Ok(
        SignedUrlResponse(
          url = "https://storage.example.com/$fileName",
          fullFileName = "u/$fileName",
        ),
      ),
      result,
    )
  }

  @Test
  fun uploadFileUploadsToSignedUrl() = runTest {
    assertEquals(
      Ok(Unit),
      service.uploadFile(
        signedUrl = "https://signed",
        body = ByteReadChannel("image"),
      ),
    )
    assertEquals(listOf("https://signed"), signedUrlApi.uploadedUrls)
  }

  @Test
  fun failuresReturnApiError() = runTest {
    signedUrlApi.error = IOException("offline")

    assertEquals(Err(Error.Network), service.getSignedUrl())
    assertEquals(
      Err(Error.Network),
      service.uploadFile(
        signedUrl = "https://signed",
        body = ByteReadChannel(""),
      ),
    )
  }
}
