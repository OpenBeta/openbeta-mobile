package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * In-memory [MapSettingsRepository].
 */
class FakeMapSettingsRepository : MapSettingsRepository {

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  override val satelliteEnabled = MutableStateFlow(false)

  override val areaOutlineEnabled = MutableStateFlow(true)

  override suspend fun setSatelliteEnabled(enabled: Boolean): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    satelliteEnabled.value = enabled
    return Ok(Unit)
  }

  override suspend fun setAreaOutlineEnabled(enabled: Boolean): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    areaOutlineEnabled.value = enabled
    return Ok(Unit)
  }
}
