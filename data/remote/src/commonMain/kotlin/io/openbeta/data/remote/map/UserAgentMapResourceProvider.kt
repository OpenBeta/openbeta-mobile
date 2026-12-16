package io.openbeta.data.remote.map

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode.Companion.NoContent
import io.ktor.http.HttpStatusCode.Companion.NotFound
import io.ktor.http.HttpStatusCode.Companion.OK
import io.ktor.http.HttpStatusCode.Companion.TooManyRequests
import org.maplibre.compose.resource.MapResourceError
import org.maplibre.compose.resource.MapResourceLoad
import org.maplibre.compose.resource.MapResourceLoadRequest
import org.maplibre.compose.resource.MapResourceProvider
import org.maplibre.compose.resource.MapResourceRequest

private const val MAP_TILER_BASE_URL = "https://api.maptiler.com/"
private const val USER_AGENT = "io.openbeta"

internal class UserAgentMapResourceProvider(
  private val httpClient: HttpClient,
) : MapResourceProvider {

  override fun accepts(request: MapResourceRequest) = accepts(request.url)

  override suspend fun load(request: MapResourceLoadRequest) = load(request.url)

  fun accepts(url: String) = url.contains(MAP_TILER_BASE_URL)

  suspend fun load(url: String): MapResourceLoad {
    val response = httpClient.get(url) {
      header(
        key = HttpHeaders.UserAgent,
        value = USER_AGENT,
      )
    }

    return when (response.status) {
      NoContent -> MapResourceLoad.NoContent()
      OK -> MapResourceLoad.Bytes(response.body<ByteArray>())
      NotFound -> MapResourceLoad.Failed(
        reason = MapResourceError.NotFound,
        message = "Not Found",
      )
      TooManyRequests -> MapResourceLoad.Failed(
        reason = MapResourceError.RateLimit,
        message = "Too many requests",
      )
      else -> MapResourceLoad.Failed(
        reason = MapResourceError.Server,
        message = "HTTP ${response.status.value}",
      )
    }
  }
}
