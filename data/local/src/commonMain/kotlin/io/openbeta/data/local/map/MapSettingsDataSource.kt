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
   * Flow of whether the selected area is outlined on the map.
   */
  val areaOutlineEnabled: Flow<Boolean>

  /**
   * Saves whether the satellite map style is [enabled].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setSatelliteEnabled(enabled: Boolean): ErrorOr<Unit>

  /**
   * Saves whether outlining the selected area on the map is [enabled].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setAreaOutlineEnabled(enabled: Boolean): ErrorOr<Unit>
}
