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
   * Enables or disables satellite layer based on the value of [enabled].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setSatelliteEnabled(enabled: Boolean): ErrorOr<Unit>
}
