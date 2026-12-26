package io.openbeta.shared

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.maplibre.compose.location.LocationPuckPlugin
import org.maplibre.compose.map.DefaultMapRuntime
import org.maplibre.compose.network.MapResourceProvider

private object MapLibreHelper : KoinComponent {
  val mapResourceProvider: MapResourceProvider by inject()
}

/**
 * Configures MapLibre.
 */
fun setUpMapLibre() = DefaultMapRuntime.configure {
  resourceProvider = MapLibreHelper.mapResourceProvider
  plugins += LocationPuckPlugin
}
