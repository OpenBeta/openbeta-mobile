package io.openbeta.shared

import io.openbeta.data.settings.Theme
import io.openbeta.location.DeviceLocation
import io.openbeta.notification.banner.BannerState
import io.openbeta.ui.common.uimodel.UiState

internal data class AppUiState(
  val theme: Theme,
  val dynamicColorSchemeEnabled: Boolean,
  val satelliteEnabled: Boolean,
  val areaOutlineEnabled: Boolean,
  val deviceLocation: DeviceLocation?,
  val bannerState: BannerState,
) : UiState
