package io.openbeta.features.common

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import io.openbeta.features.util.addOnFeatureClickListener
import io.openbeta.features.util.awaitMap
import io.openbeta.features.util.centerCameraOnLatLng
import io.openbeta.features.util.rememberMapViewWithLifecycle
import io.openbeta.features.util.toLatLng
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.LocationComponentOptions
import org.maplibre.android.location.engine.LocationEngineRequest
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.iconAnchor
import org.maplibre.android.style.layers.PropertyFactory.iconColor
import org.maplibre.android.style.layers.PropertyFactory.iconHaloBlur
import org.maplibre.android.style.layers.PropertyFactory.iconHaloColor
import org.maplibre.android.style.layers.PropertyFactory.iconHaloWidth
import org.maplibre.android.style.layers.PropertyFactory.iconImage
import org.maplibre.android.style.layers.PropertyFactory.textAnchor
import org.maplibre.android.style.layers.PropertyFactory.textColor
import org.maplibre.android.style.layers.PropertyFactory.textField
import org.maplibre.android.style.layers.PropertyFactory.textHaloBlur
import org.maplibre.android.style.layers.PropertyFactory.textHaloColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloWidth
import org.maplibre.android.style.layers.PropertyFactory.textOffset
import org.maplibre.android.style.layers.PropertyFactory.textSize
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.TileSet
import org.maplibre.android.style.sources.VectorSource
import kotlin.coroutines.resume

@Composable
internal actual fun MapView(
  modifier: Modifier,
  mapStyle: MapStyle,
  displayCurrentLocation: Boolean,
  onAreaClicked: (String) -> Unit,
) {
  // Maps are not supported in previews, so render nothing instead.
  if (LocalInspectionMode.current) {
    Box(modifier = modifier)
    return
  }

  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val mapView = rememberMapViewWithLifecycle()

  // This determines if we should set the camera position. Without this the camera position would be reset every time
  // we navigate away and back to the map.
  var isInitialRender by rememberSaveable { mutableStateOf(true) }
  // We only want to center on the users location once. If we navigate away and back, don't move the camera.
  var shouldCenterOnLocation by rememberSaveable { mutableStateOf(true) }
  // This prevents unnecessary resetting of style and layers every recomposition.
  var isMapViewInitialized by remember(mapStyle) { mutableStateOf(false) }

  AndroidView(
    modifier = modifier,
    factory = { mapView },
    update = {
      coroutineScope.launch {
        val map = it.awaitMap()
        if (!isMapViewInitialized) {
          map.initialize(mapStyle)
          isMapViewInitialized = true
        }

        if (isInitialRender) {
          map.setDefaultCameraPosition()
        }

        if (displayCurrentLocation) {
          map.enableLocation(context)

          if (shouldCenterOnLocation) {
            map.centerCameraOnLastKnownLocation()
            shouldCenterOnLocation = false
          }
        }

        map.addOnFeatureClickListener(CRAG_LAYER_ID) { latLng, jsonString ->
          map.centerCameraOnLatLng(latLng)

          onAreaClicked(jsonString)
        }

        isInitialRender = false
      }
    },
  )
}

private suspend fun MapLibreMap.initialize(mapStyle: MapStyle) = suspendCancellableCoroutine { continuation ->
  val cragTileSet = VectorSource(
    id = CRAGS_SOURCE_ID,
    tileSet = TileSet(TILESET_SPEC, CRAG_TILESET_URL),
  )

  val symbolLayerProperties = arrayOf(
    textField(Expression.get("name")),
    textSize(mapStyle.labelTextSize),
    textColor(mapStyle.labelColor),
    textHaloColor(mapStyle.labelHaloColor),
    textHaloWidth(mapStyle.labelHaloWidth),
    textHaloBlur(mapStyle.labelHaloBlur),
    iconAllowOverlap(true),
    iconImage("circle-dot"),
    iconHaloColor(mapStyle.labelHaloColor),
    iconHaloBlur(mapStyle.labelHaloBlur),
    iconHaloWidth(mapStyle.labelHaloWidth),
    iconAnchor("center"),
    @Suppress("detekt:ArrayPrimitive", "detekt:MagicNumber")
    textOffset(arrayOf(0f, .5f)),
    textAnchor("top"),
    iconColor(mapStyle.labelColor),
  )

  @Suppress("detekt:SpreadOperator")
  val cragSymbolLayer = SymbolLayer(CRAG_LAYER_ID, CRAGS_SOURCE_ID)
    .withSourceLayer(CRAG_LAYER_ID)
    .withProperties(*symbolLayerProperties)

  setMinZoomPreference(mapStyle.minZoom)

  uiSettings.apply {
    isCompassEnabled = false
    isAttributionEnabled = false
  }

  setStyle(STYLE_URL) { style ->
    style.addSource(cragTileSet)
    style.addLayer(cragSymbolLayer)

    continuation.resume(Unit)
  }
}

@SuppressLint("MissingPermission")
private suspend fun MapLibreMap.enableLocation(context: Context) = suspendCancellableCoroutine { continuation ->
  getStyle { style ->
    val locationComponentOptions = LocationComponentOptions.builder(context)
      .pulseEnabled(false)
      .build()

    val locationEngineRequest = LocationEngineRequest.Builder(LOCATION_UPDATE_INTERVAL_MS)
      .setPriority(LocationEngineRequest.PRIORITY_BALANCED_POWER_ACCURACY)
      .build()

    val locationComponentActivationOptions = LocationComponentActivationOptions
      .builder(context, style)
      .locationComponentOptions(locationComponentOptions)
      .useDefaultLocationEngine(true)
      .locationEngineRequest(locationEngineRequest)
      .build()

    locationComponent.activateLocationComponent(locationComponentActivationOptions)
    locationComponent.isLocationComponentEnabled = true

    continuation.resume(Unit)
  }
}

private fun MapLibreMap.setDefaultCameraPosition() {
  val defaultLatLng = LatLng(
    latitude = DEFAULT_LAT,
    longitude = DEFAULT_LNG,
  )
  val cameraUpdate = CameraUpdateFactory.newLatLngZoom(
    latLng = defaultLatLng,
    zoom = DEFAULT_ZOOM,
  )
  animateCamera(cameraUpdate)
}

private fun MapLibreMap.centerCameraOnLastKnownLocation() = locationComponent.lastKnownLocation?.let { location ->
  val cameraUpdate = CameraUpdateFactory.newLatLngZoom(
    latLng = location.toLatLng(),
    zoom = DEFAULT_CURRENT_AFTER_LOCATION_LOCK,
  )
  animateCamera(cameraUpdate)
}
