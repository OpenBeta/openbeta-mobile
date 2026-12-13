package io.openbeta.data.local.map

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Local storage for map settings.
 */
interface MapSettingsDataSource {

  /**
   * Flow of whether the satellite map style is enabled.
   */
  val satelliteEnabled: Flow<Boolean>

  /**
   * Saves whether the satellite map style is [enabled].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setSatelliteEnabled(enabled: Boolean): ErrorOr<Unit>
}
