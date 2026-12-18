package io.openbeta.features.map

import co.touchlab.kermit.Logger
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.location.Location
import io.openbeta.data.map.MapDownloader
import io.openbeta.featureflags.FeatureFlag
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.transformWhile
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import org.maplibre.compose.map.DefaultMapRuntime
import org.maplibre.compose.offline.DownloadProgress
import org.maplibre.compose.offline.DownloadStatus
import org.maplibre.compose.offline.OfflinePack
import org.maplibre.compose.offline.OfflinePackDefinition
import org.maplibre.compose.offline.OfflineStorageState
import org.maplibre.compose.offline.offlineStorage
import org.maplibre.spatialk.geojson.BoundingBox
import org.maplibre.spatialk.geojson.MultiPolygon
import org.maplibre.spatialk.geojson.Position
import kotlin.coroutines.CoroutineContext
import kotlin.math.PI
import kotlin.math.cos

/*
 * Half the width of the square downloaded around each leaf area at the highest zooms, enough to
 * cover the approach and parking for most crags.
 */
private const val LEAF_BUFFER_METERS = 1_000.0

/*
 * One degree of latitude is about the same distance everywhere. A degree of longitude shrinks
 * towards the poles, so the longitude span is scaled by the cosine of the latitude.
 */
private const val METERS_PER_DEGREE_LATITUDE = 111_320.0

/*
 * The screen density that the pack is downloaded for. MapLibre uses it to pick the 1x or 2x
 * variant of tiles whose URLs contain {ratio}, which only raster tiles such as satellite imagery
 * use. Our vector tiles look the same at any density, and packs always include both 1x and 2x
 * icon sprites, so this only matters once raster styles are downloaded. 2 matches most phones.
 */
private const val PIXEL_RATIO = 2f

/*
 * Zoom 12 shows roads and terrain around the whole area. From zoom 13 the tile count grows
 * quickly, so those zooms are only downloaded around leaf areas. MapTiler's vector tiles stop
 * at zoom 14 and MapLibre scales them up past it.
 */
private const val OVERVIEW_MAX_ZOOM = 12.0
private const val DETAIL_MIN_ZOOM = 13.0
private const val DETAIL_MAX_ZOOM = 14.0

/*
 * Matches the maxzoom of crag-tileset.json; MapLibre scales the zoom 11 crag tiles up past it.
 */
private const val CRAG_MAX_ZOOM = 11.0

private const val BYTES_PER_KILOBYTE = 1_024
private val API_KEY_REGEX = Regex("key=[^&\\s]*")

internal class MapLibreMapDownloader(
  private val featureFlagRepository: FeatureFlagRepository,
  coroutineContext: CoroutineContext,
) : MapDownloader {

  private val coroutineScope = CoroutineScope(SupervisorJob() + coroutineContext)
  private val offlineStorage
    get() = DefaultMapRuntime.instance.offlineStorage

  override suspend fun downloadArea(
    areaId: String,
    leafLocations: List<Location>,
  ) {
    if (!featureFlagRepository.isFlagEnabled(FeatureFlag.OfflineMaps) || leafLocations.isEmpty()) return

    /*
     * A MapLibre offline pack is a style URL plus a region and zoom range. MapLibre reads the
     * style only to find its tile sources, then downloads those sources' tiles for the region,
     * along with the style's sprites and glyphs. Everything is stored by URL, so any map that
     * later requests the same URLs is served from the offline database.
     *
     * The base map packs use the same MapTiler style that CragMap renders. The area's bounds are
     * downloaded at low zooms for context, and only small squares around each leaf area at the
     * highest zooms, where most tiles are. Vector tiles stop at z14 and are overzoomed past it.
     *
     * The crag tiles are not part of the MapTiler style; CragLayer adds them at runtime. A pack
     * needs a style to know what to download, so crag-offline-style.json is a style with no
     * layers whose only source has the same tile URLs as crag-tileset.json. It is never
     * rendered; it only makes CragLayer's tile requests hit the offline database.
     */
    val bounds = leafLocations.toBufferedBoundingBox()
    val definitions = listOf(
      OfflinePackDefinition.TilePyramid(
        styleUrl = STYLE_URL_LIGHT,
        bounds = bounds,
        pixelRatio = PIXEL_RATIO,
        maxZoom = OVERVIEW_MAX_ZOOM,
      ),
      OfflinePackDefinition.Shape(
        styleUrl = STYLE_URL_LIGHT,
        shape = leafLocations.toBufferedMultiPolygon(),
        pixelRatio = PIXEL_RATIO,
        minZoom = DETAIL_MIN_ZOOM,
        maxZoom = DETAIL_MAX_ZOOM,
      ),
      OfflinePackDefinition.TilePyramid(
        styleUrl = Res.getUri("files/crag-offline-style.json"),
        bounds = bounds,
        pixelRatio = PIXEL_RATIO,
        maxZoom = CRAG_MAX_ZOOM,
      ),
    )

    /*
     * The area id is stored as the pack's metadata so that removeArea can find the packs of an
     * area. Packs that overlap share tiles in the database, so nested downloads are not stored
     * twice, and deleting a pack keeps the tiles that another pack still needs.
     */
    definitions.forEach { definition ->
      val pack = offlineStorage.create(
        definition = definition,
        metadata = areaId.encodeToByteArray(),
      )
      offlineStorage.resume(pack)
      logProgress(
        areaId = areaId,
        pack = pack,
      )
    }
  }

  override suspend fun removeArea(areaId: String) {
    val metadata = areaId.encodeToByteArray()
    /*
     * The storage lists its packs after it opens its database, so wait until it has loaded.
     */
    val state = offlineStorage.state.first { it !is OfflineStorageState.Loading }

    (state as? OfflineStorageState.Ready)?.packs.orEmpty()
      .filter { pack -> pack.metadata.value?.contentEquals(metadata) == true }
      .forEach { pack -> offlineStorage.delete(pack) }
  }

  private fun logProgress(
    areaId: String,
    pack: OfflinePack,
  ) = coroutineScope.launch {
    val description = pack.definition.describe()
    Logger.i { "Started downloading map tiles for $areaId: $description" }

    pack.downloadProgress
      .transformWhile { progress ->
        emit(progress)
        !progress.isFinished
      }
      .filter { progress -> progress is DownloadProgress.Error || progress.isFinished }
      .distinctUntilChanged()
      .collect { progress ->
        progress.log(
          areaId = areaId,
          description = description,
        )
      }
  }
}

/*
 * A pack stops downloading once it is complete, hits the tile limit or is deleted. An Error is
 * not final: MapLibre keeps retrying the failed resource, for example until the network is back.
 */
private val DownloadProgress.isFinished
  get() = (this as? DownloadProgress.Healthy)?.status == DownloadStatus.Complete ||
    this is DownloadProgress.TileLimitExceeded ||
    this == DownloadProgress.Deleted

private fun DownloadProgress.log(
  areaId: String,
  description: String,
) {
  if (this is DownloadProgress.Healthy) {
    Logger.i {
      "Finished downloading map tiles for $areaId: $description, " +
        "$completedTileCount tiles, ${completedTileBytes / BYTES_PER_KILOBYTE} KB"
    }
  } else if (this is DownloadProgress.Error) {
    Logger.w { "Failed to download map tiles for $areaId, retrying: $description, ${message.withoutApiKey()}" }
  } else if (this is DownloadProgress.TileLimitExceeded) {
    Logger.w { "Stopped downloading map tiles for $areaId: $description exceeded the tile limit of $limit" }
  }
}

/*
 * MapLibre's error messages contain the failed URL, which includes the MapTiler key.
 */
private fun String.withoutApiKey() = replace(
  regex = API_KEY_REGEX,
  replacement = "key=<redacted>",
)

private fun OfflinePackDefinition.describe(): String {
  val style = if (styleUrl == STYLE_URL_LIGHT) "base map" else "crags"
  val region = if (this is OfflinePackDefinition.Shape) "leaf buffers" else "bounds"
  return "$style $region z$minZoom-${maxZoom ?: "max"}"
}

private fun List<Location>.toBufferedBoundingBox(): BoundingBox {
  val boxes = map { it.toBufferedBoundingBox() }
  return BoundingBox(
    west = boxes.minOf { it.southwest.longitude },
    south = boxes.minOf { it.southwest.latitude },
    east = boxes.maxOf { it.northeast.longitude },
    north = boxes.maxOf { it.northeast.latitude },
  )
}

/*
 * One square per leaf area. GeoJSON polygons are closed rings, so each ends at its first corner.
 */
private fun List<Location>.toBufferedMultiPolygon() = MultiPolygon(
  coordinates = map { location ->
    val (southwest, northeast) = location.toBufferedBoundingBox()
    listOf(
      listOf(
        southwest,
        Position(
          longitude = southwest.longitude,
          latitude = northeast.latitude,
        ),
        northeast,
        Position(
          longitude = northeast.longitude,
          latitude = southwest.latitude,
        ),
        southwest,
      ),
    )
  },
)

private fun Location.toBufferedBoundingBox(): BoundingBox {
  val latitudeDelta = LEAF_BUFFER_METERS / METERS_PER_DEGREE_LATITUDE
  val longitudeDelta = latitudeDelta / cos(latitude * PI / 180)
  return BoundingBox(
    west = longitude - longitudeDelta,
    south = latitude - latitudeDelta,
    east = longitude + longitudeDelta,
    north = latitude + latitudeDelta,
  )
}
