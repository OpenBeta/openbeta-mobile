package io.openbeta.features.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier

@Composable
internal expect fun MapView(
  modifier: Modifier,
  mapStyle: MapStyle,
  displayCurrentLocation: Boolean,
  onAreaClicked: (String) -> Unit = { },
  onBearingChange: (Double) -> Unit = { },
)

@Immutable
internal data class MapStyle(
  val styleUrl: String,
  val labelColor: Int,
  val labelTextSize: Float,
  val scaleBarTextSize: Float,
  val scaleBarMarginBottom: Float,
  val scaleBarMarginStart: Float,
  val labelHaloColor: Int,
  val labelHaloWidth: Float,
  val labelHaloBlur: Float,
  val minZoom: Double,
)
