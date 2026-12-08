package io.openbeta.features.home

import androidx.compose.runtime.Stable

@Stable
internal data class MapViewState(
  val displayCurrentLocation: Boolean = false,
  val satelliteEnabled: Boolean = false,
)
