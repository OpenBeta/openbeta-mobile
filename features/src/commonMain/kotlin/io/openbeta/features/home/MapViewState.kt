package io.openbeta.features.home

import androidx.compose.runtime.Stable
import io.openbeta.data.map.CragMapArea
import io.openbeta.data.settings.Theme
import io.openbeta.location.DeviceLocation

@Stable
internal data class MapViewState(
  val displayCurrentLocation: Boolean = false,
  val selectedArea: CragMapArea? = null,
  val theme: Theme = Theme.System,
  val satelliteEnabled: Boolean = false,
  val deviceLocation: DeviceLocation? = null,
)
