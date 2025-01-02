package io.openbeta.features.common

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import io.openbeta.features.map.MapController
import io.openbeta.features.map.MapEvent
import io.openbeta.features.map.MapEvent.CenterOnUserLocation
import io.openbeta.features.map.MapEvent.ResetBearing
import io.openbeta.features.util.addOnFeatureClickListener
import io.openbeta.features.util.awaitMap
import io.openbeta.features.util.centerCameraOnLatLng
import io.openbeta.features.util.centerCameraOnLocation
import io.openbeta.features.util.rememberMapViewWithLifecycle
import io.openbeta.features.util.toLatLng
import io.openbeta.features.util.trueHeight
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.compose.koinInject
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.LocationComponentOptions
import org.maplibre.android.location.engine.LocationEngineRequest
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.plugins.scalebar.ScaleBarOptions
import org.maplibre.android.plugins.scalebar.ScaleBarPlugin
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
import kotlin.math.abs

@Composable
internal actual fun MapView(
  modifier: Modifier,
  mapStyle: MapStyle,
  displayCurrentLocation: Boolean,
  onAreaClicked: (String) -> Unit,
  onBearingChange: (Double) -> Unit,
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val mapView = rememberMapViewWithLifecycle()

  val mapController = koinInject<MapController>()

  // This determines if we should set the camera position. Without this the camera position would be reset every time
  // we navigate away and back to the map.
  var isInitialRender by rememberSaveable { mutableStateOf(true) }
  // We only want to center on the users location once. If we navigate away and back, don't move the camera.
  var shouldCenterOnLocation by rememberSaveable { mutableStateOf(true) }

  var lastBearing by rememberSaveable { mutableDoubleStateOf(0.0) }

  AndroidView(
    modifier = modifier,
    factory = { mapView },
    update = {
      coroutineScope.launch {
        val map = it.awaitMap()
        map.initialize(mapStyle)
        mapView.addScaleBar(
          context = context,
          map = map,
          mapStyle = mapStyle,
        )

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

        map.addOnCameraMoveListener {
          val currentBearing = map.cameraPosition.bearing

          if (abs(currentBearing - lastBearing) > 0.01) {
            lastBearing = currentBearing
            onBearingChange(currentBearing)
          }
        }

        isInitialRender = false

        mapController.mapEvents.collect { event ->
          when (event) {
            CenterOnUserLocation -> map.centerCameraOnLastKnownLocation()
            ResetBearing -> map.resetBearing()
            is MapEvent.CenterOnLocation -> map.centerCameraOnLocation(
              location = event.location,
              zoom = DEFAULT_ZOOM_AFTER_LOCATION_LOCK,
              animationDuration = CAMERA_ANIMATION_MS,
            )
          }
        }
      }
    },
  )
}

// We really shouldn't suppress magic number here, but this code is going to be replaced by MapLibre Compose soon.
@Suppress("detekt:MagicNumber")
private fun MapView.addScaleBar(
  context: Context,
  map: MapLibreMap,
  mapStyle: MapStyle,
) {
  val scaleBarPlugin = ScaleBarPlugin(this, map)
  val scaleBarOptions = ScaleBarOptions(context)

  scaleBarOptions
    .setBarHeight(5f)
    .setBorderWidth(2f)
    .setRefreshInterval(15)
    .setTextBarMargin(15f)
    .setMaxWidthRatio(0.4f)
    .setShowTextBorder(false)
    .setTextBorderWidth(5f)
  scaleBarPlugin.create(scaleBarOptions).apply {
    textSize = mapStyle.scaleBarTextSize
    textColor = mapStyle.labelColor
    marginLeft = mapStyle.scaleBarMarginStart.toFloat()
    marginTop = map.height - trueHeight - mapStyle.scaleBarMarginBottom
  }
}

private suspend fun MapLibreMap.initialize(mapStyle: MapStyle) = suspendCancellableCoroutine { continuation ->
  val cragTileSet = VectorSource(
    id = CRAGS_SOURCE_ID,
    tileSet = TileSet(TILESET_SPEC, CRAG_TILESET_URL).apply {
      setMinZoom(TILESET_MIN_ZOOM)
      setMaxZoom(TILESET_MAX_ZOOM)
    },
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
    isLogoEnabled = false
  }

  setStyle(mapStyle.styleUrl) { style ->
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
  moveCamera(cameraUpdate)
}

private fun MapLibreMap.centerCameraOnLastKnownLocation() = locationComponent.lastKnownLocation?.let { location ->
  val cameraUpdate = CameraUpdateFactory.newLatLngZoom(
    latLng = location.toLatLng(),
    zoom = DEFAULT_ZOOM_AFTER_LOCATION_LOCK,
  )
  animateCamera(cameraUpdate, CAMERA_ANIMATION_MS)
}

private fun MapLibreMap.resetBearing() {
  val cameraUpdate = CameraUpdateFactory.bearingTo(0.0)
  animateCamera(cameraUpdate)
}
