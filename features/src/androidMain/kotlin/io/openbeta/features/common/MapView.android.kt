package io.openbeta.features.common

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import io.openbeta.features.util.awaitMap
import io.openbeta.features.util.rememberMapViewWithLifecycle
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory.textColor
import org.maplibre.android.style.layers.PropertyFactory.textField
import org.maplibre.android.style.layers.PropertyFactory.textHaloBlur
import org.maplibre.android.style.layers.PropertyFactory.textHaloColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloWidth
import org.maplibre.android.style.layers.PropertyFactory.textSize
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.TileSet
import org.maplibre.android.style.sources.VectorSource
import kotlin.coroutines.resume

@SuppressLint("MissingPermission")
@Composable
internal actual fun MapView(
  modifier: Modifier,
  mapStyle: MapStyle,
) {
  val coroutineScope = rememberCoroutineScope()
  val mapView = rememberMapViewWithLifecycle()

  var isMapViewInitialized by remember(mapStyle) { mutableStateOf(false) }

  AndroidView(
    modifier = modifier,
    factory = { mapView },
    update = {
      coroutineScope.launch {
        val map = it.awaitMap()
        if (!isMapViewInitialized) {
          map.initialize(
            mapStyle = mapStyle,
          )
          isMapViewInitialized = true
        }
      }
    },
  )
}

@SuppressLint("MissingPermission")
private suspend fun MapLibreMap.initialize(mapStyle: MapStyle) = suspendCancellableCoroutine { continuation ->
  val cragTileSet = VectorSource(
    id = CRAGS_SOURCE_ID,
    tileSet = TileSet(TILESET_SPEC, CRAG_TILESET_URL),
  )
  val symbolLayerProperties = arrayOf(
    textField(Expression.get("name")),
    textSize(mapStyle.textSize),
    textColor(mapStyle.textColor),
    textHaloColor(mapStyle.textHaloColor),
    textHaloWidth(mapStyle.textHaloWidth),
    textHaloBlur(mapStyle.textHaloBlur),
  )

  @Suppress("detekt:SpreadOperator")
  val cragSymbolLayer = SymbolLayer(CRAG_LAYER_ID, CRAGS_SOURCE_ID)
    .withSourceLayer(CRAG_LAYER_ID)
    .withProperties(*symbolLayerProperties)

  setMinZoomPreference(mapStyle.minZoom)

  uiSettings.apply {
    isCompassEnabled = false
    setLogoMargins(
      uiSettings.logoMarginLeft + mapStyle.attributionPaddingStart,
      0,
      0,
      uiSettings.logoMarginBottom + mapStyle.attributionPaddingBottom,
    )
    setAttributionMargins(
      uiSettings.attributionMarginLeft + mapStyle.attributionPaddingStart,
      0,
      0,
      uiSettings.attributionMarginBottom + mapStyle.attributionPaddingBottom,
    )
  }
  setStyle(STYLE_URL) { style ->
    style.addSource(cragTileSet)
    style.addLayer(cragSymbolLayer)

    continuation.resume(Unit)
  }
}
