package io.openbeta.data.map

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.StateFlow

/**
 * Repository to access and modify local map settings.
 */
interface MapSettingsRepository {

  /**
   * [StateFlow] of satellite layer enablement value.
   */
  val satelliteEnabled: StateFlow<Boolean>

  /**
   * [StateFlow] of whether the selected area is outlined on the map.
   */
  val areaOutlineEnabled: StateFlow<Boolean>

  /**
   * Enables or disables satellite layer based on the value of [enabled].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setSatelliteEnabled(enabled: Boolean): ErrorOr<Unit>

  /**
   * Enables or disables outlining the selected area on the map based on the value of [enabled].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setAreaOutlineEnabled(enabled: Boolean): ErrorOr<Unit>
}
