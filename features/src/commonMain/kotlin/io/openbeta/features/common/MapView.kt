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
  val textColor: Int,
  val textSize: Float,
  val textHaloColor: Int,
  val textHaloWidth: Float,
  val textHaloBlur: Float,
  val attributionPaddingStart: Int,
  val attributionPaddingBottom: Int,
  val minZoom: Double,
)
