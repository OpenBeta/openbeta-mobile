package io.openbeta.features.util

import android.location.Location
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
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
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
 * Converts Android [Location] to [LatLng] used by MapLibre
 */
internal fun Location.toLatLng() = LatLng(
  latitude = latitude,
  longitude = longitude,
)
