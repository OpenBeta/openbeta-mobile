package io.openbeta.data.local.map

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

interface MapSettingsDataSource {

  val satelliteEnabled: Flow<Boolean>

  suspend fun setSatelliteEnabled(enabled: Boolean): ErrorOr<Unit>
}
