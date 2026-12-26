package io.openbeta.features.map

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.settings.Theme.Dark
import io.openbeta.data.settings.Theme.Light
import io.openbeta.data.settings.Theme.System
import io.openbeta.featureflags.FeatureFlag
import io.openbeta.features.BuildKonfig
import io.openbeta.ui.common.theme.LocalTheme
import org.koin.compose.koinInject
import org.maplibre.compose.source.RasterDemTileSource
import org.maplibre.compose.style.StyleOptions
import org.maplibre.compose.style.Terrain

private val STYLE_URL_LIGHT =
  "https://api.maptiler.com/maps/3997c0df-f765-45fa-ae47-f3988aca8cd0/style.json?key=${BuildKonfig.MAP_TILER_KEY}"
private val STYLE_URL_DARK =
  "https://api.maptiler.com/maps/c3a43774-ad98-490c-9668-2f93edc39a53/style.json?key=${BuildKonfig.MAP_TILER_KEY}"
private val STYLE_URL_SATELLITE =
  "https://api.maptiler.com/maps/38310582-6b9c-499e-950d-87ec78e4d7b6/style.json?key=${BuildKonfig.MAP_TILER_KEY}"
private val TERRAIN_TILES_URL =
  "https://api.maptiler.com/tiles/terrain-rgb-v2/tiles.json?key=${BuildKonfig.MAP_TILER_KEY}"

private val terrainStyleOptions = StyleOptions {
  terrain = Terrain(
    RasterDemTileSource(
      id = "terrain-dem",
      uri = TERRAIN_TILES_URL,
    ),
  )
}

@Composable
internal fun isTerrainEnabled(satelliteEnabled: Boolean): Boolean {
  val featureFlagRepository = koinInject<FeatureFlagRepository>()
  val featureFlags by featureFlagRepository.featureFlags.collectAsStateWithLifecycle()

  return satelliteEnabled && featureFlags.getValue(FeatureFlag.Terrain)
}

internal fun getMapStyleOptions(terrainEnabled: Boolean) = if (terrainEnabled) {
  terrainStyleOptions
} else {
  StyleOptions()
}

@Composable
@ReadOnlyComposable
internal fun getMapStyleUrl(satelliteEnabled: Boolean): String {
  val theme = LocalTheme.current
  return when {
    satelliteEnabled -> STYLE_URL_SATELLITE
    theme == Light -> STYLE_URL_LIGHT
    theme == Dark -> STYLE_URL_DARK
    theme == System -> if (isSystemInDarkTheme()) STYLE_URL_DARK else STYLE_URL_LIGHT
    else -> STYLE_URL_LIGHT
  }
}
