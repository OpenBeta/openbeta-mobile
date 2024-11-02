package io.openbeta.features.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

@Composable
internal expect fun MapView(
  modifier: Modifier,
  mapStyle: MapStyle,
  displayCurrentLocation: Boolean,
  onAreaClicked: (String) -> Unit = { },
)

@Stable
internal data class MapStyle(
  val labelColor: Int,
  val labelTextSize: Float,
  val labelHaloColor: Int,
  val labelHaloWidth: Float,
  val labelHaloBlur: Float,
  val minZoom: Double,
)
