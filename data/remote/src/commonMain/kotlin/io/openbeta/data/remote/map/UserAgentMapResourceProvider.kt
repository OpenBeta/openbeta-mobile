package io.openbeta.data.remote.map

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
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

  override fun accepts(request: MapResourceRequest) = request.url.contains(MAP_TILER_BASE_URL)

  override suspend fun load(request: MapResourceLoadRequest): MapResourceLoad {
    val response = httpClient.get(request.url) {
      header(
        key = HttpHeaders.UserAgent,
        value = USER_AGENT,
      )
    }

    return when (response.status.value) {
      204 -> MapResourceLoad.NoContent()
      200 -> MapResourceLoad.Bytes(response.body<ByteArray>())
      404 -> MapResourceLoad.Failed(
        reason = MapResourceError.NotFound,
        message = "HTTP 404",
      )
      429 -> MapResourceLoad.Failed(
        reason = MapResourceError.RateLimit,
        message = "HTTP 429",
      )
      else -> MapResourceLoad.Failed(
        reason = MapResourceError.Server,
        message = "HTTP ${response.status.value}",
      )
    }
  }
}
