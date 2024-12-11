package io.openbeta.features.common

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// TODO: implement MapLibre for iOS
@Composable
internal actual fun MapView(
  modifier: Modifier,
  mapStyle: MapStyle,
  displayCurrentLocation: Boolean,
  onAreaClicked: (String) -> Unit,
  onBearingChange: (Double) -> Unit,
) = Box(Modifier)
