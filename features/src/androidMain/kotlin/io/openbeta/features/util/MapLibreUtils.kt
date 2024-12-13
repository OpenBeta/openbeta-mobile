package io.openbeta.features.util

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Lifecycle.Event.ON_CREATE
import androidx.lifecycle.Lifecycle.Event.ON_DESTROY
import androidx.lifecycle.Lifecycle.Event.ON_PAUSE
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.Lifecycle.Event.ON_START
import androidx.lifecycle.Lifecycle.Event.ON_STOP
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.openbeta.data.location.Location
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.constants.MapLibreConstants
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.geojson.Feature
import org.maplibre.geojson.Point
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Used for getting a [MapView] that responds to activity lifecycle methods.
 */
@Composable
internal fun rememberMapViewWithLifecycle(): MapView {
  val context = LocalContext.current
  val mapView = remember { MapView(context) }
  val lifecycle = LocalLifecycleOwner.current.lifecycle

  val savedState by rememberSaveable { mutableStateOf(Bundle()) }

  DisposableEffect(lifecycle, mapView) {
    val lifecycleObserver = getMapLifecycleObserver(
      mapView = mapView,
      savedState = savedState,
    )
    lifecycle.addObserver(lifecycleObserver)
    onDispose {
      mapView.onSaveInstanceState(savedState)
      lifecycle.removeObserver(lifecycleObserver)
    }
  }

  return mapView
}

/**
 * Makes MapLibre async code coroutines-compatible.
 */
internal suspend inline fun MapView.awaitMap(): MapLibreMap = suspendCoroutine { continuation ->
  getMapAsync { continuation.resume(it) }
}

/**
 * Delegates [Lifecycle] events to [MapView] and calls the appropriate lifecycle methods.
 */
private fun getMapLifecycleObserver(
  mapView: MapView,
  savedState: Bundle,
) = LifecycleEventObserver { _, event ->
  when (event) {
    ON_CREATE -> mapView.onCreate(savedState)
    ON_START -> mapView.onStart()
    ON_RESUME -> mapView.onResume()
    ON_PAUSE -> mapView.onPause()
    ON_STOP -> mapView.onStop()
    ON_DESTROY -> mapView.onDestroy()
    else -> error("Unexpected lifecycle event $event")
  }
}

/**
 * Converts Android [android.location.Location] to [LatLng] used by MapLibre
 */
internal fun android.location.Location.toLatLng() = LatLng(
  latitude = latitude,
  longitude = longitude,
)

/**
 * Converts [Location] to [LatLng] used by MapLibre
 */
internal fun Location.toLatLng() = LatLng(
  latitude = latitude,
  longitude = longitude,
)

/**
 * Centers the camera on [latLng].
 */
internal fun MapLibreMap.centerCameraOnLocation(
  location: Location,
  zoom: Double? = null,
  animationDuration: Int = MapLibreConstants.ANIMATION_DURATION,
) = centerCameraOnLatLng(
  location.toLatLng(),
  zoom = zoom,
  animationDuration = animationDuration,
)

/**
 * Centers the camera on [latLng].
 */
internal fun MapLibreMap.centerCameraOnLatLng(
  latLng: LatLng,
  zoom: Double? = null,
  animationDuration: Int = MapLibreConstants.ANIMATION_DURATION,
) {
  val cameraUpdate = zoom?.let {
    CameraUpdateFactory.newLatLngZoom(
      latLng = latLng,
      zoom = it,
    )
  } ?: CameraUpdateFactory.newLatLng(latLng = latLng)
  animateCamera(cameraUpdate, animationDuration)
}

/**
 * Adds a listener for click events on features within a specified layer of the map.
 *
 * @return The [LatLng] of the clicked feature and a json string representation of the feature.
 */
internal fun MapLibreMap.addOnFeatureClickListener(
  layerId: String,
  onClick: (LatLng, String) -> Unit,
) = addOnMapClickListener { latLng ->
  getFeatureAtLatLng(
    latLng = latLng,
    layerId = layerId,
  )?.let { feature ->
    val json = feature.properties()?.toString().orEmpty()
    onClick(feature.latLng, json)

    return@addOnMapClickListener true
  }

  return@addOnMapClickListener false
}

/**
 * Get the feature at [latLng] if it exists in the layer with id [layerId].
 *
 * @return The json string representation of the feature.
 */
private fun MapLibreMap.getFeatureAtLatLng(
  latLng: LatLng,
  layerId: String,
) = queryRenderedFeatures(
  projection.toScreenLocation(latLng),
  layerId,
).firstOrNull()

private val Feature.latLng
  get() = run {
    val coordinates = (this.geometry() as Point).coordinates()

    LatLng(coordinates.last(), coordinates.first())
  }
