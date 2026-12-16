package io.openbeta.data.remote.map

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.HttpStatusCode.Companion.InternalServerError
import io.ktor.http.HttpStatusCode.Companion.NoContent
import io.ktor.http.HttpStatusCode.Companion.NotFound
import io.ktor.http.HttpStatusCode.Companion.OK
import io.ktor.http.HttpStatusCode.Companion.TooManyRequests
import kotlinx.coroutines.test.runTest
import org.maplibre.compose.resource.MapResourceError
import org.maplibre.compose.resource.MapResourceLoad
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

private const val TILE_URL = "https://api.maptiler.com/tiles/v3/0/0/0.pbf"

private val tileBytes = byteArrayOf(
  1,
  2,
  3,
)

class UserAgentMapResourceProviderTest {

  private var responseStatus: HttpStatusCode = OK
  private val userAgents = mutableListOf<String?>()
  private val provider = UserAgentMapResourceProvider(
    HttpClient(
      MockEngine { request ->
        userAgents += request.headers[HttpHeaders.UserAgent]
        respond(
          content = tileBytes,
          status = responseStatus,
        )
      },
    ),
  )

  @Test
  fun onlyMapTilerUrlsAreAccepted() {
    assertTrue(provider.accepts(TILE_URL))
    assertFalse(provider.accepts("https://tiles.openbeta.io/0/0/0.pbf"))
  }

  @Test
  fun requestsIdentifyTheApp() = runTest {
    provider.load(TILE_URL)

    assertEquals(listOf<String?>("io.openbeta"), userAgents)
  }

  @Test
  fun okReturnsTheTile() = runTest {
    val load = assertIs<MapResourceLoad.Bytes>(provider.load(TILE_URL))

    assertContentEquals(tileBytes, load.bytes)
  }

  @Test
  fun noContentReturnsNoContent() = runTest {
    responseStatus = NoContent

    assertIs<MapResourceLoad.NoContent>(provider.load(TILE_URL))
  }

  @Test
  fun notFoundFailsAsNotFound() = runTest {
    responseStatus = NotFound

    assertEquals(MapResourceError.NotFound, failure().reason)
  }

  @Test
  fun tooManyRequestsFailsAsRateLimit() = runTest {
    responseStatus = TooManyRequests

    assertEquals(MapResourceError.RateLimit, failure().reason)
  }

  @Test
  fun otherStatusesFailAsServerError() = runTest {
    responseStatus = InternalServerError

    val failure = failure()
    assertEquals(MapResourceError.Server, failure.reason)
    assertEquals("HTTP 500", failure.message)
  }

  private suspend fun failure() = assertIs<MapResourceLoad.Failed>(provider.load(TILE_URL))
}
