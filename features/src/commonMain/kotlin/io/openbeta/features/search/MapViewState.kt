package io.openbeta.features.search

import androidx.compose.runtime.Stable
import io.openbeta.data.map.CragMapArea

@Stable
internal data class MapViewState(
  val displayCurrentLocation: Boolean = false,
  val selectedArea: CragMapArea? = null,
)
