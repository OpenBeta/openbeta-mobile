package io.openbeta.features.home

import androidx.compose.runtime.Stable
import io.openbeta.data.map.CragMapArea

@Stable
internal data class MapViewState(
  val displayCurrentLocation: Boolean = false,
  val selectedArea: CragMapArea? = null,
  val satelliteEnabled: Boolean = false,
)
