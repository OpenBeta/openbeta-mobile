package io.openbeta.data.testfixtures.local

import com.github.michaelbull.result.Ok
import io.openbeta.data.local.map.MapSettingsDataSource
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull

/**
 * In-memory [MapSettingsDataSource] that has no saved settings until they are set.
 */
class FakeMapSettingsDataSource : MapSettingsDataSource {

  private val savedSatelliteEnabled = MutableStateFlow<Boolean?>(null)
  private val savedAreaOutlineEnabled = MutableStateFlow<Boolean?>(null)

  /**
   * Error thrown by every write while set.
   */
  var writeError: Throwable? = null

  override val satelliteEnabled = savedSatelliteEnabled.filterNotNull()

  override val areaOutlineEnabled = savedAreaOutlineEnabled.filterNotNull()

  override suspend fun setSatelliteEnabled(enabled: Boolean): ErrorOr<Unit> {
    writeError?.let { throw it }
    savedSatelliteEnabled.value = enabled
    return Ok(Unit)
  }

  override suspend fun setAreaOutlineEnabled(enabled: Boolean): ErrorOr<Unit> {
    writeError?.let { throw it }
    savedAreaOutlineEnabled.value = enabled
    return Ok(Unit)
  }
}
